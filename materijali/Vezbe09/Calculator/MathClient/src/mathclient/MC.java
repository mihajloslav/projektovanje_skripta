/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mathclient;

import java.io.IOException;
import java.net.Socket;
import mathclient.form.MathForm;

/**
 *
 * @author Milos
 */
public class MC {

    public static void main(String[] args) {
        MC mc = new MC();
        mc.connectToServer();
    }

    private void connectToServer() {
        try {
            Socket socket = new Socket("127.0.0.1", 9000);
            MathForm mathForm = new MathForm(socket);
            mathForm.setVisible(true);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

}
