/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package javalambda.example04;

import java.util.Random;
import java.util.function.Supplier;

/**
 *
 * @author Dules
 */
public class Example04 {
    public static void main(String[] args) {
        Supplier<Integer> supplier = () -> {
          return new Random().nextInt(0,10);
        };
        for (int i = 1; i < 10; i++) {
            System.out.println(supplier.get());
        }
    }
}
