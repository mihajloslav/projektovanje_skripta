/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package repository.db;

import domain.City;
import domain.Gender;
import domain.Person;
import domain.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseBroker {

    private Connection connection;

    public void connect() throws SQLException {
        try {
            String url = "jdbc:mysql://localhost:3307/prosoft25";
            String user = "root";
            String password = "";
            connection = DriverManager.getConnection(url, user, password);
            connection.setAutoCommit(false);
            System.out.println("Konekcija sa bazom podataka uspesno uspostavljena!");

        } catch (SQLException ex) {
            System.out.println("Greska! Konekcija sa bazom nije uspesno uspostavljena!\n" + ex.getMessage());
            ex.printStackTrace();
            throw ex;
        }
    }

    public void comiit() throws SQLException {
        try {
            connection.commit();
        } catch (SQLException ex) {
            System.out.println("Greska! Operacija sa bazom nije uspesno potvrdjena!\n" + ex.getMessage());
            ex.printStackTrace();
            throw ex;
        }
    }

    public void rollback() throws SQLException {
        try {
            connection.rollback();
        } catch (SQLException ex) {
            System.out.println("Greska! Operacija sa bazom nije uspesno rollbackovana!\n" + ex.getMessage());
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

    public User getUserByUserPass(User user) throws Exception {
        try {
            String query = "SELECT userid, firstname, lastname, username, password FROM user WHERE username=? AND password=?";
            System.out.println("Upit: " + query);

            //Pravljenje objekta koji je odgovoran za izvrsavanje upita
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPassword());
            //izvsi upit
            ResultSet rs = statement.executeQuery();

            //pristup rezultatima upita
            if (rs.next()) {
                user.setUserID(rs.getLong("userid"));
                user.setFirstname(rs.getString("firstname"));
                user.setLastname(rs.getString("lastname"));
            } else {
                throw new Exception("Ne postoji korisnik sa zadatim kredencijalima!");
            }
            //oslobadjanje resursa
            rs.close();
            statement.close();
            System.out.println("Uspesno ucitavanje objekta User iz baze!");
            return user;
        } catch (SQLException ex) {
            System.out.println("Objekat User nije uspesno ucitan iz baze!");
            ex.printStackTrace();
            throw ex;
        }
    }

    public void addCity(City city) throws SQLException {
        try {
            String query = "INSERT INTO city (zip_code, name) VALUES (" + city.getZipcode() + ",'" + city.getName() + "')";

            //Pravljenje objekta koji je odgovoran za izvrsavanje upita
            Statement statement = connection.createStatement();
            //izvsi upit
            int result = statement.executeUpdate(query);
            System.out.println("Objekat City je uspesno dodat u bazu!");
            statement.close();

        } catch (SQLException ex) {
            System.out.println("Neuspesno dodavanje objekta City u bazu!\n" + ex.getMessage());
            ex.printStackTrace();
            throw ex;
        }
    }

    public List<City> getAllCity() {
        try {
            List<City> cities = new ArrayList<>();
            String query = "SELECT zip_code, name FROM city";
            System.out.println("Upit: " + query);

            //Pravljenje objekta koji je odgovoran za izvrsavanje upita
            Statement statement = connection.createStatement();
            //izvsi upit
            ResultSet rs = statement.executeQuery(query);

            //pristup rezultatima upita
            while (rs.next()) {
                City city = new City();
                city.setZipcode(rs.getLong("zip_code"));//city.setZipcode(rs.getLong(1));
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

    public void addPerson(Person person) throws SQLException {
        try {
            String query = "INSERT INTO person (firstname, lastname, birthday, city, gender, married) VALUES (?,?,?,?,?,?)";

            System.out.println("Upit: " + query);

            //Pravljenje objekta koji je odgovoran za izvrsavanje upita
            PreparedStatement statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            //postavljanje vrednosti parametara - TODO
            statement.setString(1, person.getFirstname());
            statement.setString(2, person.getLastname());

            //LocalDate -> java.sql.Date !!!!
            statement.setDate(3, Date.valueOf(person.getBirthday()));
            statement.setLong(4, person.getCity().getZipcode());

            //Enum -> String
            statement.setString(5, person.getGender().toString());
            statement.setBoolean(6, person.isMarried());

            //izvsi upit
            int result = statement.executeUpdate();
            //System.out.println("Result = " + result);
            System.out.println("Objekat Person uspesno dodat u bazu!");

            ResultSet rsID = statement.getGeneratedKeys();
            if (rsID.next()) {
                person.setPersonID(rsID.getLong(1));
            }
            rsID.close();
            statement.close();

            System.out.println("Vrednost generisanog primarnog kljuca je: " + person.getPersonID());

        } catch (SQLException ex) {
            System.out.println("Neuspesno dodavanje objekta Person u bazu!\n" + ex.getMessage());
            ex.printStackTrace();
            throw ex;
        }
    }

    //TODO
    public List<Person> getAllPersons() throws SQLException {
        List<Person> persons = new ArrayList<>();
        try {
            String query = "SELECT p.personID, p.firstname, p.lastname, p.birthday, p.gender, p.married, c.zip_code, c.name FROM Person p INNER JOIN City c ON (p.city=c.zip_code)";
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(query);
            while (rs.next()) {
                Person person = new Person();
                person.setPersonID(rs.getLong("personID"));
                person.setFirstname(rs.getString("firstname"));
                person.setLastname(rs.getString("lastname"));
                person.setBirthday(rs.getDate("birthday").toLocalDate());
                person.setGender(Gender.valueOf(rs.getString("gender")));
                person.setMarried(rs.getBoolean("married"));
                City city = new City(rs.getLong("zip_code"), rs.getString("name"));
                person.setCity(city);
                persons.add(person);
            }
            rs.close();
            statement.close();
            return persons;
        } catch (SQLException ex) {
            ex.printStackTrace();
            throw ex;
        }
    }
}
