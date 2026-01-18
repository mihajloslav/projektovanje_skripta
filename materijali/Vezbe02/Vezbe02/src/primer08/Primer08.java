/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package primer08;


import domain.City;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Cartman
 */
public class Primer08 {
    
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
            
            //iskljucujemo automatsko potvrdjivanje transakcije nakon svakog upita
            connection.setAutoCommit(false);

            //igrati se sa vrednostima da bi se pokazao efekat
            List<City> cities=new ArrayList<>();
            cities.add(new City(11000L, "Beograd"));
            cities.add(new City(85330L, "Kotor"));
            cities.add(new City(21000L, "Novi Sad"));
            
            String query = "INSERT INTO city (zip_code, name) VALUES (?,?)";
            System.out.println("Upit: "+query);
            
            //Pravljenje objekta koji je odgovoran za izvrsavanje upita
            PreparedStatement statement = connection.prepareStatement(query);
            //izvsi upit
            try{
                for (City city : cities) {
                    statement.setLong(1, city.getZipcode());
                    statement.setString(2, city.getName());
                    statement.executeUpdate();
                }
                //potvrdjivanje transakcije
                connection.commit();
                System.out.println("Svi upiti su uspesno izvrseni i uspesno je potvrdjena transakcija!");
            }catch (SQLException ex){
                //ponistavanje transakcije
                connection.rollback();
                System.out.println("Desila se greska prilikom izvrsavanja upita: " + ex.getMessage()+"\nUspesno ponistena transakcija!");
                throw ex;
            }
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
