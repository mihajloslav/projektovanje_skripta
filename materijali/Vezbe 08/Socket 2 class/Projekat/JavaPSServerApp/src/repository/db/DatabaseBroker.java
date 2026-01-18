/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package repository.db;

import domain.City;
import domain.Person;
import domain.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Cartman
 */
public class DatabaseBroker {

    private Connection connection;

    public void connect() throws SQLException {
        try {
            String url = "jdbc:mysql://localhost/prosoft25";
            String user = "root";
            String password = "root";
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("Konekcija sa bazom podataka uspesno uspostavljena!");

            //iskljucujemo automatsko potvrdjivanje transakcije nakon svakog upita
            connection.setAutoCommit(false);
        } catch (SQLException ex) {
            System.out.println("Greska! Konekcija sa bazom nije uspesno uspostavljena!\n" + ex.getMessage());
            ex.printStackTrace();
            throw ex;
        }
    }

    public void disconnect() throws SQLException {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Konekcija sa bazom uspesno raskinuta!");
            }
        } catch (SQLException ex) {
            System.out.println("Greska! Konekcija sa bazom nije uspesno raskinuta!\n" + ex.getMessage());
            ex.printStackTrace();
            throw ex;
        }
    }

    public void commit() throws SQLException {
        try {
            connection.commit();
            System.out.println("Transakcija uspesno potvrdjena!");
        } catch (SQLException ex) {
            System.out.println("Transakcija nije potvrdjena!\n" + ex.getMessage());
            ex.printStackTrace();
            throw ex;
        }
    }

    public void rollback() throws SQLException {
        try {
            connection.rollback();
            System.out.println("Transakcija uspesno ponistena!");
        } catch (SQLException ex) {
            System.out.println("Transakcija nije ponistena!\n" + ex.getMessage());
            ex.printStackTrace();
            throw ex;
        }
    }

    public User getUser(User user) throws Exception {
        try {
            String query = "SELECT id, firstname, lastname, username, password FROM user WHERE username=? AND password=?";
            System.out.println("Upit: " + query);

            //Pravljenje objekta koji je odgovoran za izvrsavanje upita
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPassword());
            //izvsi upit
            ResultSet rs = statement.executeQuery();

            //pristup rezultatima upita
            if (rs.next()) {
                user.setId(rs.getLong("id"));
                user.setFirstname(rs.getString("firstname"));
                user.setLastname(rs.getString("lastname"));             
            }else{
                throw new Exception("Korisnik nije pronadjen!");
            }
                    
            //oslobadjanje resursa
            rs.close();
            statement.close();
            System.out.println("Uspesno ucitavanje objekta User iz baze!");
            return user;
        } catch (Exception ex) {
            System.out.println("Objekat User nije uspesno ucitan iz baze!");
            ex.printStackTrace();
            throw ex;
        }
    }

    public void addPerson(Person person) throws SQLException {
        try {
            String query = "INSERT INTO person (firstname, lastname, birthday, city_fk, gender, married) VALUES (?,?,?,?,?,?)";

            System.out.println("Upit: " + query);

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
            //System.out.println("Result = " + result);
            System.out.println("Objekat Person uspesno dodat u bazu!");

            //pristup generisanom kljucu
            ResultSet rsID = statement.getGeneratedKeys();
            if (rsID.next()) {
                person.setId(rsID.getLong(1));
            }
            rsID.close();
            statement.close();

            System.out.println("Vrednost generisanog primarnog kljuca je: " + person.getId());

        } catch (SQLException ex) {
            System.out.println("Neuspesno dodavanje objekta Person u bazu!\n" + ex.getMessage());
            ex.printStackTrace();
            throw ex;
        }
    }

    public List<City> getAllCity() {
        try {
            List<City> cities = new ArrayList<>();
            String query = "SELECT zipcode, name FROM city";
            System.out.println("Upit: " + query);

            //Pravljenje objekta koji je odgovoran za izvrsavanje upita
            Statement statement = connection.createStatement();
            //izvsi upit
            ResultSet rs = statement.executeQuery(query);

            //pristup rezultatima upita
            while (rs.next()) {
                City city = new City();
                city.setZipcode(rs.getLong("zipcode"));//city.setZipcode(rs.getLong(1));
                city.setName(rs.getString("name"));//city.setName(rs.getString(2));
                cities.add(city);
            }
            //oslobadjanje resursa
            rs.close();
            statement.close();
            System.out.println("Uspesno ucitavanje objekata City iz baze!");
            return cities;
        } catch (SQLException ex) {
            System.out.println("Objekti City nisu uspesno ucitani iz baze!");
        }
        return null;
    }
}
