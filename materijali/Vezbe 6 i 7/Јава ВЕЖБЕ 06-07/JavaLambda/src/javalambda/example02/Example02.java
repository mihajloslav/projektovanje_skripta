/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package javalambda.example02;

import java.util.function.IntPredicate;
import java.util.function.Predicate;

/**
 *
 * @author Dules
 */
public class Example02 {
    public static void main(String[] args) {
        //da li je neki broj paran
        IntPredicate even = (a) -> {
            return a % 2 == 0;
        };
        System.out.println("Broj 2 paran: " + even.test(2));
        System.out.println("Broj 5 paran: " + even.test(5));
        
        
        IntPredicate topTen = (value) -> {
            return value<=10;
        };
        System.out.println("Broj 5 manji od 10: " + topTen.test(5));
        
        //da li je broj paran i manji od 10
        System.out.println("Broj 9 paran i manji od 10: " +even.and(topTen).test(9));
        System.out.println("Broj 8 paran i manji od 10: " +even.and(topTen).test(8));
        System.out.println("Broj 8 paran i manji od 10 NEGACIJA: " +even.and(topTen).negate().test(8));
    }
}
