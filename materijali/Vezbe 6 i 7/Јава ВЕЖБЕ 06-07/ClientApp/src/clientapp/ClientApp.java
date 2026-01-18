/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package clientapp;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Dules
 */
public class ClientApp {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        try {
            System.out.println("KLIJENT: Pokusavam da se povezem");
            Socket socket = new Socket("localhost", 9000);
            System.out.println("KLIJENT: Povezao sam se");
            //ulayni tok / tastura
            BufferedReader inKeyboard = null;
            BufferedReader inSocket = null;
            PrintWriter outSocket = null;
            String serverMessage = "";
            while (!serverMessage.equalsIgnoreCase("kraj")) {
                //prihvati poruku sa tastature koju treba poslati serveru
                System.out.println("KLIJENT:");
                inKeyboard = new BufferedReader(new InputStreamReader(System.in));
                String clientMessage = inKeyboard.readLine();

                //posalje poruku 
                outSocket = new PrintWriter(socket.getOutputStream(), true);
                outSocket.println(clientMessage);

                //prihvati poruku
                inSocket = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                serverMessage = inSocket.readLine();
                //prikazi poruku
                System.out.println("<SERVER>:" + serverMessage);
            }

        } catch (IOException ex) {
            Logger.getLogger(ClientApp.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

}
