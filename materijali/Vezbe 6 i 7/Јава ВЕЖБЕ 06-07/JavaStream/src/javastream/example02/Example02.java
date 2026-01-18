/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package javastream.example02;

import java.util.Arrays;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 *
 * @author Dules
 */
public class Example02 {
    public static void main(String[] args) {
        //LIST 
        
        int[] array = {1,2,3,4,5,6};
        System.out.println("Broj el: " + Arrays.stream(array).count());
        
        IntConsumer intConsumer = (value) -> {
            System.out.println(value);
        };
                
        Arrays.stream(array).forEach(intConsumer);
        System.out.println("//////////////////////////////////////");
        Arrays.stream(array).forEach( (num) -> System.out.println(num));
        
        
        Stream.of(1,2,3,4,5);
        
        Supplier<Integer> supplier = () -> {
            return new Random().nextInt(20);
        };
        
        Stream.generate(supplier).limit(10).forEach( (a) -> System.out.println(a) );
    }
}
