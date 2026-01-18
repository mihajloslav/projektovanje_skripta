/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package javalambda;

/**
 *
 * @author Dules
 */
public class JavaLambda {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
       Printer xmlPrinter = new XmlPrinter();
       xmlPrinter.print("Moja poruka...");
       
       //sta da uradim ako zelim da napravim da se poruka stampa u nekom drugom formatu
       //anonimna klasa
       Printer htmlPrinter = new Printer() {
           @Override
           public void print(String message) {
               System.out.println("<html>" +message+"</html>");
           }
       };
       htmlPrinter.print("Moja poruka");
       
       //koriscenje Lambda izraza
       /*
       Printer planPrinter = (message) -> {
            System.out.println(message);
       };*/
       
       Printer planPrinter = (message) -> System.out.println(message);
       planPrinter.print("Moja poruka");
    }
    
}

interface Printer{
    void print(String message);
}
class XmlPrinter implements Printer{
    @Override
    public void print(String message) {
        System.out.println("<xml>" +message+"</xml>");
    }
}
