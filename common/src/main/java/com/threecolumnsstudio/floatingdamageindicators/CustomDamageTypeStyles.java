package com.threecolumnsstudio.floatingdamageindicators;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public final class CustomDamageTypeStyles {
    private static final Logger LOGGER = LoggerFactory.getLogger("FDI-CustomStyles");

    public static final String FILE_NAME = "floatingdamageindicators-custom-damagetype.json";
    public static final int MAX_ID_LENGTH = 128;
    public static final int MAX_ENTRIES = 256;
    private static final long MAX_CONFIG_BYTES = 1024L * 1024L;
    private static final long RELOAD_CHECK_INTERVAL_NANOS = TimeUnit.SECONDS.toNanos(1);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private static volatile Map<String, StyleEntry> styles = Map.of();
    private static Path filePath;
    private static long lastModified = -1L;
    private static long lastReloadCheckNanos;

    private CustomDamageTypeStyles() {}

    public record StyleEntry(String color, String prefix, Boolean showDamage) {}

    public static StyleEntry getStyleFor(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        return styles.get(id);
    }

    public static synchronized void load(Path configDir) {
        filePath = configDir.resolve(FILE_NAME);
        if (!Files.exists(filePath)) {
            ensureExists(configDir);
        }
        Map<String, StyleEntry> loaded = read(filePath);
        styles = loaded == null ? Map.of() : loaded;
        lastModified = modifiedTime(filePath);
        lastReloadCheckNanos = System.nanoTime();
    }

    public static synchronized void reloadIfChanged() {
        Path file = filePath;
        if (file == null) {
            return;
        }
        long now = System.nanoTime();
        if (now - lastReloadCheckNanos < RELOAD_CHECK_INTERVAL_NANOS) {
            return;
        }
        lastReloadCheckNanos = now;
        long modified = modifiedTime(file);
        if (modified < 0 || modified == lastModified) {
            return;
        }
        Map<String, StyleEntry> loaded = read(file);
        if (loaded == null) {
            lastModified = modified;
            return;
        }
        styles = loaded;
        lastModified = modified;
        LOGGER.info("Custom damage type styles reloaded");
    }

    public static synchronized void ensureExists(Path configDir) {
        Path file = configDir.resolve(FILE_NAME);
        if (Files.exists(file)) {
            return;
        }
        try {
            Files.createDirectories(configDir);
            Files.writeString(file, GSON.toJson(new JsonObject()) + "\n");
            filePath = file;
            lastModified = modifiedTime(file);
        } catch (IOException e) {
            LOGGER.error("Failed to create custom styles file ({})", e.getClass().getSimpleName());
        }
    }

    private static Map<String, StyleEntry> read(Path file) {
        try {
            if (Files.size(file) > MAX_CONFIG_BYTES) {
                LOGGER.error("Custom styles file is too large, ignoring it");
                return null;
            }
            String text = Files.readString(file);
            JsonElement parsed = JsonParser.parseString(stripTrailingCommas(text));
            if (parsed == null || !parsed.isJsonObject()) {
                LOGGER.error("Custom styles root is not a JSON object");
                return null;
            }
            return readStyles(parsed.getAsJsonObject());
        } catch (Exception e) {
            LOGGER.error("Failed to read custom styles ({})", e.getClass().getSimpleName());
            return null;
        }
    }

    private static String stripTrailingCommas(String text) {
        StringBuilder cleaned = new StringBuilder(text.length());
        boolean inString = false;
        boolean escaped = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (inString) {
                cleaned.append(c);
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    inString = false;
                }
                continue;
            }
            if (c == '"') {
                inString = true;
                cleaned.append(c);
                continue;
            }
            if (c == ',') {
                int next = i + 1;
                while (next < text.length() && Character.isWhitespace(text.charAt(next))) {
                    next++;
                }
                if (next < text.length() && (text.charAt(next) == '}' || text.charAt(next) == ']')) {
                    continue;
                }
            }
            cleaned.append(c);
        }
        return cleaned.toString();
    }

    private static Map<String, StyleEntry> readStyles(JsonObject root) {
        Map<String, StyleEntry> parsed = new LinkedHashMap<>();
        for (var entry : root.entrySet()) {
            if (parsed.size() >= MAX_ENTRIES) {
                LOGGER.warn("Too many custom damage type styles, ignoring the rest");
                break;
            }
            String id = normalizeId(entry.getKey());
            if (id == null) {
                LOGGER.warn("Ignoring invalid damage type id in custom styles");
                continue;
            }
            if (!entry.getValue().isJsonObject()) {
                LOGGER.warn("Skipping non-object custom style entry");
                continue;
            }
            try {
                JsonObject style = entry.getValue().getAsJsonObject();
                String color = ModConfig.sanitizeOptionalColor(jsonString(style, "color"));
                String prefix = ModConfig.sanitizeOptionalPrefix(jsonString(style, "prefix"));
                Boolean showDamage = jsonOptionalBool(style, "showDamage");
                if (color == null && prefix == null && showDamage == null) {
                    continue;
                }
                parsed.put(id, new StyleEntry(color, prefix, showDamage));
            } catch (Exception ex) {
                LOGGER.warn("Skipping invalid custom style entry ({})", ex.getClass().getSimpleName());
            }
        }
        return Map.copyOf(parsed);
    }

    private static String normalizeId(String key) {
        if (key == null || key.length() > MAX_ID_LENGTH) {
            return null;
        }
        ResourceLocation id = ResourceLocation.tryParse(key);
        return id == null ? null : id.toString();
    }

    private static String jsonString(JsonObject obj, String key) {
        JsonElement el = obj.get(key);
        if (el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isString()) {
            return el.getAsString();
        }
        return null;
    }

    private static Boolean jsonOptionalBool(JsonObject obj, String key) {
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive()) {
            return null;
        }
        JsonPrimitive p = el.getAsJsonPrimitive();
        if (p.isBoolean()) {
            return p.getAsBoolean();
        }
        if (p.isNumber()) {
            return p.getAsInt() != 0;
        }
        return null;
    }

    private static long modifiedTime(Path file) {
        try {
            return Files.exists(file) ? Files.getLastModifiedTime(file).toMillis() : -1L;
        } catch (IOException e) {
            return -1L;
        }
    }
}
