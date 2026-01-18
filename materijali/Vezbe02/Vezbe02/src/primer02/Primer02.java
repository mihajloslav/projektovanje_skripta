/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package primer02;


import domain.City;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 *
 * @author Cartman
 */
public class Primer02 {
    
    public static void main(String[] args) {
        Connection connection=null;
        try {
            try {
                //ucitaj odgovarajuci driver - nije neophodno!
                Class.forName("com.mysql.cj.jdbc.Driver"); //ucitaj driver
                System.out.println("Ucitan je driver baze podataka.");
            } catch (ClassNotFoundException ex) {
                System.out.println("Greska! Drajver baze podataka nije ucitan!\n"+ex.getMessage());
            }

            //uspostavi konekciju
            String url = "jdbc:mysql://localhost:3307/prosoft25";
            String user = "root";
            String password = "";
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("Konekcija sa bazom podataka uspesno uspostavljena!");

            City city = new City(11000L, "Beograd");
            String query = "INSERT INTO city (zip_code, name) VALUES (" + city.getZipcode() + ",'" + city.getName() + "')";
            System.out.println("Upit: "+query);
            
            //Pravljenje objekta koji je odgovoran za izvrsavanje upita
            Statement statement = connection.createStatement();
            //izvsi upit
            int result = statement.executeUpdate(query);
            System.out.println("Result = " + result);
            
            statement.close();

        
        } catch (SQLException ex) {
            System.out.println("Desila se greska: " + ex.getMessage());
        } finally{
            try {
                if(connection!=null && !connection.isClosed()){
                    connection.close();
                    System.out.println("Konekcija sa bazom uspesno raskinuta!");
                }
            } catch (SQLException ex) {
                System.out.println("Greska! Konekcija sa bazom nije uspesno raskinuta!\n"+ex.getMessage());
            }
            
        }
    }
}
