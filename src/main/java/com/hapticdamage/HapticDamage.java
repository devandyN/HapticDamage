package com.hapticdamage;

import java.io.IOException;
import java.io.InputStream; // read on
import java.nio.file.Files; // read on
import java.nio.file.Path;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class HapticDamage implements ModInitializer {

    public static final String MOD_ID = "hapticdamage";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private String ipAddress = "127.0.0.1";
    private int port = 5000;

    @Override
    public void onInitialize() {
        LOGGER.info("HapticDamage Loaded");

        Path configPath = FabricLoader.getInstance()
                .getConfigDir()
                .resolve("hapticdamage.properties");

        try (InputStream input = Files.newInputStream(configPath)) {
            Properties prop = new Properties();
            prop.load(input);

            ipAddress = prop.getProperty("PI_ADDRESS");
            port = Integer.parseInt(prop.getProperty("PI_PORT"));

            LOGGER.info("Pi IP: {}", ipAddress);
            LOGGER.info("Pi Port: {}", port);

        } catch (IOException | NumberFormatException ex) {
            LOGGER.error("Failed to load configuration", ex);
        }

        ServerLivingEntityEvents.AFTER_DAMAGE.register(
                (entity, source, baseDamage, damageTaken, blocked) -> {

                    if (entity instanceof ServerPlayerEntity player) {
                        LOGGER.info(
                                "{} took {} dmg",
                                player.getName().getString(),
                                damageTaken
                        );

                        if (damageTaken > 0) {

                            String damageType = source.getTypeRegistryEntry()
                                    .getIdAsString();

                            // Finds matching haptic feedback
                            MinecraftDamageValues.HapticEffect effect
                            = MinecraftDamageValues.getEffect(damageType);

                            if (effect != null) {
                                LOGGER.info(
                                        "Damage: {}, Type: {}, Intensity: {}, Duration: {}ms",
                                        damageTaken,
                                        damageType,
                                        effect.intensityLevel(),
                                        effect.durationMs()
                                );
                            } else {
                                LOGGER.warn("Unmapped damage type: {}", damageType);
                            }

                            // UDP
                            DamageSender.sendDamage(
                                    damageTaken,
                                    damageType,
                                    effect,
                                    ipAddress,
                                    port
                            );
                        }
                    }
                }
        );
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }
}
