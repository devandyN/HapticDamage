package com.hapticdamage;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class DamageSender {

    public static void sendDamage(
            float amount,
            String damageType,
            MinecraftDamageValues.HapticEffect effect,
            String PI_IP,
            int PORT) {

        String message = "DAMAGE,"
                + amount + ","
                + damageType + ","
                + (effect != null ? effect.intensityLevel() : 0) + ","
                + (effect != null ? effect.durationMs() : 0);

        try (DatagramSocket socket = new DatagramSocket()) {

            byte[] data = message.getBytes(StandardCharsets.UTF_8);

            InetAddress address = InetAddress.getByName(PI_IP);

            DatagramPacket packet = new DatagramPacket(
                    data,
                    data.length,
                    address,
                    PORT
            );

            socket.send(packet);

            System.out.println("Sent to Pi: " + message);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
