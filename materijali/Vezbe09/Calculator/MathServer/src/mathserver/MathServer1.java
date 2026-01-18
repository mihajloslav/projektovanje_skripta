/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mathserver;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

/**
 *
 * @author Milos
 */
public class MathServer1 {

    public static void main(String[] args) {
        MathServer1 ms = new MathServer1();
        ms.start();
    }

    private void start() {
        try {
            ServerSocket serverSocket = new ServerSocket(9000);
            System.out.println("Server is up and running!");
            Socket socket = serverSocket.accept();
            System.out.println("Client connected!");
            handleRequest(socket);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void handleRequest(Socket socket) throws IOException {
        BufferedReader inSocket = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter outSocket = new PrintWriter(socket.getOutputStream(), true);
        while (true) {
            String message = inSocket.readLine();
            String[] data = message.split(";");
            String resultMessage = "";
            try {
                int a = Integer.parseInt(data[0]);
                int b = Integer.parseInt(data[1]);
                String op = data[2];
                double result = calculate(a, b, op);
                resultMessage = a + op + b + "=" + result;
            } catch (Exception ex) {
                ex.printStackTrace();
                resultMessage = "Greska prilikom obrade!";
            }
            outSocket.println(resultMessage);
        }
    }

    private double calculate(int a, int b, String op) {
        switch (op) {
            case "+":
                return a + b;
            case "-":
                return a - b;
            case "*":
                return a * b;
            case "/":
                if (b == 0) {
                    return 0;
                } else {
                    return (double) a / b;
                }
            default:
                return 0;
        }
    }
}
