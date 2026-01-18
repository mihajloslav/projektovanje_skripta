/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package serverapp;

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
 * @author Dules
 */
public class ServerApp {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        try {
            ServerSocket sSocket = new ServerSocket(9000);
            System.out.println("SERVER: Cekam klijenta");
            Socket socket = sSocket.accept();
            System.out.println("SERVER: Povezao se klijent.");

            while (true) {
                //procitaj poruku od klijenta
                BufferedReader inSocket = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                String clientMessage = inSocket.readLine();

                //prikazi poruku klijneta
                System.out.println("KLIJENT: " + clientMessage);

                //prihvati poruku sa tastature
                System.out.println("<SERVER>:");
                BufferedReader inKeyboard = new BufferedReader(new InputStreamReader(System.in));
                String serverMessage = inKeyboard.readLine();

                //posalji poruku klijentu
                PrintWriter outSocket = new PrintWriter(socket.getOutputStream(), true);
                outSocket.println(serverMessage);
            }

        } catch (IOException ex) {
            Logger.getLogger(ServerApp.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

}
