package com.hapticdamage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory; // read on

import net.fabricmc.api.ModInitializer; // read on
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class HapticDamage implements ModInitializer {

    public static final String MOD_ID = "hapticdamage";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("HapticDamage Loaded");

        ServerLivingEntityEvents.AFTER_DAMAGE.register(
                (entity, source, baseDamage, damageTaken, blocked) -> {

                    if (entity instanceof ServerPlayerEntity player) {
                        LOGGER.info(
                                "{} took {} dmg",
                                player.getName().getString(),
                                damageTaken
                        );

                        if (damageTaken > 0) {
                            DamageSender.sendDamage(damageTaken);
                        }
                    }
                }
        );
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }
}
