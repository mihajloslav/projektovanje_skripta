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

### 2.8 PreparedStatement - Bezbedni upiti ⚡

**PreparedStatement** je bolja alternativa za Statement i UVEK bi trebalo da se koristi umesto običnog Statement-a!

#### ⚠️ Zašto Statement nije bezbedan?

```java
// ❌ OPASNO - SQL Injection napad!
String username = "admin";
String password = "' OR '1'='1"; // Hakerski input!

String query = "SELECT * FROM user WHERE username='" + username + 
               "' AND password='" + password + "'";
// Rezultat: SELECT * FROM user WHERE username='admin' AND password='' OR '1'='1'
// Ovo vraća SVE korisnike jer je '1'='1' uvek TRUE!

Statement stmt = connection.createStatement();
ResultSet rs = stmt.executeQuery(query);
// Haker je ušao bez lozinke! 😱
```

#### ✅ PreparedStatement sprečava SQL Injection

```java
// ✅ BEZBEDNO - Parametrizovani upit
String query = "SELECT * FROM user WHERE username=? AND password=?";

PreparedStatement stmt = connection.prepareStatement(query);
stmt.setString(1, username);  // Automatski escapes specijalne karaktere
stmt.setString(2, password);  // ' OR '1'='1 se tretira kao obična STRING vrednost

ResultSet rs = stmt.executeQuery();
// Napad je blokiran! 🛡️
```

#### 🚀 PreparedStatement je brži!

```java
// ❌ Statement - sporo za više upita
for (int i = 0; i < 1000; i++) {
    String query = "INSERT INTO person (name, age) VALUES ('" + name + "', " + age + ")";
    Statement stmt = conn.createStatement();
    stmt.executeUpdate(query);  // Kompajlira se 1000 puta!
    stmt.close();
}

// ✅ PreparedStatement - brzo!
String query = "INSERT INTO person (name, age) VALUES (?, ?)";
PreparedStatement stmt = conn.prepareStatement(query);  // Kompajlira se JEDNOM!

for (int i = 0; i < 1000; i++) {
    stmt.setString(1, name);
    stmt.setInt(2, age);
    stmt.executeUpdate();  // Samo izvršava, ne kompajlira ponovo
}
stmt.close();
```

#### 📝 Kako koristiti PreparedStatement

**Korak 1:** Kreiraj upit sa **?** umesto vrednosti
```java
String query = "INSERT INTO person (firstname, lastname, age) VALUES (?, ?, ?)";
```

**Korak 2:** Pripremi PreparedStatement
```java
PreparedStatement stmt = connection.prepareStatement(query);
```

**Korak 3:** Postavi parametre (brojanje počinje od 1!)
```java
stmt.setString(1, "Petar");     // Prvi ?
stmt.setString(2, "Petrović");  // Drugi ?
stmt.setInt(3, 25);             // Treći ?
```

**Korak 4:** Izvrši upit
```java
int rows = stmt.executeUpdate();  // Za INSERT, UPDATE, DELETE
// ili
ResultSet rs = stmt.executeQuery();  // Za SELECT
```

#### 🎯 Metode za postavljanje parametara

```java
PreparedStatement stmt = conn.prepareStatement(
    "INSERT INTO person (name, age, salary, birthday, married, data) VALUES (?,?,?,?,?,?)"
);

// String
stmt.setString(1, "Ana Anić");

// Brojevi
stmt.setInt(2, 25);
stmt.setLong(3, 50000L);
stmt.setDouble(4, 3.14);

// Datumi
stmt.setDate(5, Date.valueOf("2000-01-15"));
stmt.setDate(5, Date.valueOf(LocalDate.now()));
stmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));

// Boolean
stmt.setBoolean(6, true);

// Null vrednosti
stmt.setNull(7, Types.VARCHAR);
stmt.setNull(8, Types.INTEGER);

// Byte array (za slike, fajlove)
byte[] data = Files.readAllBytes(Path.of("image.jpg"));
stmt.setBytes(9, data);
```

#### 💡 Kompletan primer sa transakcijama

```java
package primer08;

import domain.City;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Primer08 {
    public static void main(String[] args) {
        Connection connection = null;
        PreparedStatement statement = null;
        
        try {
            // 1. Uspostavi konekciju
            String url = "jdbc:mysql://localhost:3307/prosoft25";
            connection = DriverManager.getConnection(url, "root", "");
            System.out.println("Konekcija sa bazom podataka uspesno uspostavljena!");
            
            // 2. Isključi auto-commit (ručno upravljanje transakcijama)
            connection.setAutoCommit(false);

            // 3. Pripremi podatke
            List<City> cities = new ArrayList<>();
            cities.add(new City(11000L, "Beograd"));
            cities.add(new City(85330L, "Kotor"));
            cities.add(new City(21000L, "Novi Sad"));
            
            // 4. Pripremi upit
            String query = "INSERT INTO city (zip_code, name) VALUES (?, ?)";
            System.out.println("Upit: " + query);
            statement = connection.prepareStatement(query);
            
            try {
                // 5. Izvrši sve operacije
                for (City city : cities) {
                    statement.setLong(1, city.getZipcode());    // Prvi ?
                    statement.setString(2, city.getName());     // Drugi ?
                    statement.executeUpdate();
                    System.out.println("Dodat grad: " + city.getName());
                }
                
                // 6. Ako su sve operacije uspešne - COMMIT
                connection.commit();
                System.out.println("✓ Svi upiti su uspesno izvrseni i transakcija je potvrdjena!");
                
            } catch (SQLException ex) {
                // 7. Ako bilo šta pođe po zlu - ROLLBACK
                connection.rollback();
                System.out.println("✗ Greska prilikom izvrsavanja upita: " + ex.getMessage());
                System.out.println("✓ Transakcija je ponistena!");
                throw ex;
            }
        
        } catch (SQLException ex) {
            System.out.println("Desila se greska: " + ex.getMessage());
            ex.printStackTrace();
        } finally {
            // 8. UVEK zatvori resurse
            try {
                if (statement != null) statement.close();
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                    System.out.println("Konekcija sa bazom uspesno raskinuta!");
                }
            } catch (SQLException ex) {
                System.out.println("Greska prilikom zatvaranja konekcije!");
            }
        }
    }
}
```

#### 📊 Statement vs PreparedStatement - Uporedni prikaz

| Feature | Statement | PreparedStatement |
|---------|-----------|-------------------|
| **SQL Injection** | ❌ Ranjiv | ✅ Zaštićen |
| **Performanse** | ❌ Sporo (kompajlira svaki put) | ✅ Brzo (kompajlira jednom) |
| **Čitljivost** | ❌ Težak za čitanje | ✅ Čitljiv |
| **Specijalni karakteri** | ❌ Mora ručno escape-ovati | ✅ Automatski |
| **Batch operacije** | ❌ Teško | ✅ Lako |
| **Parametrizacija** | ❌ Konkatenacija stringova | ✅ Sigurno postavljanje parametara |

**Pravilo:** **UVEK koristi PreparedStatement** osim ako upitu ne treba parametar (vrlo retko)!

### 2.9 Transakcije u JDBC - Sve ili ništa! ⚛️

**Transakcija** je logička jedinica rada koja se izvršava kao celina - **ili sve operacije uspeju ili se sve poništavaju**.

#### 🎯 Šta je transakcija?

Zamislite bankovni transfer:
```
1. Smanji račun A za 100 dinara
2. Povećaj račun B za 100 dinara
```

**Problem:** Šta ako server padne nakon koraka 1?
- Račun A je umanjen za 100 din
- Račun B nije dobio 100 din
- **Novac je nestao!** 😱

**Rešenje:** **Transakcija!**
- Ako oba koraka uspeju → COMMIT (potvrdi)
- Ako bilo šta ne uspe → ROLLBACK (vrati sve nazad)

#### ACID osobine transakcija

**A**tomicity (Atomičnost)
- Sve operacije uspevaju ili sve padaju
- Nema pola-pola stanja

**C**onsistency (Konzistentnost)
- Baza ostaje u valideom stanju
- Ograničenja (constraints) se poštuju

**I**solation (Izolacija)
- Transakcije ne utiču jedna na drugu
- Svaka transakcija vidi konzistentno stanje

**D**urability (Trajnost)
- Nakon commit-a, promene su trajne
- Čak i ako server padne, promene ostaju

#### 🔧 Kako koristiti transakcije u JDBC-u

**Korak 1:** Isključi auto-commit
```java
connection.setAutoCommit(false);
```

**Korak 2:** Izvrši više operacija
```java
try {
    statement1.executeUpdate(query1);
    statement2.executeUpdate(query2);
    statement3.executeUpdate(query3);
    
    // Ako sve prođe OK - COMMIT
    connection.commit();
} catch (SQLException ex) {
    // Ako bilo šta ne uspe - ROLLBACK
    connection.rollback();
    throw ex;
}
```

**Korak 3:** Vrati auto-commit (opciono)
```java
connection.setAutoCommit(true);
```

#### 💡 Detaljni primer - Bankarski transfer

```java
public class BankTransfer {
    public static void transferMoney(Connection conn, int fromAccount, int toAccount, double amount) 
            throws SQLException {
        
        // Isključi auto-commit
        conn.setAutoCommit(false);
        
        PreparedStatement deductStmt = null;
        PreparedStatement addStmt = null;
        
        try {
            // Korak 1: Proveri da li ima dovoljno novca
            PreparedStatement checkStmt = conn.prepareStatement(
                "SELECT balance FROM account WHERE id = ?"
            );
            checkStmt.setInt(1, fromAccount);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                double balance = rs.getDouble("balance");
                if (balance < amount) {
                    throw new SQLException("Nedovoljno sredstava!");
                }
            } else {
                throw new SQLException("Račun ne postoji!");
            }
            rs.close();
            checkStmt.close();
            
            // Korak 2: Oduzmi novac sa prvog računa
            deductStmt = conn.prepareStatement(
                "UPDATE account SET balance = balance - ? WHERE id = ?"
            );
            deductStmt.setDouble(1, amount);
            deductStmt.setInt(2, fromAccount);
            int rows1 = deductStmt.executeUpdate();
            System.out.println("Oduzeto " + amount + " sa računa " + fromAccount);
            
            // !!! Ovde može pasti server - transakcija štiti podatke !!!
            
            // Korak 3: Dodaj novac na drugi račun
            addStmt = conn.prepareStatement(
                "UPDATE account SET balance = balance + ? WHERE id = ?"
            );
            addStmt.setDouble(1, amount);
            addStmt.setInt(2, toAccount);
            int rows2 = addStmt.executeUpdate();
            System.out.println("Dodato " + amount + " na račun " + toAccount);
            
            // Ako su oba updata uspešna - COMMIT
            conn.commit();
            System.out.println("✓ Transfer uspešno završen!");
            
        } catch (SQLException ex) {
            // Ako bilo šta ne uspe - ROLLBACK
            System.out.println("✗ Greška tokom transfera: " + ex.getMessage());
            System.out.println("⟲ Vraćam sve promene nazad...");
            conn.rollback();
            System.out.println("✓ Sve promene su poništene!");
            throw ex;
            
        } finally {
            // Zatvori resurse
            if (deductStmt != null) deductStmt.close();
            if (addStmt != null) addStmt.close();
        }
    }
}
```

#### 🎬 Scenario bez transakcije (LOŠE!)

```java
// ❌ BEZ TRANSAKCIJE
connection.setAutoCommit(true);  // Svaki upit se commit-uje odmah!

// Oduzmi novac
stmt.executeUpdate("UPDATE account SET balance = balance - 100 WHERE id = 1");
// COMMIT se dešava ovde!

// Server pada! 💥

// Dodaj novac (nikada se ne izvrši)
stmt.executeUpdate("UPDATE account SET balance = balance + 100 WHERE id = 2");

// Rezultat: Novac je nestao! 😱
```

#### ✅ Scenario sa transakcijom (DOBRO!)

```java
// ✅ SA TRANSAKCIJOM
connection.setAutoCommit(false);  // Ručno upravljanje

try {
    // Oduzmi novac
    stmt.executeUpdate("UPDATE account SET balance = balance - 100 WHERE id = 1");
    // Još nije commit-ovano!
    
    // Server pada! 💥
    
    // Dodaj novac
    stmt.executeUpdate("UPDATE account SET balance = balance + 100 WHERE id = 2");
    
    connection.commit();  // Tek ovde se commit-uje SVE
    
} catch (Exception ex) {
    connection.rollback();  // Ako server padne, SVE se poništava!
}

// Rezultat: Novac je bezbedan! 🛡️
```

#### 🎯 Pravila za transakcije

1. **UVEK koristi try-catch-finally**
   ```java
   connection.setAutoCommit(false);
   try {
       // Operacije
       connection.commit();
   } catch (SQLException ex) {
       connection.rollback();
       throw ex;
   } finally {
       connection.close();
   }
   ```

2. **Uvek radi ROLLBACK u catch bloku**
   - Ako dođe do greške, SVE promene moraju biti poništene

3. **COMMIT samo kada su SVE operacije uspešne**
   - Ne commit-uj posle svake operacije
   - Commit-uj na kraju kada sve prođe

4. **Zatvori resurse u finally bloku**
   - Konekcije, Statement-i, ResultSet-ovi

5. **Ne zaboravi setAutoCommit(false)**
   - Bez ovoga, svaka operacija se automatski commit-uje
   - Transakcija nema smisla

#### 🔍 Kada koristiti transakcije?

**UVEK koristi transakcije kada:**
- ✅ Više operacija mora da uspe zajedno (bankarski transfer)
- ✅ Upisujete u više tabela odjednom
- ✅ Radite kritične operacije (npr. kreiranje računa)
- ✅ Podaci moraju biti konzistentni

**Možete preskočiti transakcije za:**
- ❌ Jednostavnu SELECT operaciju
- ❌ Jednu INSERT operaciju koja ne zavisi od drugih
- ❌ Logovanje ili audit trail

**Važno:**
- Uvek koristi `try-catch` za upravljanje transakcijama
- U `catch` bloku pozovi `rollback()`
- Nakon uspešnih operacija pozovi `commit()`
- Zatvori sve resurse u `finally` bloku

---

## 3. Lambda izrazi i funkcionalno programiranje

### 3.1 Šta su Lambda izrazi?

**Lambda izraz** je anonimna funkcija - funkcija bez imena koja se može proslediti kao argument. Lambda izrazi su uvedeni u Java 8 i omogućavaju pisanje kraćeg, čitljivijeg koda.

**Zašto koristiti Lambda izraze?**
- 🎯 Kod je kraći i čitljiviji
- 🎯 Manje "boilerplate" koda
- 🎯 Funkcije se mogu proslediti kao argumenti
- 🎯 Omogućavaju funkcionalno programiranje u Java-i

**Osnovni format Lambda izraza:**

```java
// Format 1: Sa vitičastim zagradama i return statement-om
(parametri) -> { 
    // više linija koda
    return rezultat;
}

// Format 2: Jedna linija bez vitičastih zagrada
(parametri) -> izraz

// Format 3: Jedan parametar bez zagrada
parametar -> izraz

// Format 4: Bez parametara
() -> izraz
```

**Konkretni primeri:**

```java
// Bez parametara
() -> System.out.println("Hello")
() -> 42
() -> { return 3.14; }

// Jedan parametar
x -> x * x
(x) -> x * x
x -> { return x * x; }

// Više parametara
(x, y) -> x + y
(x, y) -> { 
    int sum = x + y;
    return sum;
}

// Sa tipovima parametara (opciono)
(int x, int y) -> x + y
(String s) -> s.length()
```

### 3.2 Funkcionalni interfejsi

**Funkcionalni interfejs** je interfejs sa **tačno jednom apstraktnom metodom** (SAM - Single Abstract Method).

**Zašto je ovo važno?**
Lambda izrazi mogu da zamene implementaciju samo funkcionalnih interfejsa. Kompajler zna da lambda mora da implementira tu jednu metodu.

```java
@FunctionalInterface  // Anotacija nije obavezna, ali je preporučena
interface Printer {
    void print(String message);  // Samo jedna apstraktna metoda!
    
    // Dozvoljeno: default metode (Java 8+)
    default void printTwice(String message) {
        print(message);
        print(message);
    }
    
    // Dozvoljeno: static metode
    static void info() {
        System.out.println("I'm a printer");
    }
}
```

**Primeri funkcionalnih interfejsa u Java-i:**
- `Runnable` - `void run()`
- `Comparator<T>` - `int compare(T o1, T o2)`
- `Callable<V>` - `V call()`
- `ActionListener` - `void actionPerformed(ActionEvent e)`

**❌ Ovo NIJE funkcionalni interfejs:**
```java
interface NotFunctional {
    void method1();
    void method2();  // Dve apstraktne metode - ne može lambda!
}
```

### 3.3 Primer: Od klasa do lambda izraza - Evolucija koda

Hajde da vidimo kako se kod razvija od tradicionalnog pristupa do lambda izraza.

**Problem:** Treba nam interfejs koji štampa poruke u različitim formatima.

#### Korak 1: Tradicionalni pristup - Implementacija kroz klasu

```java
interface Printer {
    void print(String message);
}

// Posebna klasa za svaki format
class XmlPrinter implements Printer {
    @Override
    public void print(String message) {
        System.out.println("<xml>" + message + "</xml>");
    }
}

class JsonPrinter implements Printer {
    @Override
    public void print(String message) {
        System.out.println("{\"msg\": \"" + message + "\"}");
    }
}

// Upotreba
public class Main {
    public static void main(String[] args) {
        Printer xmlPrinter = new XmlPrinter();
        xmlPrinter.print("Moja poruka");  // Output: <xml>Moja poruka</xml>
        
        Printer jsonPrinter = new JsonPrinter();
        jsonPrinter.print("Test");  // Output: {"msg": "Test"}
    }
}
```

**Problemi sa ovim pristupom:**
- ❌ Moramo kreirati novu klasu za svaki format
- ❌ Previše "boilerplate" koda
- ❌ Kod je verbose (opširan)

#### Korak 2: Anonimna klasa - Bolje, ali još uvek opširno

```java
public class Main {
    public static void main(String[] args) {
        // Ne moramo kreirati posebnu klasu
        Printer htmlPrinter = new Printer() {
            @Override
            public void print(String message) {
                System.out.println("<html>" + message + "</html>");
            }
        };
        htmlPrinter.print("Moja poruka");
        
        // Još jedan format
        Printer markdownPrinter = new Printer() {
            @Override
            public void print(String message) {
                System.out.println("**" + message + "**");
            }
        };
        markdownPrinter.print("Bold text");
    }
}
```

**Prednosti:**
- ✅ Ne moramo praviti novu klasu
- ✅ Kod je na jednom mestu

**Mane:**
- ❌ Još uvek dosta koda za jednostavnu operaciju
- ❌ Teško čitljivo kada ima više koda

#### Korak 3: Lambda izraz - Najelegantnije rešenje! 🎯

```java
public class Main {
    public static void main(String[] args) {
        // Lambda sa vitičastim zagradama i više linija
        Printer jsonPrinter = (message) -> {
            String json = "{\"message\": \"" + message + "\"}";
            System.out.println(json);
        };
        jsonPrinter.print("Test");
        
        // Lambda sa jednom linijom - bez vitičastih zagrada
        Printer xmlPrinter = (message) -> System.out.println("<xml>" + message + "</xml>");
        xmlPrinter.print("Hello");
        
        // Lambda bez zagrada oko parametra (samo jedan parametar)
        Printer plainPrinter = message -> System.out.println(message);
        plainPrinter.print("Simple message");
        
        // Još kraće - method reference
        Printer shortPrinter = System.out::println;
        shortPrinter.print("Very short!");
    }
}
```

**Prednosti Lambda izraza:**
- ✅ Kratak i čitljiv kod
- ✅ Fokus na "šta" umesto na "kako"
- ✅ Manje buke u kodu
- ✅ Lakše testiranje

**Pravila za pisanje Lambda izraza:**

1. **Zagrade oko parametara su opcione** kada imate **tačno jedan parametar**
   ```java
   x -> x * 2          // ✅ OK
   (x) -> x * 2        // ✅ Takođe OK
   (x, y) -> x + y     // ❌ Zagrade OBAVEZNE za više parametara
   () -> 42            // ❌ Zagrade OBAVEZNE kada nema parametara
   ```

2. **Vitičaste zagrade su opcione** kada imate **tačno jedan izraz**
   ```java
   x -> x * 2                    // ✅ OK - vraća rezultat automatski
   x -> { return x * 2; }        // ✅ OK - eksplicitan return
   x -> {                        // ✅ OBAVEZNE za više linija
       int result = x * 2;
       return result;
   }
   ```

3. **`return` statement je opcion** u lambda izrazu sa jednom linijom
   ```java
   x -> x * 2                    // ✅ Implicitni return
   x -> { return x * 2; }        // ✅ Eksplicitan return
   ```

4. **Tipovi parametara su opcioni** (tip inference)
   ```java
   (String s) -> s.length()      // ✅ Sa tipom
   s -> s.length()               // ✅ Bez tipa (kompajler zaključuje)
   ```

#### Uporedni prikaz sva tri pristupa:

```java
// TRADICIONALNA KLASA (10+ linija)
class XmlPrinter implements Printer {
    @Override
    public void print(String message) {
        System.out.println("<xml>" + message + "</xml>");
    }
}
Printer p1 = new XmlPrinter();

// ANONIMNA KLASA (5 linija)
Printer p2 = new Printer() {
    @Override
    public void print(String message) {
        System.out.println("<xml>" + message + "</xml>");
    }
};

// LAMBDA IZRAZ (1 linija!) 🎉
Printer p3 = message -> System.out.println("<xml>" + message + "</xml>");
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

### 3.5 Ugrađeni funkcionalni interfejsi - Java 8 java.util.function

Java 8 donosi mnogo ugrađenih funkcionalnih interfejsa u `java.util.function` paketu. Ne morate više pisati svoje interfejse - koristite gotove!

#### 1️⃣ Predicate<T> - Testira uslov (vraća boolean)

**Signatura:** `boolean test(T t)`

```java
import java.util.function.Predicate;

// Provera da li je broj paran
Predicate<Integer> isEven = num -> num % 2 == 0;
System.out.println(isEven.test(4));   // true
System.out.println(isEven.test(5));   // false

// Provera da li je string prazan
Predicate<String> isEmpty = s -> s.isEmpty();
System.out.println(isEmpty.test(""));      // true
System.out.println(isEmpty.test("test"));  // false

// Provera da li osoba ima više od 18 godina
Predicate<Person> isAdult = person -> person.getAge() >= 18;

// Kombinovanje predikata
Predicate<Integer> isPositive = num -> num > 0;
Predicate<Integer> isPositiveAndEven = isPositive.and(isEven);
System.out.println(isPositiveAndEven.test(4));   // true
System.out.println(isPositiveAndEven.test(-4));  // false
```

**Kada koristiti:** Za filtriranje, validaciju, provere uslova.

#### 2️⃣ Function<T, R> - Transformiše tip T u tip R

**Signatura:** `R apply(T t)`

```java
import java.util.function.Function;

// String -> Integer (dužina stringa)
Function<String, Integer> stringLength = s -> s.length();
System.out.println(stringLength.apply("Hello"));  // 5

// Integer -> String (konverzija)
Function<Integer, String> intToString = num -> "Number: " + num;
System.out.println(intToString.apply(42));  // "Number: 42"

// Person -> String (ime)
Function<Person, String> getFullName = person -> 
    person.getFirstname() + " " + person.getLastname();

// Kompozicija funkcija
Function<String, String> toUpper = s -> s.toUpperCase();
Function<String, String> addPrefix = s -> "Mr. " + s;
Function<String, String> combined = toUpper.andThen(addPrefix);
System.out.println(combined.apply("john"));  // "Mr. JOHN"
```

**Kada koristiti:** Za transformacije, mapiranja, konverzije.

#### 3️⃣ Consumer<T> - Prima argument, ne vraća ništa (void)

**Signatura:** `void accept(T t)`

```java
import java.util.function.Consumer;

// Štampanje
Consumer<String> printer = msg -> System.out.println(msg);
printer.accept("Hello World");

// Čuvanje u bazu
Consumer<Person> saveToDB = person -> {
    System.out.println("Saving: " + person.getName());
    // databaseBroker.save(person);
};

// Logovanje
Consumer<String> logger = message -> {
    String timestamp = LocalDateTime.now().toString();
    System.out.println("[" + timestamp + "] " + message);
};

// Kombinovanje consumer-a
Consumer<String> printAndLog = printer.andThen(logger);
printAndLog.accept("Important message");
```

**Kada koristiti:** Za akcije bez povratne vrednosti (štampanje, čuvanje, logovanje).

#### 4️⃣ Supplier<T> - Ne prima argumente, vraća vrednost

**Signatura:** `T get()`

```java
import java.util.function.Supplier;
import java.time.LocalDate;

// Generisanje random broja
Supplier<Double> randomNumber = () -> Math.random();
System.out.println(randomNumber.get());  // 0.123456...

// Trenutni datum
Supplier<LocalDate> currentDate = () -> LocalDate.now();
System.out.println(currentDate.get());  // 2026-01-18

// Lazy initialization (kreiranje objekta tek kada zatreba)
Supplier<List<String>> createList = () -> new ArrayList<>();
List<String> list = createList.get();  // Kreira se tek ovde!

// Default vrednosti
Supplier<String> defaultName = () -> "Anonymous";
String name = getName().orElseGet(defaultName);
```

**Kada koristiti:** Za generisanje vrednosti, lazy initialization, default vrednosti.

#### 5️⃣ BiFunction<T, U, R> - Prima dva argumenta, vraća rezultat

**Signatura:** `R apply(T t, U u)`

```java
import java.util.function.BiFunction;

// Sabiranje dva broja
BiFunction<Integer, Integer, Integer> add = (a, b) -> a + b;
System.out.println(add.apply(5, 3));  // 8

// Konkatenacija stringova
BiFunction<String, String, String> concat = (s1, s2) -> s1 + " " + s2;
System.out.println(concat.apply("Hello", "World"));  // "Hello World"

// Računanje popusta
BiFunction<Double, Double, Double> applyDiscount = 
    (price, discount) -> price * (1 - discount);
System.out.println(applyDiscount.apply(100.0, 0.2));  // 80.0
```

#### 6️⃣ BiConsumer<T, U> - Prima dva argumenta, ne vraća ništa

**Signatura:** `void accept(T t, U u)`

```java
import java.util.function.BiConsumer;

// Štampanje para
BiConsumer<String, Integer> printPair = (name, age) -> 
    System.out.println(name + " is " + age + " years old");
printPair.accept("John", 25);

// Čuvanje u mapu
Map<String, Integer> map = new HashMap<>();
BiConsumer<String, Integer> addToMap = (key, value) -> map.put(key, value);
addToMap.accept("one", 1);
```

#### 7️⃣ UnaryOperator<T> - Prima i vraća isti tip

**Signatura:** `T apply(T t)` (specijalizacija Function<T, T>)

```java
import java.util.function.UnaryOperator;

// Kvadriranje
UnaryOperator<Integer> square = x -> x * x;
System.out.println(square.apply(5));  // 25

// Uppercase
UnaryOperator<String> toUpper = s -> s.toUpperCase();
System.out.println(toUpper.apply("hello"));  // "HELLO"
```

#### 8️⃣ BinaryOperator<T> - Prima dva argumenta istog tipa, vraća isti tip

**Signatura:** `T apply(T t1, T t2)` (specijalizacija BiFunction<T, T, T>)

```java
import java.util.function.BinaryOperator;

// Maksimum
BinaryOperator<Integer> max = (a, b) -> a > b ? a : b;
System.out.println(max.apply(10, 20));  // 20

// String sa više karaktera
BinaryOperator<String> longer = (s1, s2) -> 
    s1.length() > s2.length() ? s1 : s2;
System.out.println(longer.apply("hi", "hello"));  // "hello"
```

### 📋 Brza referenca - Funkcionalni interfejsi

| Interfejs | Metoda | Parametri | Povratna vrednost | Primer |
|-----------|--------|-----------|-------------------|--------|
| `Predicate<T>` | `test()` | T | boolean | `x -> x > 0` |
| `Function<T,R>` | `apply()` | T | R | `s -> s.length()` |
| `Consumer<T>` | `accept()` | T | void | `x -> System.out.println(x)` |
| `Supplier<T>` | `get()` | - | T | `() -> new Date()` |
| `BiFunction<T,U,R>` | `apply()` | T, U | R | `(x,y) -> x+y` |
| `BiConsumer<T,U>` | `accept()` | T, U | void | `(k,v) -> map.put(k,v)` |
| `UnaryOperator<T>` | `apply()` | T | T | `x -> x*x` |
| `BinaryOperator<T>` | `apply()` | T, T | T | `(a,b) -> a+b` |

### 🎓 Praktičan primer - Kombinovanje lambda izraza

```java
import java.util.*;
import java.util.function.*;

public class LambdaExample {
    public static void main(String[] args) {
        List<Person> persons = Arrays.asList(
            new Person("Ana", "Anić", 25),
            new Person("Petar", "Perić", 17),
            new Person("Marko", "Marković", 30)
        );
        
        // Predicate za filtriranje
        Predicate<Person> isAdult = p -> p.getAge() >= 18;
        
        // Function za transformaciju
        Function<Person, String> getFullName = p -> 
            p.getFirstname() + " " + p.getLastname();
        
        // Consumer za akciju
        Consumer<String> printer = name -> 
            System.out.println("Adult: " + name);
        
        // Kombinujemo sve zajedno
        persons.stream()
               .filter(isAdult)           // Samo punoletni
               .map(getFullName)          // Izvuci puno ime
               .forEach(printer);         // Štampaj
        
        // Output:
        // Adult: Ana Anić
        // Adult: Marko Marković
    }
}
```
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
