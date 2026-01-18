/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package domain;

import java.time.LocalDate;

/**
 *
 * @author korisnik
 */
public class Person {
    private Long personID;
    private String firstname;
    private String lastname;
    private LocalDate birthday;
    private City city;
    private Gender gender;
    private Boolean married;

    public Person() {
    }

    public Person(String firstname, String lastname, LocalDate birthday, City city, Gender gender, Boolean merried) {
        this.firstname = firstname;
        this.lastname = lastname;
        this.birthday = birthday;
        this.city = city;
        this.gender = gender;
        this.married = merried;
    }
    
    public Person(Long personID, String firstname, String lastname, LocalDate birthday, City city, Gender gender, Boolean merried) {
        this.personID = personID;
        this.firstname = firstname;
        this.lastname = lastname;
        this.birthday = birthday;
        this.city = city;
        this.gender = gender;
        this.married = merried;
    }
    
    
    public Long getPersonID() {
        return personID;
    }

    public void setPersonID(Long personID) {
        this.personID = personID;
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public void setBirthday(LocalDate birthday) {
        this.birthday = birthday;
    }

    public City getCity() {
        return city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public Boolean isMarried() {
        return married;
    }

    public void setMarried(Boolean married) {
        this.married = married;
    }


}
