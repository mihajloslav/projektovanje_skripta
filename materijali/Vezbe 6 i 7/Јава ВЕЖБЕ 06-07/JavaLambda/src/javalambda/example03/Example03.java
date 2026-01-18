/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package javalambda.example03;

import java.util.function.Consumer;

/**
 *
 * @author Dules
 */
public class Example03 {
    public static void main(String[] args) {
        Consumer<String> consumer =(value) -> {
            System.out.println("Poruka: " + value);
        };
        consumer.accept("1234");
    }
}
