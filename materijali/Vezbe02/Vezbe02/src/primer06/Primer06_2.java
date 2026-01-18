/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package primer06;


import domain.City;
import domain.Gender;
import domain.Person;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

/**
 *
 * @author Cartman
 */
public class Primer06_2 {
    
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

            Person person=new Person(null, "Pera", "Peric", LocalDate.of(2000, 06, 28), new City(11000L, "Beograd"), Gender.MALE, Boolean.TRUE);
            //String query = "INSERT INTO person (firstname, lastname, birthday, city, gender, married) VALUES ('" + person.getFirstname()+ "', '"+person.getLastname()+"', '"+person.getBirthday().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))+"', "+person.getCity().getZipcode()+", '"+person.getGender()+"', "+person.isMarried()+")";
            String query = "INSERT INTO person (firstname, lastname, birthday, city, gender, married) VALUES (?,?,?,?,?,?)";

            System.out.println("Upit: "+query);
            
            //Pravljenje objekta koji je odgovoran za izvrsavanje upita
            PreparedStatement statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            
            //postavljanje vrednosti parametara
            statement.setString(1, person.getFirstname());
            statement.setString(2, person.getLastname());
            statement.setDate(3, Date.valueOf(person.getBirthday()));
            statement.setLong(4, person.getCity().getZipcode());
            statement.setString(5, person.getGender().toString());
            statement.setBoolean(6, person.isMarried());
            //izvsi upit
            int result = statement.executeUpdate();
            System.out.println("Result = " + result);
            
            //pristup generisanom kljucu
            ResultSet rsID=statement.getGeneratedKeys();
            if(rsID.next()){
                person.setPersonID(rsID.getLong(1));
            }
            rsID.close();
            statement.close();
        
            System.out.println("Vrednost generisanog primarnog kljuca je: "+person.getPersonID());
            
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
