package com.kuronami.ricetomeetyou.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

/** NeoForge の ModConfigSpec 相当を、Fabric では config/rice_to_meet_you.properties で実現する。 */
public final class ConfigValues {

    private static final String FILE_NAME = "rice_to_meet_you.properties";
    private static volatile Properties loaded;

    private ConfigValues() {
    }

    public static int getInt(String key, int defaultValue) {
        String raw = properties().getProperty(key);
        if (raw == null) {
            return defaultValue;
        }
        try {
            return Math.max(0, Integer.parseInt(raw.trim()));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String raw = properties().getProperty(key);
        return raw == null ? defaultValue : Boolean.parseBoolean(raw.trim());
    }

    public static final class IntValue {
        private final String key;
        private final int defaultValue;

        public IntValue(String key, int defaultValue) {
            this.key = key;
            this.defaultValue = defaultValue;
        }

        public int get() {
            return ConfigValues.getInt(this.key, this.defaultValue);
        }
    }

    private static Properties properties() {
        Properties current = loaded;
        if (current != null) {
            return current;
        }
        synchronized (ConfigValues.class) {
            if (loaded != null) {
                return loaded;
            }
            Properties props = new Properties();
            Path file = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
            try {
                if (Files.exists(file)) {
                    try (Reader reader = Files.newBufferedReader(file)) {
                        props.load(reader);
                    }
                } else {
                    Files.createDirectories(file.getParent());
                    try (Writer writer = Files.newBufferedWriter(file)) {
                        writer.write("# Rice to Meet You settings\n");
                    }
                }
            } catch (IOException e) {
                // 設定が読めなくても既定値で動く。
            }
            loaded = props;
            return loaded;
        }
    }
}
