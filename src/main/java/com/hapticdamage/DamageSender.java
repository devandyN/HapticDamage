package com.hapticdamage;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class DamageSender {

//    private static final String PI_IP = "127.0.0.1"; //loopback
//    private static final int PORT = 5000;

    public static void sendDamage(float amount, String PI_IP, int PORT) {
        String message = "DAMAGE," + amount;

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
