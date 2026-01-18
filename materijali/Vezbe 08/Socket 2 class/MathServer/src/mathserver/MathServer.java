/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package mathserver;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author student2
 */
public class MathServer {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        MathServer mathServer = new MathServer();
        mathServer.start();
    }

    private void start() {
        try {
            ServerSocket serverSocket = new ServerSocket(9090);

            Socket socket = serverSocket.accept();

            System.out.println("Klijent se povezao.");
            handleRequest(socket);

        } catch (IOException ex) {
            Logger.getLogger(MathServer.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

    double calculate(int a, int b, String op) {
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
                }
                return (double) a / b;
            default:
                return 0;
        }
    }

    private void handleRequest(Socket socket) throws IOException {
        BufferedReader inSocket = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter outSocket = new PrintWriter(socket.getOutputStream(), true);

        while (true) {
            String message = inSocket.readLine();
            String resultMessage="";
            String[] args = message.split(";");
            try {
                int a = Integer.parseInt(args[0]);
                int b = Integer.parseInt(args[1]);
                String op = args[2];
                
                double result=calculate(a, b, op);
                resultMessage=a+op+b+"="+result;
                
            } catch (Exception ex) {
                ex.printStackTrace();
                resultMessage="Greska pri obradi parametara.";
            }
            outSocket.println(resultMessage);
        }
    }
}
