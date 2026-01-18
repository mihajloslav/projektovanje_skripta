/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logic;

import domain.City;
import domain.Person;
import domain.User;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import repository.db.DatabaseBroker;

public class Controller {

    private DatabaseBroker dbbr;

    public Controller() {
        dbbr = new DatabaseBroker();
    }

    public User login(User user) throws Exception {
        try {
            dbbr.connect();
        } catch (Exception ex) {
            throw new Exception("Neuspesno povezivanje sa bazom!");
        }
        try {
            User dbUser = dbbr.getUserByUserPass(user);
            dbbr.comiit();
            return user;
        } catch (Exception ex) {
            dbbr.rollback();
            throw new Exception("Neuspesno prijavljivanje na sistem!");
        } finally {
            dbbr.disconnect();
        }
    }

    public List<City> getAllCities() throws Exception {
        try {
            dbbr.connect();
        } catch (Exception ex) {
            throw new Exception("Neuspesno povezivanje sa bazom!");
        }
        try {
            List<City> cities = dbbr.getAllCity();
            dbbr.comiit();
            return cities;
        } catch (Exception ex) {
            dbbr.rollback();
            throw new Exception("Neuspesno prijavljivanje na sistem!");
        } finally {
            dbbr.disconnect();
        }
    }

    //TODO insertPerson() getAllPersons()
    public void insertPerson(Person person) throws Exception {
        try {
            dbbr.connect();
        } catch (SQLException ex) {
            throw new Exception("Neuspesno povezivanje sa bazom!");
        }
        try {
            dbbr.addPerson(person);
            dbbr.comiit();
        } catch (SQLException ex) {
            dbbr.rollback();
            throw new Exception("Neuspesno cuvanje osobe!");
        } finally {
            dbbr.disconnect();
        }
    }

    public void insertPersons(List<Person> persons) throws Exception {
        try {
            dbbr.connect();
        } catch (SQLException ex) {
            throw new Exception("Neuspesno povezivanje sa bazom!");
        }
        try {
            for (Person person : persons) {
                dbbr.addPerson(person);
            }
            dbbr.comiit();
        } catch (SQLException ex) {
            dbbr.rollback();
            throw new Exception("Neuspesno cuvanje osobe!");
        } finally {
            dbbr.disconnect();
        }
    }

    public List<Person> getAllPersons() throws Exception {
        try {
            dbbr.connect();
        } catch (Exception ex) {
            throw new Exception("Neuspesno povezivanje sa bazom!");
        }
        try {
            List<Person> persons = dbbr.getAllPersons();
            dbbr.comiit();
            return persons;
        } catch (Exception ex) {
            dbbr.rollback();
            throw new Exception("Neuspesno ucitavanje osoba!");
        } finally {
            dbbr.disconnect();
        }
    }

}
