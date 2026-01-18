/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package javastream.example03;

import java.util.stream.Stream;

/**
 *
 * @author Dules
 */
public class Example03 {
    public static void main(String[] args) {
        //izvor -> operacije obrade -> operacije prekida
        
        //prikazi parne
        System.out.println("broj parnih: "+ Stream.of(1,2,3,4,5,6,7,8,9,10)
                                                        .filter((a) -> a % 2 == 0)
                                                        .count());
        Stream.of(1,2,3,4,5,6,7,8,9,10)
                .filter((a) -> a % 2 == 0)
                .forEach(a -> System.out.println(a));
        
        System.out.println("================ MAP ===================");
        Stream.of(1,2,3,4,5,6,7,8,9,10)
                .map( (a) -> a*10)
                .forEach(a -> System.out.println(a));
        
        System.out.println("================ SKIP, MAP ===================");
        Stream.of(1,2,3,4,5,6,7,8,9,10)
                .skip(2)
                .map( (a) -> a*10)
                .forEach(a -> System.out.println(a));
        
        System.out.println("================ SORT ===================");
        Stream.of(3,1,5,2,2,1,1,1,34,9,2,8,1)
                .sorted( (a,b) -> b-a)
                .peek(a -> System.out.println("Peek: " + a))
                .distinct()
                .peek(a -> System.out.println("Distinct: " + a))
                .forEach(a -> System.out.println(a));
        
        System.out.println("================ DA LI IMA PARNIH ===================");
        System.out.println("Ima parnih: " + Stream.of(3,1,5,2,2,1,1,1,34,9,2,8,1).anyMatch(a -> a % 2 == 0));
        
                
    }
}
