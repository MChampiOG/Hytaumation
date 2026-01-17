package org.example.docs.coreconcepts;

// Example from: hytale-docs/content/core-concepts/codecs.en.md
// This file tests that ALL codecs documentation examples compile correctly

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.codec.codecs.map.ObjectMapCodec;
import com.hypixel.hytale.codec.codecs.EnumCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.server.core.util.Config;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;

/**
 * Tests ALL codecs.en.md documentation examples
 */
public class CodecsExample {

    // ============================================
    // From "Basic Codecs" section - testing all primitive codecs
    // ============================================
    public void testBasicCodecs() {
        Codec<String> stringCodec = Codec.STRING;
        Codec<Integer> intCodec = Codec.INTEGER;
        Codec<Long> longCodec = Codec.LONG;
        Codec<Float> floatCodec = Codec.FLOAT;
        Codec<Double> doubleCodec = Codec.DOUBLE;
        Codec<Boolean> boolCodec = Codec.BOOLEAN;
        Codec<Byte> byteCodec = Codec.BYTE;
        Codec<Short> shortCodec = Codec.SHORT;
    }

    // ============================================
    // From "List and Map Codecs" section
    // ============================================
    public void testCollectionCodecs() {
        // Array of strings
        Codec<String[]> stringArray = new ArrayCodec<>(Codec.STRING, String[]::new);

        // Map with string keys
        Codec<Map<String, Integer>> stringIntMap = new ObjectMapCodec<>(
            Codec.INTEGER,
            LinkedHashMap::new,
            key -> key,           // Key to string
            str -> str            // String to key
        );
    }

    // ============================================
    // From "Enum Codecs" section
    // ============================================
    public enum GameMode {
        SURVIVAL, CREATIVE, ADVENTURE
    }

    public void testEnumCodec() {
        Codec<GameMode> gameModeCodec = new EnumCodec<>(GameMode.class);
    }

    // ============================================
    // From "Required vs Optional Fields" section
    // ============================================
    public static class ConfigWithValidator {
        private String serverName;
        private int maxPlayers = 20;

        public static final BuilderCodec<ConfigWithValidator> CODEC = BuilderCodec.builder(ConfigWithValidator.class, ConfigWithValidator::new)
            .append(new KeyedCodec<>("ServerName", Codec.STRING),
                (config, val) -> config.serverName = val,
                config -> config.serverName)
            .addValidator(Validators.nonNull())  // Makes field required
            .add()
            .append(new KeyedCodec<>("MaxPlayers", Codec.INTEGER),
                (config, val) -> config.maxPlayers = val,
                config -> config.maxPlayers)
            .add()  // Optional - uses default value from class
            .build();
    }

    // ============================================
    // From "Nested Codecs" section
    // ============================================
    public static class GeneralSettings {
        private String name;

        public static final BuilderCodec<GeneralSettings> CODEC = BuilderCodec.builder(GeneralSettings.class, GeneralSettings::new)
            .append(new KeyedCodec<>("Name", Codec.STRING),
                (s, val) -> s.name = val,
                s -> s.name)
            .add()
            .build();
    }

    public static class DatabaseSettings {
        private String url;

        public static final BuilderCodec<DatabaseSettings> CODEC = BuilderCodec.builder(DatabaseSettings.class, DatabaseSettings::new)
            .append(new KeyedCodec<>("Url", Codec.STRING),
                (s, val) -> s.url = val,
                s -> s.url)
            .add()
            .build();
    }

    public static class ServerSettings {
        private GeneralSettings general;
        private DatabaseSettings database;

        public static final BuilderCodec<ServerSettings> CODEC = BuilderCodec.builder(ServerSettings.class, ServerSettings::new)
            .append(new KeyedCodec<>("General", GeneralSettings.CODEC),
                (s, val) -> s.general = val,
                s -> s.general)
            .add()
            .append(new KeyedCodec<>("Database", DatabaseSettings.CODEC),
                (s, val) -> s.database = val,
                s -> s.database)
            .add()
            .build();
    }

    // ============================================
    // From "Inheritance" section
    // ============================================
    public static class BaseEntity {
        protected String id;

        public BaseEntity() {}

        public static final BuilderCodec<BaseEntity> BASE_CODEC = BuilderCodec.builder(BaseEntity.class, BaseEntity::new)
            .append(new KeyedCodec<>("Id", Codec.STRING),
                (e, val) -> e.id = val,
                e -> e.id)
            .add()
            .build();
    }

    public static class PlayerEntity extends BaseEntity {
        private String username;

        public PlayerEntity() { super(); }

        public static final BuilderCodec<PlayerEntity> CODEC = BuilderCodec.builder(PlayerEntity.class, PlayerEntity::new, BaseEntity.BASE_CODEC)
            .append(new KeyedCodec<>("Username", Codec.STRING),
                (e, val) -> e.username = val,
                e -> e.username)
            .add()
            .build();
    }

    // ============================================
    // From "Named Configs" section - pattern only (requires plugin context)
    // ============================================
    // In a plugin class:
    // Config<MyConfig> mainConfig = withConfig("main", MyConfig.CODEC);
    // Config<DatabaseConfig> dbConfig = withConfig("database", DatabaseConfig.CODEC);
}
