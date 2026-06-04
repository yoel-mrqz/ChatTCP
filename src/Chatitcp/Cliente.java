/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Chatitcp;

/**
 *
 * @author yoeld
 */
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Cliente {
    public static void main(String[] args) {
        String servidorDireccion = "localhost"; // Dirección del servidor
        int servidorPuerto = 12345; // Puerto del servidor

        try (Socket socket = new Socket(servidorDireccion, servidorPuerto);
             DataInputStream entrada = new DataInputStream(socket.getInputStream());
             DataOutputStream salida = new DataOutputStream(socket.getOutputStream());
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Conectado al servidor.");

            // Hilo para recibir mensajes del servidor
            Thread hiloRecepcion = new Thread(() -> {
                try {
                    while (true) {
                        String mensaje = entrada.readUTF();
                        System.out.println("Mensaje recibido: " + mensaje);
                    }
                } catch (IOException e) {
                    System.err.println("Error al recibir mensajes: " + e.getMessage());
                }
            });
            hiloRecepcion.start();

            // Enviar mensajes al servidor
            while (true) {
                System.out.print("Ingrese el destinatario y el mensaje (destinatario:mensaje): ");
                String mensaje = scanner.nextLine();

                // Validar el formato del mensaje
                if (mensaje.contains(":")) {
                    salida.writeUTF(mensaje);
                } else {
                    System.out.println("Formato incorrecto. Use destinatario:mensaje.");
                }
            }

        } catch (IOException e) {
            System.err.println("Error al conectar al servidor: " + e.getMessage());
        }
    }
}