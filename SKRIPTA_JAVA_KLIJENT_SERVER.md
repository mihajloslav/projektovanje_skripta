# 📚 JAVA KLIJENT-SERVER ARHITEKTURA - Kompletna Skripta

## 📖 Sadržaj

1. [Uvod u Java JDBC i rad sa bazom podataka](#1-uvod-u-java-jdbc-i-rad-sa-bazom-podataka)
2. [Napredne JDBC operacije](#2-napredne-jdbc-operacije)
3. [Lambda izrazi i funkcionalno programiranje](#3-lambda-izrazi-i-funkcionalno-programiranje)
4. [Stream API](#4-stream-api)
5. [Socket programiranje - Osnove](#5-socket-programiranje---osnove)
6. [Klijent-Server arhitektura - Kompletan projekat](#6-klijent-server-arhitektura---kompletan-projekat)
7. [Arhitekturni obrasci i najbolje prakse](#7-arhitekturni-obrasci-i-najbolje-prakse)
8. [Dijagrami i vizualizacije](#8-dijagrami-i-vizualizacije)

---

## 1. Uvod u Java JDBC i rad sa bazom podataka

### 1.1 Šta je JDBC?

**JDBC (Java Database Connectivity)** je Java API koji omogućava aplikacijama da komuniciraju sa relacionim bazama podataka. JDBC pruža standardizovan način za:
- Uspostavljanje konekcije sa bazom
- Izvršavanje SQL upita
- Obradu rezultata upita
- Upravljanje transakcijama

### 1.2 JDBC Arhitektura

```
┌─────────────────────────┐
│   Java Aplikacija       │
├─────────────────────────┤
│   JDBC API              │
├─────────────────────────┤
│   JDBC Driver Manager   │
├─────────────────────────┤
│   JDBC Driver           │
│   (MySQL, PostgreSQL)   │
├─────────────────────────┤
│   Baza podataka         │
└─────────────────────────┘
```

### 1.3 Osnovni koraci rada sa bazom

#### Korak 1: Učitavanje drajvera (opciono od JDBC 4.0)

```java
try {
    Class.forName("com.mysql.cj.jdbc.Driver");
    System.out.println("Ucitan je driver baze podataka.");
} catch (ClassNotFoundException ex) {
    System.out.println("Greska! Drajver baze podataka nije ucitan!\n" + ex.getMessage());
}
```

**Napomena:** Od JDBC 4.0, drajver se automatski učitava pomoću Service Provider mehanizma, ali eksplicitno učitavanje je još uvek dobra praksa.

#### Korak 2: Uspostavljanje konekcije

```java
String url = "jdbc:mysql://localhost:3307/prosoft25";
String user = "root";
String password = "";
Connection connection = DriverManager.getConnection(url, user, password);
System.out.println("Konekcija sa bazom podataka uspesno uspostavljena!");
```

**Komponente URL-a:**
- `jdbc:mysql://` - protokol i tip baze
- `localhost:3307` - host i port
- `prosoft25` - ime baze podataka

#### Korak 3: Izvršavanje upita

```java
Statement statement = connection.createStatement();
int result = statement.executeUpdate(query);
statement.close();
```

#### Korak 4: Zatvaranje konekcije

```java
try {
    if (connection != null && !connection.isClosed()) {
        connection.close();
        System.out.println("Konekcija sa bazom uspesno raskinuta!");
    }
} catch (SQLException ex) {
    System.out.println("Greska! Konekcija sa bazom nije uspesno raskinuta!\n" + ex.getMessage());
}
```

### 1.4 Kompletan primer - Uspostavljanje konekcije

```java
package primer01;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Primer01 {
    public static void main(String[] args) {
        Connection connection = null;
        try {
            // 1. Učitaj driver
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                System.out.println("Ucitan je driver baze podataka.");
            } catch (ClassNotFoundException ex) {
                System.out.println("Greska! Drajver baze podataka nije ucitan!\n" + ex.getMessage());
            }

            // 2. Uspostavi konekciju
            String url = "jdbc:mysql://localhost:3307/prosoft25";
            String user = "root";
            String password = "";
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("Konekcija sa bazom podataka uspesno uspostavljena!");

        } catch (SQLException ex) {
            System.out.println("Desila se greska: " + ex.getMessage());
        } finally {
            // 3. Raskini konekciju
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                    System.out.println("Konekcija sa bazom uspesno raskinuta!");
                }
            } catch (SQLException ex) {
                System.out.println("Greska! Konekcija sa bazom nije uspesno raskinuta!\n" + ex.getMessage());
            }
        }
    }
}
```

### 1.5 Domain klase

Domain klase predstavljaju entitete iz baze podataka kao Java objekte.

#### Primer: City klasa

```java
package domain;

public class City {
    private Long zipcode;
    private String name;

    public City() {
    }

    public City(Long zipcode, String name) {
        this.zipcode = zipcode;
        this.name = name;
    }

    // Getteri i setteri
    public Long getZipcode() {
        return zipcode;
    }

    public void setZipcode(Long zipcode) {
        this.zipcode = zipcode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return getName();
    }
}
```

**SQL šema:**
```sql
CREATE TABLE `city` (
  `zip_code` bigint(20) NOT NULL,
  `name` varchar(255) NOT NULL,
  PRIMARY KEY (`zip_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
```

---

## 2. Napredne JDBC operacije

### 2.1 INSERT operacija - Dodavanje podataka

```java
package primer02;

import domain.City;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Primer02 {
    public static void main(String[] args) {
        Connection connection = null;
        try {
            // Uspostavi konekciju
            String url = "jdbc:mysql://localhost:3307/prosoft25";
            connection = DriverManager.getConnection(url, "root", "");
            System.out.println("Konekcija sa bazom podataka uspesno uspostavljena!");

            // Kreiraj objekat za ubacivanje
            City city = new City(11000L, "Beograd");
            
            // Formiranje SQL upita
            String query = "INSERT INTO city (zip_code, name) VALUES (" 
                + city.getZipcode() + ",'" + city.getName() + "')";
            System.out.println("Upit: " + query);

            // Izvršavanje upita
            Statement statement = connection.createStatement();
            int result = statement.executeUpdate(query);
            System.out.println("Result = " + result); // Broj uticanih redova
            
            statement.close();

        } catch (SQLException ex) {
            System.out.println("Desila se greska: " + ex.getMessage());
        } finally {
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException ex) {
                System.out.println("Greska prilikom zatvaranja konekcije!");
            }
        }
    }
}
```

**⚠️ OPASNOST: SQL Injection**

Gornji kod je podložan SQL injection napadima! Nikada ne koristite konkatenaciju stringova za formiranje upita.

### 2.2 UPDATE operacija - Ažuriranje podataka

```java
package primer03;

import domain.City;
import java.sql.*;

public class Primer03 {
    public static void main(String[] args) {
        Connection connection = null;
        try {
            String url = "jdbc:mysql://localhost:3307/prosoft25";
            connection = DriverManager.getConnection(url, "root", "");
            System.out.println("Konekcija sa bazom podataka uspesno uspostavljena!");

            City city = new City(11000L, "Belgrade");
            String query = "UPDATE city SET name = '" + city.getName() 
                + "' WHERE zip_code = " + city.getZipcode();
            System.out.println("Upit: " + query);
            
            Statement statement = connection.createStatement();
            int result = statement.executeUpdate(query);
            System.out.println("Result = " + result); // Broj ažuriranih redova
            
            statement.close();
        
        } catch (SQLException ex) {
            System.out.println("Desila se greska: " + ex.getMessage());
        } finally {
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException ex) {
                System.out.println("Greska prilikom zatvaranja konekcije!");
            }
        }
    }
}
```

### 2.3 DELETE operacija - Brisanje podataka

```java
package primer04;

import domain.City;
import java.sql.*;

public class Primer04 {
    public static void main(String[] args) {
        Connection connection = null;
        try {
            String url = "jdbc:mysql://localhost:3307/prosoft25";
            connection = DriverManager.getConnection(url, "root", "");
            
            City city = new City(11000L, "Belgrade");
            String query = "DELETE FROM city WHERE zip_code = " + city.getZipcode();
            System.out.println("Upit: " + query);
            
            Statement statement = connection.createStatement();
            int result = statement.executeUpdate(query);
            System.out.println("Result = " + result); // Broj obrisanih redova
            
            statement.close();
        
        } catch (SQLException ex) {
            System.out.println("Desila se greska: " + ex.getMessage());
        } finally {
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException ex) {
                System.out.println("Greska prilikom zatvaranja konekcije!");
            }
        }
    }
}
```

### 2.4 SELECT operacija - Čitanje podataka

```java
package primer05;

import domain.City;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Primer05 {
    public static void main(String[] args) {
        Connection connection = null;
        try {
            String url = "jdbc:mysql://localhost:3307/prosoft25";
            connection = DriverManager.getConnection(url, "root", "");
            System.out.println("Konekcija sa bazom podataka uspesno uspostavljena!");

            List<City> cities = new ArrayList<>();
            String query = "SELECT zip_code, name FROM city";
            System.out.println("Upit: " + query);
            
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(query); // executeQuery za SELECT
            
            // Iteracija kroz rezultate
            while (rs.next()) {
                City city = new City();
                // Pristup kolonama po imenu ili indeksu (počinje od 1!)
                city.setZipcode(rs.getLong("zip_code")); // ili rs.getLong(1)
                city.setName(rs.getString("name"));      // ili rs.getString(2)
                cities.add(city);
            }
            
            // Oslobađanje resursa
            rs.close();
            statement.close();
        
            // Prikaz rezultata
            for (City city : cities) {
                System.out.println(city);
            }
            
        } catch (SQLException ex) {
            System.out.println("Desila se greska: " + ex.getMessage());
        } finally {
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException ex) {
                System.out.println("Greska prilikom zatvaranja konekcije!");
            }
        }
    }
}
```

**Važne metode ResultSet-a:**
- `rs.next()` - Pomera kursor na sledeći red
- `rs.getLong(columnName)` - Čita Long vrednost
- `rs.getString(columnName)` - Čita String vrednost
- `rs.getDate(columnName)` - Čita Date vrednost
- `rs.getBoolean(columnName)` - Čita Boolean vrednost
- `rs.getInt(columnName)` - Čita Integer vrednost

### 2.5 Rad sa složenim entitetima

#### Person klasa sa vezama

```java
package domain;

import java.time.LocalDate;

public class Person {
    private Long personID;
    private String firstname;
    private String lastname;
    private LocalDate birthday;
    private City city;           // Veza sa City entitetom
    private Gender gender;       // Enum
    private Boolean married;

    public Person() {
    }

    public Person(Long personID, String firstname, String lastname, 
                  LocalDate birthday, City city, Gender gender, Boolean married) {
        this.personID = personID;
        this.firstname = firstname;
        this.lastname = lastname;
        this.birthday = birthday;
        this.city = city;
        this.gender = gender;
        this.married = married;
    }
    
    // Getteri i setteri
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

    @Override
    public String toString() {
        return "Person{" + "personID=" + personID + ", firstname=" + firstname + 
               ", lastname=" + lastname + ", birthday=" + birthday + 
               ", city=" + city + ", gender=" + gender + ", married=" + married + '}';
    }
}
```

#### Gender Enum

```java
package domain;

public enum Gender {
    MALE,
    FEMALE
}
```

### 2.6 Dobijanje automatski generisanog ID-a

Kada baza podataka automatski generiše primarni ključ, možemo ga preuzeti nakon INSERT operacije.

```java
package primer06;

import domain.City;
import domain.Gender;
import domain.Person;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Primer06_1 {
    public static void main(String[] args) {
        Connection connection = null;
        try {
            String url = "jdbc:mysql://localhost:3307/prosoft25";
            connection = DriverManager.getConnection(url, "root", "");
            System.out.println("Konekcija sa bazom podataka uspesno uspostavljena!");

            Person person = new Person(1L, "Pera", "Peric", 
                LocalDate.of(2000, 06, 28), 
                new City(11000L, "Beograd"), 
                Gender.MALE, 
                Boolean.TRUE);
            
            // Formatiranje datuma za SQL
            String query = "INSERT INTO person (firstname, lastname, birthday, city, gender, married) " +
                          "VALUES ('" + person.getFirstname() + "', '" + person.getLastname() + "', '" +
                          person.getBirthday().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + "', " +
                          person.getCity().getZipcode() + ", '" + person.getGender() + "', " +
                          person.isMarried() + ")";
            System.out.println("Upit: " + query);
            
            Statement statement = connection.createStatement();
            
            // KLJUČNA STVAR: Statement.RETURN_GENERATED_KEYS
            int result = statement.executeUpdate(query, Statement.RETURN_GENERATED_KEYS);
            System.out.println("Result = " + result);
            
            // Pristup generisanom ključu
            ResultSet rsID = statement.getGeneratedKeys();
            if (rsID.next()) {
                person.setPersonID(rsID.getLong(1)); // Generisani ID je na poziciji 1
            }
            rsID.close();
            statement.close();
        
            System.out.println("Vrednost generisanog primarnog kljuca je: " + person.getPersonID());
            
        } catch (SQLException ex) {
            System.out.println("Desila se greska: " + ex.getMessage());
        } finally {
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException ex) {
                System.out.println("Greska prilikom zatvaranja konekcije!");
            }
        }
    }
}
```

### 2.7 JOIN upiti - Učitavanje povezanih entiteta

```java
package primer07;

import domain.City;
import domain.Gender;
import domain.Person;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Primer07 {
    public static void main(String[] args) {
        Connection connection = null;
        try {
            String url = "jdbc:mysql://localhost:3307/prosoft25";
            connection = DriverManager.getConnection(url, "root", "");
            System.out.println("Konekcija sa bazom podataka uspesno uspostavljena!");

            List<Person> persons = new ArrayList<>();
            
            // JOIN upit - kombinovanje tabela
            String query = "SELECT p.personid, p.firstname, p.lastname, p.birthday AS rodjis, " +
                          "c.zip_code, c.name, p.gender, p.married " +
                          "FROM person p INNER JOIN city c ON p.city=c.zip_code";
            System.out.println("Upit: " + query);
            
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(query);
            
            // Mapiranje rezultata u objekte
            while (rs.next()) {
                City city = new City();
                Person person = new Person();
                
                person.setPersonID(rs.getLong("p.personid"));
                person.setFirstname(rs.getString("firstname"));
                person.setLastname(rs.getString("lastname"));
                person.setBirthday(rs.getDate("rodjis").toLocalDate());
                
                city.setZipcode(rs.getLong("zip_code"));
                city.setName(rs.getString("name"));
                person.setCity(city);
                
                person.setGender(Gender.valueOf(rs.getString("gender")));
                person.setMarried(rs.getBoolean("married"));
                
                persons.add(person);
            }
            
            rs.close();
            statement.close();
        
            // Prikaz rezultata
            for (Person person : persons) {
                System.out.println(person);
            }
            
        } catch (SQLException ex) {
            System.out.println("Desila se greska: " + ex.getMessage());
        } finally {
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException ex) {
                System.out.println("Greska prilikom zatvaranja konekcije!");
            }
        }
    }
}
```

### 2.8 PreparedStatement - Bezbedni upiti

**PreparedStatement** je bolja alternativa za Statement jer:
- ✅ **Sprečava SQL Injection napade**
- ✅ **Poboljšava performanse** (kompajliranje upita se dešava samo jednom)
- ✅ **Automatski escaped specijalne karaktere**
- ✅ **Čitljiviji kod**

```java
package primer08;

import domain.City;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Primer08 {
    public static void main(String[] args) {
        Connection connection = null;
        try {
            String url = "jdbc:mysql://localhost:3307/prosoft25";
            connection = DriverManager.getConnection(url, "root", "");
            System.out.println("Konekcija sa bazom podataka uspesno uspostavljena!");
            
            // Isključujemo automatsko commit-ovanje
            connection.setAutoCommit(false);

            List<City> cities = new ArrayList<>();
            cities.add(new City(11000L, "Beograd"));
            cities.add(new City(85330L, "Kotor"));
            cities.add(new City(21000L, "Novi Sad"));
            
            // Upit sa parametrima (?)
            String query = "INSERT INTO city (zip_code, name) VALUES (?,?)";
            System.out.println("Upit: " + query);
            
            // PreparedStatement umesto Statement
            PreparedStatement statement = connection.prepareStatement(query);
            
            try {
                for (City city : cities) {
                    // Postavljanje parametara (indeksi počinju od 1!)
                    statement.setLong(1, city.getZipcode());
                    statement.setString(2, city.getName());
                    statement.executeUpdate();
                }
                
                // Potvrđivanje transakcije
                connection.commit();
                System.out.println("Svi upiti su uspesno izvrseni i uspesno je potvrdjena transakcija!");
                
            } catch (SQLException ex) {
                // Poništavanje transakcije u slučaju greške
                connection.rollback();
                System.out.println("Desila se greska prilikom izvrsavanja upita: " + ex.getMessage() +
                                 "\nUspesno ponistena transakcija!");
                throw ex;
            }
            statement.close();
        
        } catch (SQLException ex) {
            System.out.println("Desila se greska: " + ex.getMessage());
        } finally {
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException ex) {
                System.out.println("Greska prilikom zatvaranja konekcije!");
            }
        }
    }
}
```

### 2.9 Transakcije u JDBC

**Transakcija** je logička jedinica rada koja se izvršava kao celina - ili sve operacije uspeju ili se sve poništavaju.

**ACID osobine transakcija:**
- **A**tomicity - Sve ili ništa
- **C**onsistency - Baza ostaje u konzistentnom stanju
- **I**solation - Transakcije ne utiču jedna na drugu
- **D**urability - Promene su trajne nakon commit-a

```java
// Isključi auto-commit
connection.setAutoCommit(false);

try {
    // Više operacija...
    statement1.executeUpdate(query1);
    statement2.executeUpdate(query2);
    statement3.executeUpdate(query3);
    
    // Potvrdi transakciju
    connection.commit();
} catch (SQLException ex) {
    // Poništi sve promene
    connection.rollback();
    throw ex;
}
```

**Važno:**
- Uvek koristi `try-catch` za upravljanje transakcijama
- U `catch` bloku pozovi `rollback()`
- Nakon uspešnih operacija pozovi `commit()`
- Ne zaboravi da vratiš `setAutoCommit(true)` ako je potrebno

---

## 3. Lambda izrazi i funkcionalno programiranje

### 3.1 Šta su Lambda izrazi?

**Lambda izraz** je anonimna funkcija - funkcija bez imena koja se može proslediti kao argument.

**Sintaksa:**
```java
(parametri) -> { telo funkcije }
```

### 3.2 Funkcionalni interfejsi

Lambda izrazi rade sa **funkcionalnim interfejsima** - interfejsima sa **jednom apstraktnom metodom**.

```java
@FunctionalInterface
interface Printer {
    void print(String message);
}
```

### 3.3 Primer: Od klasa do lambda izraza

#### Tradicionalni pristup - Implementacija interfejsa kroz klasu

```java
interface Printer {
    void print(String message);
}

class XmlPrinter implements Printer {
    @Override
    public void print(String message) {
        System.out.println("<xml>" + message + "</xml>");
    }
}

// Upotreba
Printer xmlPrinter = new XmlPrinter();
xmlPrinter.print("Moja poruka...");
```

#### Anonimna klasa

```java
Printer htmlPrinter = new Printer() {
    @Override
    public void print(String message) {
        System.out.println("<html>" + message + "</html>");
    }
};
htmlPrinter.print("Moja poruka");
```

#### Lambda izraz - Kratak i čitljiv

```java
// Sa vitičastim zagradama
Printer jsonPrinter = (message) -> {
    System.out.println("{\"message\": \"" + message + "\"}");
};

// Bez vitičastih zagrada (za jednu liniju)
Printer plainPrinter = (message) -> System.out.println(message);

// Bez zagrada oko parametra (ako je samo jedan)
Printer simplePrinter = message -> System.out.println(message);

// Upotreba
plainPrinter.print("Moja poruka");
```

### 3.4 Kompletan primer

```java
package javalambda;

public class JavaLambda {
    public static void main(String[] args) {
        // 1. Tradicionalna klasa
        Printer xmlPrinter = new XmlPrinter();
        xmlPrinter.print("Moja poruka...");
       
        // 2. Anonimna klasa
        Printer htmlPrinter = new Printer() {
            @Override
            public void print(String message) {
                System.out.println("<html>" + message + "</html>");
            }
        };
        htmlPrinter.print("Moja poruka");
       
        // 3. Lambda izraz
        Printer plainPrinter = (message) -> System.out.println(message);
        plainPrinter.print("Moja poruka");
    }
}

interface Printer {
    void print(String message);
}

class XmlPrinter implements Printer {
    @Override
    public void print(String message) {
        System.out.println("<xml>" + message + "</xml>");
    }
}
```

### 3.5 Ugrađeni funkcionalni interfejsi

Java 8 donosi mnogo ugrađenih funkcionalnih interfejsa u `java.util.function` paketu:

#### Predicate<T> - Testira uslov

```java
Predicate<Integer> isEven = num -> num % 2 == 0;
System.out.println(isEven.test(4));  // true
System.out.println(isEven.test(5));  // false
```

#### Function<T, R> - Transformiše tip T u tip R

```java
Function<String, Integer> stringLength = str -> str.length();
System.out.println(stringLength.apply("Hello"));  // 5
```

#### Consumer<T> - Prima argument, ne vraća ništa

```java
Consumer<String> printer = msg -> System.out.println(msg);
printer.accept("Hello World");
```

#### Supplier<T> - Ne prima argumente, vraća vrednost

```java
Supplier<LocalDate> currentDate = () -> LocalDate.now();
System.out.println(currentDate.get());
```

---

## 4. Stream API

### 4.1 Šta je Stream API?

**Stream API** omogućava funkcionalno programiranje nad kolekcijama podataka. Stream ne menja originalnu kolekciju već kreira novi pipeline obrade podataka.

**Stream pipeline sastoji se od:**
1. **Izvor (Source)** - kolekcija, array, generator
2. **Intermedijarne operacije** - filter, map, sorted (vraćaju Stream)
3. **Terminalna operacija** - collect, count, forEach (vraća rezultat)

### 4.2 Tradicionalni vs Stream pristup

#### Tradicionalni pristup - Brojanje parnih brojeva

```java
List<Integer> intList = new ArrayList<>();
intList.add(10);
intList.add(3);
intList.add(2);
intList.add(8);
intList.add(5);

int count = 0;
for (Integer value : intList) {
    if (value % 2 == 0) {
        count++;
    }
}
System.out.println("broj parnih: " + count);
```

#### Stream pristup

```java
Predicate<Integer> isEven = (num) -> num % 2 == 0;

long count = intList.stream()
                    .filter(isEven)
                    .count();

System.out.println("broj parnih: " + count);
```

Ili još kraće:

```java
long count = intList.stream()
                    .filter(num -> num % 2 == 0)
                    .count();
```

### 4.3 Glavne Stream operacije

#### Intermedijarne operacije (vraćaju Stream)

**filter()** - Filtrira elemente prema uslovu
```java
List<Integer> evenNumbers = intList.stream()
    .filter(n -> n % 2 == 0)
    .collect(Collectors.toList());
```

**map()** - Transformiše elemente
```java
List<String> names = persons.stream()
    .map(person -> person.getFirstname())
    .collect(Collectors.toList());
```

**sorted()** - Sortira elemente
```java
List<Integer> sorted = intList.stream()
    .sorted()
    .collect(Collectors.toList());
```

**distinct()** - Uklanja duplikate
```java
List<Integer> unique = intList.stream()
    .distinct()
    .collect(Collectors.toList());
```

**limit(n)** - Uzima prvih n elemenata
```java
List<Integer> firstThree = intList.stream()
    .limit(3)
    .collect(Collectors.toList());
```

**skip(n)** - Preskače prvih n elemenata
```java
List<Integer> afterFirst = intList.stream()
    .skip(1)
    .collect(Collectors.toList());
```

#### Terminalne operacije (vraćaju rezultat)

**collect()** - Prikuplja rezultate u kolekciju
```java
List<Integer> result = stream.collect(Collectors.toList());
Set<Integer> resultSet = stream.collect(Collectors.toSet());
```

**forEach()** - Iterira kroz elemente
```java
intList.stream()
    .filter(n -> n > 5)
    .forEach(System.out::println);
```

**count()** - Broji elemente
```java
long count = intList.stream()
    .filter(n -> n > 5)
    .count();
```

**reduce()** - Redukuje sve elemente u jednu vrednost
```java
int sum = intList.stream()
    .reduce(0, (a, b) -> a + b);
```

**anyMatch()** / **allMatch()** / **noneMatch()**
```java
boolean hasEven = intList.stream().anyMatch(n -> n % 2 == 0);
boolean allEven = intList.stream().allMatch(n -> n % 2 == 0);
boolean noneNegative = intList.stream().noneMatch(n -> n < 0);
```

**findFirst()** / **findAny()**
```java
Optional<Integer> first = intList.stream()
    .filter(n -> n > 5)
    .findFirst();
```

### 4.4 Kompletan primer Stream API

```java
package javastream;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class JavaStream {
    public static void main(String[] args) {
        List<Integer> intList = new ArrayList<>() {
            {
                add(10);
                add(3);
                add(2);
                add(8);
                add(5);
            }
        };
        
        // Tradicionalni pristup
        int count = 0;
        for (Integer value : intList) {
            if (value % 2 == 0) {
                count++;
            }
        }
        System.out.println("broj parnih: " + count);
        
        // Stream pristup
        Predicate<Integer> isEven = (num) -> num % 2 == 0;
        System.out.println("broj parnih: " + intList.stream().filter(isEven).count());
        
        // Stream pipeline: IZVOR -> OPERACIJE -> TERMINALNA OPERACIJA
    }
}
```

---

## 5. Socket programiranje - Osnove

### 5.1 Šta je Socket?

**Socket** je krajnja tačka dvosmerne komunikacije između dva programa na mreži. Omogućava razmenu podataka između klijenta i servera.

### 5.2 Tipovi Socketa

- **ServerSocket** - Server socket koji čeka konekcije na određenom portu
- **Socket** - Klijent socket koji se povezuje na server

### 5.3 Komunikacioni model

```
┌─────────────┐                 ┌─────────────┐
│   KLIJENT   │                 │   SERVER    │
├─────────────┤                 ├─────────────┤
│   Socket    │◄───────────────►│ServerSocket │
│             │   TCP/IP        │             │
│   connect() │───────────────►│  accept()   │
│             │                 │             │
│OutputStream│───── Poruka ───►│ InputStream │
│ InputStream │◄──── Odgovor ──│OutputStream │
└─────────────┘                 └─────────────┘
```

### 5.4 Osnovni koraci - Server strana

```java
// 1. Kreiraj ServerSocket na portu
ServerSocket serverSocket = new ServerSocket(9000);

// 2. Čekaj na klijenta (blokira izvršavanje)
Socket clientSocket = serverSocket.accept();

// 3. Komuniciraj sa klijentom
InputStream in = clientSocket.getInputStream();
OutputStream out = clientSocket.getOutputStream();

// 4. Zatvori konekciju
clientSocket.close();
serverSocket.close();
```

### 5.5 Osnovni koraci - Klijent strana

```java
// 1. Poveži se na server (host i port)
Socket socket = new Socket("localhost", 9000);

// 2. Komuniciraj sa serverom
InputStream in = socket.getInputStream();
OutputStream out = socket.getOutputStream();

// 3. Zatvori konekciju
socket.close();
```

### 5.6 Praktičan primer - Jednostavna chat aplikacija

#### Server aplikacija

```java
package serverapp;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerApp {
    public static void main(String[] args) {
        try {
            // Kreiraj server socket na portu 9000
            ServerSocket sSocket = new ServerSocket(9000);
            System.out.println("SERVER: Cekam klijenta");
            
            // Čekaj da se klijent poveže
            Socket socket = sSocket.accept();
            System.out.println("SERVER: Povezao se klijent.");

            while (true) {
                // 1. Pročitaj poruku od klijenta
                BufferedReader inSocket = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
                );
                String clientMessage = inSocket.readLine();

                // 2. Prikaži poruku klijenta
                System.out.println("KLIJENT: " + clientMessage);

                // 3. Prihvati poruku sa tastature
                System.out.println("<SERVER>:");
                BufferedReader inKeyboard = new BufferedReader(
                    new InputStreamReader(System.in)
                );
                String serverMessage = inKeyboard.readLine();

                // 4. Pošalji poruku klijentu
                PrintWriter outSocket = new PrintWriter(socket.getOutputStream(), true);
                outSocket.println(serverMessage);
            }

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
```

#### Klijent aplikacija

```java
package clientapp;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientApp {
    public static void main(String[] args) {
        try {
            System.out.println("KLIJENT: Pokusavam da se povezem");
            
            // Poveži se na server (localhost, port 9000)
            Socket socket = new Socket("localhost", 9000);
            System.out.println("KLIJENT: Povezao sam se");
            
            BufferedReader inKeyboard = null;
            BufferedReader inSocket = null;
            PrintWriter outSocket = null;
            String serverMessage = "";
            
            while (!serverMessage.equalsIgnoreCase("kraj")) {
                // 1. Prihvati poruku sa tastature
                System.out.println("KLIJENT:");
                inKeyboard = new BufferedReader(
                    new InputStreamReader(System.in)
                );
                String clientMessage = inKeyboard.readLine();

                // 2. Pošalji poruku serveru
                outSocket = new PrintWriter(socket.getOutputStream(), true);
                outSocket.println(clientMessage);

                // 3. Prihvati odgovor od servera
                inSocket = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
                );
                serverMessage = inSocket.readLine();
                
                // 4. Prikaži poruku servera
                System.out.println("<SERVER>:" + serverMessage);
            }

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
```

### 5.7 Ključne klase za Stream komunikaciju

#### BufferedReader - Čitanje teksta

```java
BufferedReader reader = new BufferedReader(
    new InputStreamReader(socket.getInputStream())
);
String line = reader.readLine(); // Čita liniju teksta
```

#### PrintWriter - Pisanje teksta

```java
PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
writer.println("Poruka"); // Šalje liniju teksta
// true = auto-flush (automatski prazni bafer)
```

#### ObjectInputStream/ObjectOutputStream - Razmena objekata

```java
// Slanje objekta
ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
out.writeObject(myObject);
out.flush();

// Primanje objekta
ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
MyClass obj = (MyClass) in.readObject();
```

**Važno:** Objekti moraju biti **Serializable**!

```java
public class MyClass implements Serializable {
    private static final long serialVersionUID = 1L;
    // ...
}
```

### 5.8 Višenitni server (MultiThreaded Server)

Problem: `accept()` blokira thread, tako da server može da opslužuje samo jednog klijenta.

**Rešenje:** Kreiranje novog thread-a za svakog klijenta.

```java
public class MultiThreadedServer {
    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(9000);
            System.out.println("Server je pokrenut...");
            
            while (true) {
                // Čekaj na novog klijenta
                Socket clientSocket = serverSocket.accept();
                System.out.println("Novi klijent povezan!");
                
                // Kreiraj novi thread za klijenta
                ClientHandler handler = new ClientHandler(clientSocket);
                Thread thread = new Thread(handler);
                thread.start();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}

class ClientHandler implements Runnable {
    private Socket socket;
    
    public ClientHandler(Socket socket) {
        this.socket = socket;
    }
    
    @Override
    public void run() {
        try {
            // Obrada komunikacije sa klijentom
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            
            String message;
            while ((message = in.readLine()) != null) {
                System.out.println("Primljeno: " + message);
                out.println("Echo: " + message);
            }
            
            socket.close();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
```

---

## 6. Klijent-Server arhitektura - Kompletan projekat

### 6.1 Arhitektura višeslojne aplikacije

Profesionalna klijent-server aplikacija sastoji se od **tri odvojena projekta**:

```
┌────────────────────────────────────────────────────────┐
│                  KLIJENT APLIKACIJA                    │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐ │
│  │  UI Layer    │  │ UI Controller│  │    Main      │ │
│  │  (Forms)     │──│              │──│              │ │
│  └──────────────┘  └──────────────┘  └──────────────┘ │
└───────────────────────────┬────────────────────────────┘
                            │
                            │ Socket (Request/Response)
                            │
┌───────────────────────────┴────────────────────────────┐
│                ZAJEDNIČKA BIBLIOTEKA                   │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐ │
│  │   Domain     │  │Communication │  │   Sender/    │ │
│  │   (POJO)     │  │  (Protocol)  │  │   Receiver   │ │
│  └──────────────┘  └──────────────┘  └──────────────┘ │
└───────────────────────────┬────────────────────────────┘
                            │
                            │ Socket (Request/Response)
                            │
┌───────────────────────────┴────────────────────────────┐
│                  SERVER APLIKACIJA                     │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐ │
│  │    Main      │  │    Server    │  │  Controller  │ │
│  │              │──│   (Socket)   │──│  (Business)  │ │
│  └──────────────┘  └──────────────┘  └──────────────┘ │
│                           │                            │
│                    ┌──────┴──────┐                     │
│                    │ DatabaseBroker│                   │
│                    └───────┬───────┘                   │
└────────────────────────────┴────────────────────────────┘
                             │
                      ┌──────┴──────┐
                      │   DATABASE  │
                      └─────────────┘
```

### 6.2 Projektna struktura

#### **JavaPSCommonApp** - Zajednička biblioteka

Sadrži sve klase koje dele klijent i server:

```
JavaPSCommonApp/
├── src/
│   ├── domain/              # Domenski objekti (entiteti)
│   │   ├── City.java
│   │   ├── Person.java
│   │   ├── User.java
│   │   └── Gender.java
│   └── communication/       # Komunikacioni protokol
│       ├── Request.java     # Zahtev klijenta
│       ├── Response.java    # Odgovor servera
│       ├── Operation.java   # Enum sa operacijama
│       ├── Sender.java      # Slanje objekata
│       └── Receiver.java    # Primanje objekata
└── build.xml
```

#### **JavaPSServerApp** - Server aplikacija

```
JavaPSServerApp/
├── src/
│   ├── main/
│   │   └── Main.java        # Pokretanje servera
│   ├── server/
│   │   └── Server.java      # Socket server logika
│   ├── logic/
│   │   └── Controller.java  # Poslovna logika
│   └── repository/
│       └── db/
│           └── DatabaseBroker.java  # Pristup bazi
└── build.xml
```

#### **JavaPSClientApp** - Klijent aplikacija

```
JavaPSClientApp/
├── src/
│   ├── main/
│   │   └── Main.java        # Pokretanje klijenta
│   ├── ui/
│   │   └── form/            # Swing forme
│   │       ├── FrmLogin.java
│   │       ├── FrmMain.java
│   │       └── FrmNewPerson.java
│   └── uicontroller/
│       └── Controller.java  # Komunikacija sa serverom
└── build.xml
```

### 6.3 CommonApp - Domain objekti

#### Domain klase moraju biti **Serializable**

```java
package domain;

import java.io.Serializable;

public class City implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Long zipcode;
    private String name;

    public City() {
    }

    public City(Long zipcode, String name) {
        this.zipcode = zipcode;
        this.name = name;
    }

    public Long getZipcode() {
        return zipcode;
    }

    public void setZipcode(Long zipcode) {
        this.zipcode = zipcode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}
```

```java
package domain;

import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Long id;
    private String firstname;
    private String lastname;
    private String username;
    private String password;

    public User() {
    }

    // Getteri i setteri...
}
```

### 6.4 CommonApp - Komunikacioni protokol

#### Operation - Enum sa operacijama

```java
package communication;

public enum Operation {
    LOGIN,
    GET_ALL_CITIES,
    ADD_PERSON,
    UPDATE_PERSON,
    DELETE_PERSON,
    GET_ALL_PERSONS,
    SEARCH_PERSONS
}
```

#### Request - Zahtev od klijenta

```java
package communication;

import java.io.Serializable;

public class Request implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Operation operation;
    private Object argument;

    public Request() {
    }

    public Request(Operation operation, Object argument) {
        this.operation = operation;
        this.argument = argument;
    }

    public Operation getOperation() {
        return operation;
    }

    public void setOperation(Operation operation) {
        this.operation = operation;
    }

    public Object getArgument() {
        return argument;
    }

    public void setArgument(Object argument) {
        this.argument = argument;
    }

    @Override
    public String toString() {
        return "Request{" + "operation=" + operation + ", argument=" + argument + '}';
    }
}
```

#### Response - Odgovor od servera

```java
package communication;

import java.io.Serializable;

public class Response implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Object result;
    private Exception exception;

    public Response() {
    }

    public Response(Object result, Exception exception) {
        this.result = result;
        this.exception = exception;
    }

    public Object getResult() {
        return result;
    }

    public void setResult(Object result) {
        this.result = result;
    }

    public Exception getException() {
        return exception;
    }

    public void setException(Exception exception) {
        this.exception = exception;
    }

    @Override
    public String toString() {
        return "Response{" + "result=" + result + ", exception=" + exception + '}';
    }
}
```

#### Sender - Slanje objekata preko socketa

```java
package communication;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class Sender {
    private Socket socket;

    public Sender(Socket socket) {
        this.socket = socket;
    }
    
    public void send(Object object) throws Exception {
        try {
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.writeObject(object);
            out.flush();
        } catch (IOException ex) {
            ex.printStackTrace();
            throw new Exception("Error sending object: \n" + ex.getMessage());
        }
    }
}
```

#### Receiver - Primanje objekata preko socketa

```java
package communication;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.Socket;

public class Receiver {
    private Socket socket;

    public Receiver(Socket socket) {
        this.socket = socket;
    }
    
    public Object receive() throws Exception {
        try {
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            return in.readObject();
        } catch (IOException | ClassNotFoundException ex) {
            ex.printStackTrace();
            throw new Exception("Error receiving object!\n" + ex.getMessage());
        }
    }
}
```

### 6.5 Server - Socket Server

```java
package server;

import communication.Receiver;
import communication.Request;
import communication.Response;
import communication.Sender;
import domain.Person;
import domain.User;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import logic.Controller;

public class Server {
    private Sender sender;
    private Receiver receiver;
    private Controller controller;

    public Server() {
        this.controller = new Controller();
    }
    
    public void startServer() {
        try {
            ServerSocket serverSocket = new ServerSocket(9000);
            System.out.println("Waiting for connection...");
            
            Socket clientSocket = serverSocket.accept();

            sender = new Sender(clientSocket);
            receiver = new Receiver(clientSocket);
            
            while (true) {
                try {
                    // 1. Primi zahtev od klijenta
                    Request request = (Request) receiver.receive();
                    Response response = new Response();

                    try {
                        // 2. Obradi zahtev prema operaciji
                        switch (request.getOperation()) {
                            case LOGIN:
                                User user = (User) request.getArgument();
                                response.setResult(controller.login(user));
                                break;
                                
                            case GET_ALL_CITIES:
                                response.setResult(controller.getAllCities());
                                break;
                                
                            case ADD_PERSON:
                                Person person = (Person) request.getArgument();
                                controller.createPerson(person);
                                response.setResult(person);
                                break;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        response.setException(e);
                    }
                    
                    // 3. Pošalji odgovor klijentu
                    sender.send(response);

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
```
