# JAVA KLIJENT-SERVER ARHITEKTURA - DEO 2

## 6.5 Server -Socket Server i Controller (nastavak)

### Server.java - Nastavak

```java
package server;

import communication.*;
import domain.*;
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
            System.out.println("Connected!");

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

### Controller.java - Business Logic

```java
package logic;

import domain.City;
import domain.Person;
import domain.User;
import java.util.List;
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
            User dbUser = dbbr.getUser(user);
            dbbr.commit();
            return dbUser;
        } catch (Exception ex) {
            dbbr.rollback();
            throw new Exception("Neuspesno prijavljivanje na sistem!");
        } finally {
            dbbr.disconnect();
        }
    }
    
    public void createPerson(Person person) throws Exception {
        try {
            dbbr.connect();
        } catch (Exception ex) {
            throw new Exception("Neuspesno povezivanje sa bazom!");
        }
        try {
            dbbr.addPerson(person);
            dbbr.commit();
        } catch (Exception ex) {
            dbbr.rollback();
            throw new Exception("Neuspesno dodavanje osobe!");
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
            dbbr.commit();
            return cities;
        } catch (Exception ex) {
            dbbr.rollback();
            throw new Exception("Neuspesno ucitavanje gradova!");
        } finally {
            dbbr.disconnect();
        }
    }
}
```

### DatabaseBroker.java - Data Access Layer

```java
package repository.db;

import domain.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseBroker {
    private Connection connection;

    public void connect() throws SQLException {
        try {
            String url = "jdbc:mysql://localhost:3306/prosoft25";
            String user = "root";
            String password = "root";
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("Konekcija sa bazom podataka uspesno uspostavljena!");
            connection.setAutoCommit(false);
        } catch (SQLException ex) {
            System.out.println("Greska! Konekcija sa bazom nije uspesno uspostavljena!");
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
            System.out.println("Greska! Konekcija sa bazom nije uspesno raskinuta!");
            ex.printStackTrace();
            throw ex;
        }
    }

    public void commit() throws SQLException {
        try {
            connection.commit();
            System.out.println("Transakcija uspesno potvrdjena!");
        } catch (SQLException ex) {
            System.out.println("Transakcija nije potvrdjena!");
            ex.printStackTrace();
            throw ex;
        }
    }

    public void rollback() throws SQLException {
        try {
            connection.rollback();
            System.out.println("Transakcija uspesno ponistena!");
        } catch (SQLException ex) {
            System.out.println("Transakcija nije ponistena!");
            ex.printStackTrace();
            throw ex;
        }
    }

    public User getUser(User user) throws Exception {
        try {
            String query = "SELECT id, firstname, lastname, username, password " +
                          "FROM user WHERE username=? AND password=?";
            
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPassword());
            
            ResultSet rs = statement.executeQuery();

            if (rs.next()) {
                user.setId(rs.getLong("id"));
                user.setFirstname(rs.getString("firstname"));
                user.setLastname(rs.getString("lastname"));             
            } else {
                throw new Exception("Korisnik nije pronadjen!");
            }
                    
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
            String query = "INSERT INTO person (firstname, lastname, birthday, city_fk, gender, married) " +
                          "VALUES (?,?,?,?,?,?)";

            PreparedStatement statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            statement.setString(1, person.getFirstname());
            statement.setString(2, person.getLastname());
            statement.setDate(3, Date.valueOf(person.getBirthday()));
            statement.setLong(4, person.getCity().getZipcode());
            statement.setString(5, person.getGender().toString());
            statement.setBoolean(6, person.isMarried());
            
            statement.executeUpdate();
            System.out.println("Objekat Person uspesno dodat u bazu!");

            ResultSet rsID = statement.getGeneratedKeys();
            if (rsID.next()) {
                person.setId(rsID.getLong(1));
            }
            rsID.close();
            statement.close();

        } catch (SQLException ex) {
            System.out.println("Neuspesno dodavanje objekta Person u bazu!");
            ex.printStackTrace();
            throw ex;
        }
    }

    public List<City> getAllCity() throws SQLException {
        try {
            List<City> cities = new ArrayList<>();
            String query = "SELECT zipcode, name FROM city";

            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(query);

            while (rs.next()) {
                City city = new City();
                city.setZipcode(rs.getLong("zipcode"));
                city.setName(rs.getString("name"));
                cities.add(city);
            }
            
            rs.close();
            statement.close();
            System.out.println("Uspesno ucitavanje objekata City iz baze!");
            return cities;
        } catch (SQLException ex) {
            System.out.println("Objekti City nisu uspesno ucitani iz baze!");
            ex.printStackTrace();
            throw ex;
        }
    }
}
```

### Main.java - Pokretanje servera

```java
package main;

import server.Server;

public class Main {
    public static void main(String[] args) {
        Server server = new Server();
        server.startServer();
    }
}
```

---

## 6.6 Klijent - UI Controller

### Controller.java - Singleton za komunikaciju sa serverom

```java
package uicontroller;

import communication.*;
import domain.*;
import java.net.Socket;
import java.util.List;

public class Controller {
    private Socket socket;
    private Sender sender;
    private Receiver receiver;
    private static Controller instance;
    
    // Privatni konstruktor - Singleton pattern
    private Controller() throws Exception {
        socket = new Socket("127.0.0.1", 9000);
        sender = new Sender(socket);
        receiver = new Receiver(socket);
    }
    
    // Singleton instance
    public static Controller getInstance() throws Exception {
        if (instance == null) {
            instance = new Controller();
        }
        return instance;
    }
    
    public User login(User user) throws Exception {
        Request request = new Request(Operation.LOGIN, user);
        sender.send(request);
        
        Response response = (Response) receiver.receive();
        
        if (response.getException() == null) {
            return (User) response.getResult();
        } else {
            throw response.getException();
        }
    }

    public void createPerson(Person person) throws Exception {
        Request request = new Request(Operation.ADD_PERSON, person);
        sender.send(request);
        
        Response response = (Response) receiver.receive();
        
        if (response.getException() == null) {
            person.setId(((Person) response.getResult()).getId());
        } else {
            throw response.getException();
        }
    }

    public List<City> getAllCities() throws Exception {
        Request request = new Request(Operation.GET_ALL_CITIES, null);
        sender.send(request);
        
        Response response = (Response) receiver.receive();
        
        if (response.getException() == null) {
            return (List<City>) response.getResult();
        } else {
            throw response.getException();
        }
    }
}
```

### Primer korišćenja u UI formi

```java
package ui.form;

import domain.User;
import javax.swing.JOptionPane;
import uicontroller.Controller;

public class FrmLogin extends javax.swing.JFrame {
    
    public FrmLogin() {
        initComponents();
        setLocationRelativeTo(null);
    }
    
    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            String username = txtUsername.getText();
            String password = new String(txtPassword.getPassword());
            
            User user = new User();
            user.setUsername(username);
            user.setPassword(password);
            
            // Poziv servera preko kontrolera
            User loggedUser = Controller.getInstance().login(user);
            
            JOptionPane.showMessageDialog(this, "Dobrodosli, " + loggedUser.getFirstname());
            
            // Otvori glavnu formu
            FrmMain frmMain = new FrmMain();
            frmMain.setVisible(true);
            this.dispose();
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Greska: " + ex.getMessage(), 
                                         "Greska", JOptionPane.ERROR_MESSAGE);
        }
    }
}
```

---

## 7. Arhitekturni obrasci i najbolje prakse

### 7.1 Višeslojna arhitektura (Layered Architecture)

```
┌───────────────────────────────────────┐
│      PRESENTATION LAYER               │
│  (UI Forms, Controllers)              │
├───────────────────────────────────────┤
│      COMMUNICATION LAYER              │
│  (Request/Response, Sender/Receiver)  │
├───────────────────────────────────────┤
│      BUSINESS LOGIC LAYER             │
│  (Controller, Service classes)        │
├───────────────────────────────────────┤
│      DATA ACCESS LAYER                │
│  (DatabaseBroker, Repository)         │
├───────────────────────────────────────┤
│      DATABASE LAYER                   │
│  (MySQL, PostgreSQL)                  │
└───────────────────────────────────────┘
```

**Prednosti:**
- ✅ Separacija odgovornosti (Separation of Concerns)
- ✅ Lakše održavanje
- ✅ Mogućnost testiranja slojeva nezavisno
- ✅ Fleksibilnost - zamena jednog sloja ne utiče na ostale

### 7.2 Design Patterns korišćeni u projektu

#### 1. **Singleton Pattern** - Jedan objekat u celoj aplikaciji

```java
public class Controller {
    private static Controller instance;
    
    private Controller() {
        // Privatni konstruktor
    }
    
    public static Controller getInstance() {
        if (instance == null) {
            instance = new Controller();
        }
        return instance;
    }
}
```

**Kada koristiti:** Kada želimo samo jednu instancu klase (npr. konekcija ka serveru).

#### 2. **Data Transfer Object (DTO)** - Prenos podataka

```java
public class Request implements Serializable {
    private Operation operation;
    private Object argument;
    // getteri i setteri
}
```

**Kada koristiti:** Za prenos podataka između slojeva ili preko mreže.

#### 3. **Repository Pattern** - Apstrakcija pristupa podacima

```java
public class DatabaseBroker {
    public List<City> getAllCity() { ... }
    public void addPerson(Person person) { ... }
    public User getUser(User user) { ... }
}
```

**Kada koristiti:** Za sakrivanje detalja pristupa bazi podataka.

#### 4. **MVC Pattern** - Model-View-Controller

```
┌─────────┐      ┌────────────┐      ┌───────┐
│  View   │─────►│ Controller │─────►│ Model │
│ (Form)  │◄─────│            │◄─────│ (DB)  │
└─────────┘      └────────────┘      └───────┘
```

### 7.3 Najbolje prakse

#### ✅ Uvek zatvori resurse

```java
try {
    Connection conn = getConnection();
    Statement stmt = conn.createStatement();
    // ... rad sa bazom
} finally {
    if (stmt != null) stmt.close();
    if (conn != null) conn.close();
}
```

Ili koristi **try-with-resources** (Java 7+):

```java
try (Connection conn = getConnection();
     Statement stmt = conn.createStatement()) {
    // ... rad sa bazom
} // Automatski zatvara resurse
```

#### ✅ Koristi PreparedStatement

```java
// ❌ LOŠE - SQL Injection
String query = "SELECT * FROM user WHERE username='" + username + "'";

// ✅ DOBRO
String query = "SELECT * FROM user WHERE username=?";
PreparedStatement stmt = conn.prepareStatement(query);
stmt.setString(1, username);
```

#### ✅ Upravljanje transakcijama

```java
connection.setAutoCommit(false);
try {
    // Više operacija
    operation1();
    operation2();
    operation3();
    
    connection.commit();
} catch (Exception ex) {
    connection.rollback();
    throw ex;
}
```

#### ✅ Logovanje umesto printStackTrace

```java
// ❌ LOŠE
catch (Exception ex) {
    ex.printStackTrace();
}

// ✅ DOBRO
catch (Exception ex) {
    Logger.getLogger(ClassName.class.getName()).log(Level.SEVERE, null, ex);
}
```

#### ✅ Validacija na klijentu I serveru

```java
// Klijent strana
if (username.isEmpty()) {
    JOptionPane.showMessageDialog(this, "Username je obavezan!");
    return;
}

// Server strana - OBAVEZNO!
if (user.getUsername() == null || user.getUsername().isEmpty()) {
    throw new Exception("Username je obavezan!");
}
```

### 7.4 Rukovanje greškama

```
┌──────────┐                    ┌──────────┐
│ KLIJENT  │                    │  SERVER  │
└────┬─────┘                    └────┬─────┘
     │                               │
     │  Request(LOGIN, user)         │
     │──────────────────────────────►│
     │                               │
     │                        [Greška u bazi]
     │                               │
     │  Response(exception=...)      │
     │◄──────────────────────────────│
     │                               │
[Prikaži grešku korisniku]          │
```

**Server vraća grešku:**
```java
try {
    User user = controller.login(userParam);
    response.setResult(user);
} catch (Exception e) {
    response.setException(e);
}
sender.send(response);
```

**Klijent obrađuje grešku:**
```java
Response response = (Response) receiver.receive();
if (response.getException() != null) {
    throw response.getException();
}
return (User) response.getResult();
```

---

## 8. Dijagrami i vizualizacije

### 8.1 Sekvencni dijagram - Login proces

```
Klijent          Controller       Sender      Network      Receiver      Server       Logic        Database
  │                  │               │            │            │            │            │             │
  │ login(user)      │               │            │            │            │            │             │
  │─────────────────►│               │            │            │            │            │             │
  │                  │ send(Request) │            │            │            │            │             │
  │                  │──────────────►│ serialize  │            │            │            │             │
  │                  │               │───────────►│            │            │            │             │
  │                  │               │            │ receive()  │            │            │             │
  │                  │               │            │───────────►│            │            │             │
  │                  │               │            │            │ getRequest │            │             │
  │                  │               │            │            │───────────►│            │             │
  │                  │               │            │            │            │ login(user)│             │
  │                  │               │            │            │            │───────────►│             │
  │                  │               │            │            │            │            │ getUser()   │
  │                  │               │            │            │            │            │────────────►│
  │                  │               │            │            │            │            │◄────────────│
  │                  │               │            │            │            │◄───────────│             │
  │                  │               │            │            │◄───────────│            │             │
  │                  │               │ deserialize│◄───────────│            │            │             │
  │                  │◄──────────────│◄───────────│            │            │            │             │
  │◄─────────────────│               │            │            │            │            │             │
  │                  │               │            │            │            │            │             │
```

### 8.2 Class Diagram - Domain Layer

```
┌──────────────────┐
│      City        │
├──────────────────┤
│ - zipcode: Long  │
│ - name: String   │
├──────────────────┤
│ + getters/setters│
└────────▲─────────┘
         │
         │ 1
         │
         │
    ┌────┴──────────────┐
    │     Person        │
    ├───────────────────┤
    │ - id: Long        │
    │ - firstname: Str  │
    │ - lastname: Str   │
    │ - birthday: Date  │
    │ - city: City      │◄───┐
    │ - gender: Gender  │    │
    │ - married: Boolean│    │
    ├───────────────────┤    │
    │ + getters/setters │    │
    └───────────────────┘    │
                             │
        ┌────────────────────┘
        │
┌───────┴────────┐
│    Gender      │
├────────────────┤
│    «enum»      │
├────────────────┤
│ + MALE         │
│ + FEMALE       │
└────────────────┘
```

### 8.3 Component Diagram - Celokupna arhitektura

```
┌─────────────────────────────────────────────────────────────┐
│                      CLIENT APPLICATION                     │
│  ┌────────────────┐         ┌──────────────────────┐       │
│  │  UI Package    │         │  UIController Pkg    │       │
│  │  ┌──────────┐  │         │  ┌────────────────┐  │       │
│  │  │FrmLogin  │  │────────►│  │  Controller    │  │       │
│  │  ├──────────┤  │         │  │  (Singleton)   │  │       │
│  │  │FrmMain   │  │         │  └────────┬───────┘  │       │
│  │  ├──────────┤  │         │           │          │       │
│  │  │FrmPerson │  │         └───────────┼──────────┘       │
│  │  └──────────┘  │                     │                  │
│  └────────────────┘                     │                  │
└─────────────────────────────────────────┼──────────────────┘
                                          │
                    ┌─────────────────────┼─────────────────────┐
                    │                     ▼                     │
                    │         ┌────────────────────┐            │
                    │         │  Sender/Receiver   │            │
                    │         └─────────┬──────────┘            │
                    │                   │                       │
                    │         ┌─────────▼──────────┐            │
                    │         │  Request/Response  │            │
                    │         │     Operation      │            │
                    │         └────────────────────┘            │
                    │      COMMON LIBRARY (JAR)                 │
                    │         ┌────────────────────┐            │
                    │         │  Domain Objects    │            │
                    │         │  City, Person,     │            │
                    │         │  User, Gender      │            │
                    │         └────────────────────┘            │
                    └───────────────────┬───────────────────────┘
                                        │
┌───────────────────────────────────────┼──────────────────────┐
│                                       ▼                      │
│                          ┌────────────────────┐              │
│                          │  Sender/Receiver   │              │
│                          └─────────┬──────────┘              │
│  ┌──────────────┐       ┌─────────▼──────────┐              │
│  │    Main      │──────►│      Server        │              │
│  └──────────────┘       └─────────┬──────────┘              │
│                                    │                         │
│                         ┌──────────▼──────────┐              │
│                         │     Controller      │              │
│                         │  (Business Logic)   │              │
│                         └──────────┬──────────┘              │
│                                    │                         │
│                         ┌──────────▼──────────┐              │
│                         │   DatabaseBroker    │              │
│                         │   (Data Access)     │              │
│                         └──────────┬──────────┘              │
│                    SERVER APPLICATION                        │
└───────────────────────────────────┬──────────────────────────┘
                                    │
                                    │ JDBC
                                    ▼
                         ┌──────────────────────┐
                         │   MySQL Database     │
                         │  ┌────────────────┐  │
                         │  │ user           │  │
                         │  ├────────────────┤  │
                         │  │ city           │  │
                         │  ├────────────────┤  │
                         │  │ person         │  │
                         │  └────────────────┘  │
                         └──────────────────────┘
```

### 8.4 Deployment Diagram

```
┌──────────────────────────┐            ┌──────────────────────────┐
│  Client Machine          │            │  Server Machine          │
│  ┌────────────────────┐  │            │  ┌────────────────────┐  │
│  │  JavaPSClientApp   │  │            │  │  JavaPSServerApp   │  │
│  │     (JAR)          │  │            │  │     (JAR)          │  │
│  └─────────┬──────────┘  │            │  └─────────┬──────────┘  │
│            │              │            │            │              │
│  ┌─────────▼──────────┐  │   Socket   │  ┌─────────▼──────────┐  │
│  │ JavaPSCommonApp    │  │◄───────────┼─►│ JavaPSCommonApp    │  │
│  │     (JAR)          │  │  TCP/IP    │  │     (JAR)          │  │
│  └────────────────────┘  │  Port 9000 │  └────────────────────┘  │
│                          │            │            │              │
│  [Windows/Linux/Mac]     │            │            │ JDBC         │
└──────────────────────────┘            │  ┌─────────▼──────────┐  │
                                        │  │   MySQL Database   │  │
                                        │  │   Port 3306        │  │
                                        │  └────────────────────┘  │
                                        │                          │
                                        │  [Linux Server]          │
                                        └──────────────────────────┘
```

### 8.5 Activity Diagram - Add Person Flow

```
        START
          │
          ▼
   ┌──────────────┐
   │ Otvori formu │
   └──────┬───────┘
          │
          ▼
   ┌──────────────┐
   │ Popuni polja │
   └──────┬───────┘
          │
          ▼
   ┌──────────────┐
   │ Klikni Save  │
   └──────┬───────┘
          │
          ▼
   ┌──────────────┐      NE   ┌────────────────┐
   │  Validacija  │───────────►│ Prikaži grešku │
   └──────┬───────┘            └────────┬───────┘
          │ DA                          │
          ▼                             │
   ┌──────────────┐                     │
   │ Kreiraj      │                     │
   │ Request      │                     │
   └──────┬───────┘                     │
          │                             │
          ▼                             │
   ┌──────────────┐                     │
   │ Pošalji      │                     │
   │ serveru      │                     │
   └──────┬───────┘                     │
          │                             │
          ▼                             │
   ┌──────────────┐                     │
   │ Server       │                     │
   │ obrađuje     │                     │
   └──────┬───────┘                     │
          │                             │
          ▼                             │
   ┌──────────────┐                     │
   │ Snimi u bazu │                     │
   └──────┬───────┘                     │
          │                             │
          ▼                             │
   ┌──────────────┐                     │
   │ Vrati        │                     │
   │ Response     │                     │
   └──────┬───────┘                     │
          │                             │
          ▼                             │
   ┌──────────────┐      GREŠKA        │
   │ Proveri      │───────────►────────┘
   │ Exception    │
   └──────┬───────┘
          │ OK
          ▼
   ┌──────────────┐
   │ Prikaži      │
   │ Success      │
   └──────┬───────┘
          │
          ▼
   ┌──────────────┐
   │ Zatvori formu│
   └──────┬───────┘
          │
          ▼
         END
```

---

## 9. Testiranje i Debugging

### 9.1 Testiranje konekcije

```java
// Test konekcije sa bazom
public static void testConnection() {
    try {
        Connection conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/prosoft25", "root", "root"
        );
        System.out.println("✓ Konekcija uspešna!");
        conn.close();
    } catch (SQLException ex) {
        System.out.println("✗ Greška: " + ex.getMessage());
    }
}
```

### 9.2 Testiranje Socket komunikacije

```java
// Test socket komunikacije
public static void testSocket() {
    try {
        Socket socket = new Socket("localhost", 9000);
        System.out.println("✓ Socket konekcija uspešna!");
        socket.close();
    } catch (IOException ex) {
        System.out.println("✗ Server nije pokrenut ili port je zauzet!");
    }
}
```

### 9.3 Česte greške i rešenja

#### Greška: "Connection refused"
**Uzrok:** Server nije pokrenut  
**Rešenje:** Prvo pokreni server, pa onda klijenta

#### Greška: "Address already in use"
**Uzrok:** Port je već zauzet  
**Rešenje:** 
```bash
# Linux/Mac
lsof -i :9000
kill -9 <PID>

# Windows
netstat -ano | findstr :9000
taskkill /PID <PID> /F
```

#### Greška: "ClassNotFoundException: com.mysql.cj.jdbc.Driver"
**Uzrok:** MySQL drajver nije u classpath  
**Rešenje:** Dodaj mysql-connector-java.jar u Libraries

#### Greška: "StreamCorruptedException"
**Uzrok:** Desinhronizacija Object Stream-ova  
**Rešenje:** Restartuj i klijenta i servera

---

## 10. Deployment i distribucija

### 10.1 Kreiranje JAR fajlova u NetBeans

**Za CommonApp:**
1. Right-click na projekat → Properties
2. Build → Packaging
3. Označi "Build JAR After Compiling"
4. Clean and Build

**Za ServerApp:**
1. Right-click → Properties → Run
2. Main Class: `main.Main`
3. Required Projects: Dodaj CommonApp
4. Clean and Build

**Za ClientApp:**
1. Right-click → Properties → Run
2. Main Class: `main.Main`
3. Required Projects: Dodaj CommonApp
4. Clean and Build

### 10.2 Pokretanje iz komandne linije

```bash
# Server
java -jar JavaPSServerApp.jar

# Klijent
java -jar JavaPSClientApp.jar
```

### 10.3 Kreiranje executable JAR-a sa svim zavisnostima

```bash
# Maven način
mvn clean package assembly:single

# Rezultat: projekt-jar-with-dependencies.jar
```

---

## 11. Proširenja i napredne teme

### 11.1 Višenitni server

```java
public class ThreadedServer {
    public void startServer() {
        try {
            ServerSocket serverSocket = new ServerSocket(9000);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientThread thread = new ClientThread(clientSocket);
                thread.start();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}

class ClientThread extends Thread {
    private Socket socket;
    
    public ClientThread(Socket socket) {
        this.socket = socket;
    }
    
    @Override
    public void run() {
        // Obrada klijenta
    }
}
```

### 11.2 Connection Pooling

```java
// HikariCP primer
HikariConfig config = new HikariConfig();
config.setJdbcUrl("jdbc:mysql://localhost:3306/prosoft25");
config.setUsername("root");
config.setPassword("root");
config.setMaximumPoolSize(10);

HikariDataSource ds = new HikariDataSource(config);
Connection conn = ds.getConnection();
```

### 11.3 Logovanje sa Log4j

```java
import org.apache.log4j.Logger;

public class Server {
    private static final Logger logger = Logger.getLogger(Server.class);
    
    public void processRequest(Request request) {
        logger.info("Processing request: " + request.getOperation());
        try {
            // ...
        } catch (Exception ex) {
            logger.error("Error processing request", ex);
        }
    }
}
```

---

## 12. Zaključak i checklist

### ✅ Finalna checklist za projekat

**Database Layer:**
- [ ] Baza kreirana i popunjena testnim podacima
- [ ] PreparedStatement korišćen umesto Statement
- [ ] Transakcije implementirane (commit/rollback)
- [ ] Konekcije se pravilno zatvaraju

**Common Library:**
- [ ] Sve domain klase su Serializable
- [ ] Request/Response klase kreirane
- [ ] Operation enum definisan
- [ ] Sender/Receiver klase implementirane

**Server:**
- [ ] ServerSocket pokreće se na portu 9000
- [ ] Operacije obrađene u switch statement-u
- [ ] Greške se vraćaju u Response objektu
- [ ] Controller delegira poslove DatabaseBroker-u

**Client:**
- [ ] Singleton Controller za komunikaciju
- [ ] UI forme povezane sa kontrolerom
- [ ] Greške se prikazuju korisniku
- [ ] Socket se zatvara na kraju

**Testing:**
- [ ] Sve CRUD operacije testirane
- [ ] Login funkcionalni test prošao
- [ ] Error handling testiran
- [ ] Višeklijentski scenario testiran

---

## 📚 Dodatna literatura

1. **Java Socket Programming** - Oracle Documentation
2. **JDBC Tutorial** - Oracle Documentation
3. **Design Patterns** - Gang of Four
4. **Clean Code** - Robert C. Martin
5. **Effective Java** - Joshua Bloch

---

## 🎯 Vežbe za samostalan rad

1. Dodaj UPDATE i DELETE operacije za Person entitet
2. Implementiraj pretragu osoba po imenu
3. Dodaj validaciju na server strani
4. Implementiraj višenitni server
5. Dodaj logovanje sa Log4j
6. Kreiraj tabelu za log aktivnosti korisnika
7. Implementiraj hash-ovanje lozinki (BCrypt)
8. Dodaj export u Excel funkcionalnost

---

**Kraj skripte** 🎓
