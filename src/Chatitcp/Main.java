package Chatitcp;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author yoeld
 */
import java.io.*;
import java.net.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class Main {
    public static final int PORT = 12345; // Puerto en el que el servidor escuchará

    public static void main(String[] args) throws IOException {
        Almacen almacen = new Almacen();
        ServerSocket socketServidor = null;
        try {
            socketServidor = new ServerSocket(PORT);
        } catch (IOException e) {
            System.out.println("No puede escuchar en el puerto: " + PORT);
            System.exit(-1);
        }

        System.out.println("Servidor iniciado. Esperando clientes...");

        int contadorClientes = 0;

        while (true) {
            Socket clienteSocket = socketServidor.accept();
            System.out.println("Cliente conectado: " + contadorClientes);
            new Thread(new ManejadorCliente(clienteSocket, almacen, contadorClientes)).start();
            contadorClientes++;
        }
    }
}

class ManejadorCliente implements Runnable {
    private Socket skCliente;
    private Almacen almacen;
    private int idCliente;

    public ManejadorCliente(Socket skCliente, Almacen almacen, int idCliente) {
        this.skCliente = skCliente;
        this.almacen = almacen;
        this.idCliente = idCliente;
    }

    @Override
    public void run() {
        try {
            DataInputStream flujo = new DataInputStream(skCliente.getInputStream());
            DataOutputStream flujo2 = new DataOutputStream(skCliente.getOutputStream());

            while (true) {
                // Leer mensaje del cliente
                String mensaje = flujo.readUTF();
                System.out.println("Mensaje recibido de cliente " + idCliente + ": " + mensaje);

                // Dividir mensaje en destinatario y contenido
                String[] split = mensaje.split(":", 2);
                if (split.length == 2) {
                    int destinatario = Integer.parseInt(split[0]);
                    String contenido = split[1];
                    almacen.colocarMsg(destinatario, contenido);
                }

                // Enviar mensajes al cliente si los hay
                if (almacen.hayMsg(idCliente)) {
                    String mensajeParaCliente = almacen.getMensaje(idCliente);
                    flujo2.writeUTF(mensajeParaCliente);
                }
            }
        } catch (IOException e) {
            System.err.println("Error al manejar cliente " + idCliente + ": " + e.getMessage());
        } finally {
            try {
                skCliente.close();
            } catch (IOException e) {
                System.err.println("Error al cerrar el socket del cliente " + idCliente + ": " + e.getMessage());
            }
            System.out.println("Cliente " + idCliente + " desconectado.");
        }
    }
}

class Almacen {
    private Map<Integer, Queue<String>> mensajesPorCliente = new HashMap<>();

    public synchronized void colocarMsg(int destinatario, String mensaje) {
        mensajesPorCliente.computeIfAbsent(destinatario, k -> new ConcurrentLinkedQueue<>()).add(mensaje);
    }

    public synchronized boolean hayMsg(int idCliente) {
        return mensajesPorCliente.containsKey(idCliente) && !mensajesPorCliente.get(idCliente).isEmpty();
    }

    public synchronized String getMensaje(int idCliente) {
        if (hayMsg(idCliente)) {
            return mensajesPorCliente.get(idCliente).poll();
        }
        return null;
    }
}