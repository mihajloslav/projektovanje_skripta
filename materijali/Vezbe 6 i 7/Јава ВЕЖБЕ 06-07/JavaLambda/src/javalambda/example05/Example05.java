/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package javalambda.example05;

import java.util.function.Function;

/**
 *
 * @author Dules
 */
public class Example05 {
    public static void main(String[] args) {
        Function<String, Integer> function = (str) -> {
            return  Integer.valueOf(str);
        };
        System.out.println(function.apply("10"));
    }
}
