/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package server;

import communication.Receiver;
import communication.Request;
import communication.Response;
import communication.Sender;
import domain.Person;
import domain.User;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import logic.Controller;

/**
 *
 * @author Cartman
 */
public class Server {

    private Sender sender;
    private Receiver receiver;
    
    private Controller controller;

    public Server() {
        this.controller=new Controller();
    }
    
    
    
    public void startServer() {
        try {
            ServerSocket serverSocket = new ServerSocket(9000);
            System.out.println("Waiting for connection...");
            Socket clientSocket = serverSocket.accept();
            System.out.println("Connected!");

            sender = new Sender(clientSocket);
            receiver = new Receiver(clientSocket);
            while (true) {
                try {
                    Request request = (Request) receiver.receive();
                    Response response = new Response();

                    try {
                        switch (request.getOperation()) {
                            case LOGIN:
                                User user = (User) request.getArgument();
                                response.setResult(controller.login(user));
                                break;
                            case GET_ALL_CITIES:
                                response.setResult(controller.getAllCities());
                                break;
                            case ADD_PERSON:
                                Person person = (Person) request.getArgument();
                                controller.createPerson(person);
                                response.setResult(person);
                                break;
                            //...
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        response.setException(e);
                    }
                    sender.send(response);

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
