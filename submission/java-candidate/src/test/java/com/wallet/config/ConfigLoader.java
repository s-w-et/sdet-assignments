package com.wallet.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public final class ConfigLoader {

    private static final Logger log = LoggerFactory.getLogger(ConfigLoader.class);

    /** Matches {@code ${VAR_NAME}} or {@code ${VAR_NAME:default value}} */
    private static final Pattern PLACEHOLDER =
            Pattern.compile("\\$\\{([^}:]+)(?::([^}]*))?}");

    /** Flat map of dot-separated keys → raw YAML string values (base + profile merged). */
    private static final Map<String, String> PROPS = new HashMap<>();

    /** The active profile name, or {@code null} when no profile is set. */
    public static final String ACTIVE_PROFILE;

    static {
        // ── 1. resolve active profile ────────────────────────────────────────
        String profile = System.getProperty("spring.profiles.active");
        if (profile == null || profile.isBlank()) {
            profile = System.getenv("SPRING_PROFILES_ACTIVE");
        }
        ACTIVE_PROFILE = (profile != null && !profile.isBlank()) ? profile.trim() : null;

        // ── 2. load base config ──────────────────────────────────────────────
        loadYaml("application.yml");

        // ── 3. load profile overlay (values override base) ───────────────────
        if (ACTIVE_PROFILE != null) {
            String profileFile = "application-" + ACTIVE_PROFILE + ".yml";
            log.info("Active profile: '{}' — loading overlay '{}'", ACTIVE_PROFILE, profileFile);
            loadYaml(profileFile);
        } else {
            log.debug("No active profile — using base application.yml only");
        }
    }

    private ConfigLoader() {}

    // ─────────────────────────────────────────────────────────────────────────
    //  Public API
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Returns the resolved value for {@code key}, falling back to {@code fallback}
     * if nothing is configured anywhere.
     *
     * <p>Resolution order: system property → env var → profile YAML → base YAML → fallback.
     */
    public static String get(String key, String fallback) {
        // 1. JVM system property (e.g. -Ddb.url=…)
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isBlank()) return sysProp;

        // 2. Environment variable (DB_URL style — uppercase, dots/hyphens → underscores)
        String envVal = System.getenv(toEnvKey(key));
        if (envVal != null && !envVal.isBlank()) return envVal;

        // 3. application.yml value (may itself contain ${VAR:default} placeholders)
        String raw = PROPS.get(key);
        if (raw != null) return resolve(raw, fallback);

        return fallback;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  YAML loading via SnakeYAML
    // ─────────────────────────────────────────────────────────────────────────

    private static void loadYaml(String resource) {
        InputStream stream = ConfigLoader.class.getClassLoader().getResourceAsStream(resource);
        if (stream == null) {
            log.warn("Config file '{}' not found on classpath — falling back to env vars / defaults",
                    resource);
            return;
        }
        try {
            Object raw = new Yaml().load(stream);
            if (raw instanceof Map<?, ?> root) {
                flattenMap("", root, PROPS);
            }
            log.debug("Loaded {} properties from '{}'", PROPS.size(), resource);
        } catch (Exception e) {
            log.warn("Failed to parse '{}': {}", resource, e.getMessage());
        }
    }

    /**
     * Recursively flattens a nested YAML {@link Map} into dot-separated entries.
     * e.g. {@code {db: {url: jdbc:...}}} → {@code {"db.url" → "jdbc:..."}}
     */
    @SuppressWarnings("unchecked")
    private static void flattenMap(String prefix, Map<?, ?> map, Map<String, String> out) {
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            String key = prefix.isEmpty()
                    ? String.valueOf(entry.getKey())
                    : prefix + "." + entry.getKey();
            Object value = entry.getValue();
            if (value instanceof Map<?, ?> nested) {
                flattenMap(key, nested, out);
            } else {
                out.put(key, value == null ? "" : String.valueOf(value));
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Placeholder resolution  (${ENV_VAR:default})
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Expands all {@code ${VAR:default}} occurrences inside a raw YAML value string.
     * Resolution order per placeholder: system property → env var → inline default.
     */
    private static String resolve(String value, String ultimateFallback) {
        Matcher m = PLACEHOLDER.matcher(value);
        if (!m.find()) return value;   // plain value, no expansion needed

        StringBuilder sb = new StringBuilder();
        m.reset();
        while (m.find()) {
            String varName   = m.group(1);    // e.g. DB_URL
            String inlineDef = m.group(2);    // may be null when no ':' present

            // check system property first (both raw and dot/lower form)
            String resolved = System.getProperty(varName.toLowerCase().replace("_", "."));
            if (resolved == null || resolved.isBlank())
                resolved = System.getProperty(varName);
            // then environment variable
            if (resolved == null || resolved.isBlank())
                resolved = System.getenv(varName);
            // then inline YAML default
            if (resolved == null || resolved.isBlank())
                resolved = inlineDef;
            // last resort: caller's fallback
            if (resolved == null)
                resolved = ultimateFallback != null ? ultimateFallback : "";

            m.appendReplacement(sb, Matcher.quoteReplacement(resolved));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    /** Converts a dot-separated config key to SCREAMING_SNAKE env-var form. */
    private static String toEnvKey(String key) {
        return key.toUpperCase().replace(".", "_").replace("-", "_");
    }
}
