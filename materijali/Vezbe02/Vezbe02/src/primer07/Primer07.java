/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package primer07;


import domain.City;
import domain.Gender;
import domain.Person;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Cartman
 */
public class Primer07 {
    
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

            List<Person> persons=new ArrayList<>();
            String query = "SELECT p.personid, p.firstname, p.lastname, p.birthday AS rodjis, c.zip_code, c.name, p.gender, p.married FROM person p INNER JOIN city c ON p.city=c.zip_code";
            System.out.println("Upit: "+query);
            
            //Pravljenje objekta koji je odgovoran za izvrsavanje upita
            Statement statement = connection.createStatement();
            //izvsi upit
            ResultSet rs = statement.executeQuery(query);
            
            //pristup rezultatima upita
            while(rs.next()){
                City city=new City();
                Person person=new Person();
                person.setPersonID(rs.getLong("p.personid"));//ili samo personid
                person.setFirstname(rs.getString("firstname"));
                person.setLastname(rs.getString("lastname"));
                person.setBirthday(rs.getDate("rodjis").toLocalDate());//mora rodjis
                city.setZipcode(rs.getLong("zip_code"));
                city.setName(rs.getString("name"));
                person.setCity(city);
                person.setGender(Gender.valueOf(rs.getString("gender")));
                person.setMarried(rs.getBoolean("married"));
                persons.add(person);
            }
            //oslobadjanje resursa
            rs.close();
            statement.close();
        
            //Prikaz rezultata upita
            for (Person person : persons) {
                System.out.println(person);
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
