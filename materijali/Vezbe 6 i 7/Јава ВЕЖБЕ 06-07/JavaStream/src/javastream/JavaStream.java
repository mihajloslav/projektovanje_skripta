/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package javastream;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 *
 * @author Dules
 */
public class JavaStream {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        List<Integer> intList = new ArrayList<>(){
            {
                add(10);
                add(3);
                add(2);
                add(8);
                add(5);
            }
        };
        
        int count = 0;
        for (Integer value : intList) {
            if (value % 2 == 0){
                count++;
            }
        }
        System.out.println("broj parnih: " + count);
        
        Predicate<Integer> eventInt = (num) -> {
            return num % 2 == 0;
        };
        
        System.out.println("broj parnih: " + intList.stream().filter(eventInt).count());
        
        //IZVOD (SOURCE) -> OPERACIJE -> opercija prekida (TERINAL operacija)
    }
    
}
