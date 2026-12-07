
package com.farmlandconfig.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.mojang.logging.LogUtils;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FarmlandConfig {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final Path CONFIG_PATH =
            FMLPaths.CONFIGDIR.get().resolve("farmlandconfig.json");

    private static final double MIN_DAYS = 0.1;
    private static final double MAX_DAYS = 1000.0;

    private static final boolean DEFAULT_ALLOW_WATER = false;
    private static final double DEFAULT_WET_DURATION = 1.0;
    private static final double DEFAULT_DRY_DURATION = 0.5;
    private static final boolean DEFAULT_ALLOW_TRAMPLING = true;
    private static final boolean DEFAULT_FEATHER_FALLING_PREVENTS_TRAMPLING = true;

    private static boolean allowWaterToMoisturize = DEFAULT_ALLOW_WATER;
    private static double wetDurationDays = DEFAULT_WET_DURATION;
    private static double dryToDirtDays = DEFAULT_DRY_DURATION;
    private static boolean allowTrampling = DEFAULT_ALLOW_TRAMPLING;
    private static boolean featherFallingPreventsTrampling = DEFAULT_FEATHER_FALLING_PREVENTS_TRAMPLING;

    private static final String DEFAULT_CONFIG = """
            {
            # Determines whether nearby water can hydrate plowed land. Default value: false
            "allowWaterToMoisturize": false,
            # Time in days for fully saturated soil to dry out completely. Default value: 1.0
            # Range: 0.1 ~ 1000
            "wetDurationDays": 1.0,
            # Time in days for completely dry soil to turn into dirt. Default value: 0.5
            # Range: 0.1 ~ 1000
            "dryToDirtDays": 0.5,
            # Determines whether farmland can be trampled. Default value: true
            "allowTrampling": true,
            # Prevents players wearing Feather Falling from trampling farmland. Ignored when allowTrampling is false. Default value: true
            "featherFallingPreventsTrampling": true
            }
            """;

    private FarmlandConfig() {
    }

    public static void load() {
        
        resetToDefaults();

        try {
            Files.createDirectories(CONFIG_PATH.getParent());

            if (Files.notExists(CONFIG_PATH)) {

                Files.writeString(
                        CONFIG_PATH,
                        DEFAULT_CONFIG,
                        StandardCharsets.UTF_8
                );

                LOGGER.info("[FarmlandConfig] Arquivo de configuracao criado.");

                return;
            }

            try (
                    Reader fileReader = Files.newBufferedReader(
                            CONFIG_PATH,
                            StandardCharsets.UTF_8
                    );
                    JsonReader jsonReader = new JsonReader(fileReader)
            ) {

                jsonReader.setLenient(true);

                JsonElement root = JsonParser.parseReader(jsonReader);

                if (root == null || !root.isJsonObject()) {
                    throw new IllegalStateException(
                            "O arquivo de configuracao precisa conter um objeto JSON."
                    );
                }

                JsonObject json = root.getAsJsonObject();

                allowWaterToMoisturize = readBoolean(
                        json,
                        "allowWaterToMoisturize",
                        DEFAULT_ALLOW_WATER
                );

                wetDurationDays = readDays(
                        json,
                        "wetDurationDays",
                        DEFAULT_WET_DURATION
                );

                dryToDirtDays = readDays(
                        json,
                        "dryToDirtDays",
                        DEFAULT_DRY_DURATION
                );

                allowTrampling = readBoolean(
                        json,
                        "allowTrampling",
                        DEFAULT_ALLOW_TRAMPLING
                );

                featherFallingPreventsTrampling = readBoolean(
                        json,
                        "featherFallingPreventsTrampling",
                        DEFAULT_FEATHER_FALLING_PREVENTS_TRAMPLING
                );
            }

            LOGGER.info("[FarmlandConfig] Configuracoes carregadas com sucesso.");

            LOGGER.info(
                    "[FarmlandConfig] Agua: {}, Umidade: {} dias, Terra seca: {} dias",
                    allowWaterToMoisturize,
                    wetDurationDays,
                    dryToDirtDays
            );

        } catch (Exception e) {

            resetToDefaults();

            LOGGER.error(
                    "[FarmlandConfig] Erro ao carregar a configuracao. Os valores padrao serao utilizados.",
                    e
            );
        }
    }

    private static boolean readBoolean(
            JsonObject json,
            String key,
            boolean defaultValue
    ) {

        JsonElement element = json.get(key);

        if (element == null
                || !element.isJsonPrimitive()
                || !element.getAsJsonPrimitive().isBoolean()) {

            LOGGER.warn(
                    "[FarmlandConfig] Valor invalido para '{}'. Utilizando valor padrao: {}",
                    key,
                    defaultValue
            );

            return defaultValue;
        }

        return element.getAsBoolean();
    }

    private static double readDays(
            JsonObject json,
            String key,
            double defaultValue
    ) {

        JsonElement element = json.get(key);

        if (element == null
                || !element.isJsonPrimitive()
                || !element.getAsJsonPrimitive().isNumber()) {

            LOGGER.warn(
                    "[FarmlandConfig] Valor invalido para '{}'. Utilizando valor padrao: {}",
                    key,
                    defaultValue
            );

            return defaultValue;
        }

        double value;

        try {
            value = element.getAsDouble();
        } catch (NumberFormatException e) {
            return defaultValue;
        }

        if (!Double.isFinite(value)) {
            LOGGER.warn(
                    "[FarmlandConfig] Valor nao finito para '{}'. Utilizando valor padrao.",
                    key
            );

            return defaultValue;
        }

        double validatedValue = Math.max(
                MIN_DAYS,
                Math.min(MAX_DAYS, value)
        );

        if (validatedValue != value) {
            LOGGER.warn(
                    "[FarmlandConfig] Valor de '{}' ajustado de {} para {} dias.",
                    key,
                    value,
                    validatedValue
            );
        }

        return validatedValue;
    }

    private static void resetToDefaults() {
        allowWaterToMoisturize = DEFAULT_ALLOW_WATER;
        wetDurationDays = DEFAULT_WET_DURATION;
        dryToDirtDays = DEFAULT_DRY_DURATION;
        allowTrampling = DEFAULT_ALLOW_TRAMPLING;
        featherFallingPreventsTrampling =
                DEFAULT_FEATHER_FALLING_PREVENTS_TRAMPLING;
    }

    public static boolean isWaterAllowed() {
        return allowWaterToMoisturize;
    }

    public static double getWetDurationDays() {
        return wetDurationDays;
    }

    public static double getDryToDirtDays() {
        return dryToDirtDays;
    }

    public static boolean isTramplingAllowed() {
    return allowTrampling;
    }

    public static boolean isFeatherFallingProtectionEnabled() {
        return featherFallingPreventsTrampling;
    }
}
