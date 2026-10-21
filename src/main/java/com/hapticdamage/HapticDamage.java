package com.hapticdamage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory; // read on

import net.fabricmc.api.ModInitializer; // read on
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.io.*;
import java.util.Properties;

public class HapticDamage implements ModInitializer {

    public static final String MOD_ID = "hapticdamage";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private String ipAddress = "127.0.0.1";
    private int port = 5000;

    @Override
    public void onInitialize() {
        LOGGER.info("HapticDamage Loaded");

        try (InputStream input = new FileInputStream("../src/config/config.properties")) {

            Properties prop = new Properties();

            // load a properties file
            prop.load(input);

            // get the property value and print it out
            System.out.println("Address:" + prop.getProperty("PI_ADDRESS"));
            System.out.println("Port:" + prop.getProperty("PI_PORT"));
            ipAddress = prop.getProperty("PI_ADDRESS");
            port = Integer.parseInt(prop.getProperty("PI_PORT"));

        } catch (IOException ex) {
            ex.printStackTrace();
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
                            DamageSender.sendDamage(damageTaken,ipAddress,port);
                            System.out.println("IP:" + ipAddress + ", PORT:" + port);
                        }
                    }
                }
        );
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }
}
