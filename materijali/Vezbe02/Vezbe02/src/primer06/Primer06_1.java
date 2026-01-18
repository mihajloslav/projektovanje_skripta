/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package primer06;


import domain.City;
import domain.Gender;
import domain.Person;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author Cartman
 */
public class Primer06_1 {
    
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

            Person person=new Person(1L, "Pera", "Peric", LocalDate.of(2000, 06, 28), new City(11000L, "Beograd"), Gender.MALE, Boolean.TRUE);
            //automatski generisan primarni kljuc
            String query = "INSERT INTO person (firstname, lastname, birthday, city, gender, married) VALUES ('" + person.getFirstname()+ "', '"+person.getLastname()+"', '"+person.getBirthday().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))+"', "+person.getCity().getZipcode()+", '"+person.getGender()+"', "+person.isMarried()+")";
            System.out.println("Upit: "+query);
            
            
            //Pravljenje objekta koji je odgovoran za izvrsavanje upita
            Statement statement = connection.createStatement();
            //izvsi upit
            int result = statement.executeUpdate(query, Statement.RETURN_GENERATED_KEYS); //zahtevamo vracanje generisanog kljuca
            System.out.println("Result = " + result);
            
            //pristup generisanom kljucu
            ResultSet rsID=statement.getGeneratedKeys();
            if(rsID.next()){
                person.setPersonID(rsID.getLong(1));
            }
            rsID.close();
            statement.close();
        
            System.out.println("Vrednost generisanog primarnog kljuca je: "+person.getPersonID());
            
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
