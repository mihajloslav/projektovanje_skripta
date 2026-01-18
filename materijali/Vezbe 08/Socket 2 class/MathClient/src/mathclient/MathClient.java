/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package mathclient;

import java.io.IOException;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;
import mathclient.form.MathForm;

/**
 *
 * @author student2
 */
public class MathClient {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        MathClient mathClient=new MathClient();
        mathClient.connectToServer();
    }

    private void connectToServer() {
        try {
            Socket socket=new Socket("127.0.0.1", 9090);
            MathForm mathForm=new MathForm(socket);
            mathForm.setVisible(true);
        } catch (IOException ex) {
            Logger.getLogger(MathClient.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
}
