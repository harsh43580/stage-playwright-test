package com.lambdatest;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

final class Env {

    private static final Map<String, String> DOTENV = load();

    private Env() {}

    static String get(String key) {
        String fromEnv = System.getenv(key);
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv;
        }
        return DOTENV.getOrDefault(key, "");
    }

    private static Map<String, String> load() {
        Map<String, String> map = new HashMap<>();
        Path path = Path.of(System.getProperty("user.dir", "."), ".env");
        if (!Files.isRegularFile(path)) {
            path = Path.of(".env");
        }
        if (!Files.isRegularFile(path)) {
            return map;
        }
        try {
            for (String line : Files.readAllLines(path)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                int eq = trimmed.indexOf('=');
                if (eq <= 0) {
                    continue;
                }
                map.put(trimmed.substring(0, eq).trim(), trimmed.substring(eq + 1).trim());
            }
        } catch (Exception ignored) {
        }
        return map;
    }
}
