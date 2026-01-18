/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package primer05;


import domain.City;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Cartman
 */
public class Primer05 {
    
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

            List<City> cities=new ArrayList<>();
            String query = "SELECT zip_code, name FROM city";
            System.out.println("Upit: "+query);
            
            //Pravljenje objekta koji je odgovoran za izvrsavanje upita
            Statement statement = connection.createStatement();
            //izvsi upit
            ResultSet rs = statement.executeQuery(query);
            
            //pristup rezultatima upita
            while(rs.next()){
                City city=new City();
                city.setZipcode(rs.getLong("zip_code"));//city.setZipcode(rs.getLong(1));
                city.setName(rs.getString("name"));//city.setName(rs.getString(2));
                cities.add(city);
            }
            //oslobadjanje resursa
            rs.close();
            statement.close();
        
            //Prikaz rezultata upita
            for (City city : cities) {
                System.out.println(city);
            }
            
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
