# 📖 DODATNA OBJAŠNJENJA - Java Klijent-Server Arhitektura

## 🔍 Detaljno objašnjenje Stream API-ja

### Šta je Stream?

**Stream** nije kolekcija! Stream je **pipeline za obradu podataka**.

**Analogija:** Zamislite fabriku:
- **Izvor** (Source) - Sirovina koja ulazi (lista brojeva)
- **Operacije** (Operations) - Mašine koje obrađuju (filteri, transformacije)
- **Rezultat** (Terminal) - Finalni proizvod (lista, broj, itd.)

```
Lista → Stream → filter() → map() → collect() → Nova lista
```

### Kako Stream radi korak po korak

```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6);

List<Integer> result = numbers.stream()        // 1. Kreiraj stream iz liste
    .filter(n -> n % 2 == 0)                   // 2. Filtriraj - samo parni
    .map(n -> n * n)                           // 3. Transformiši - kvadriraj
    .collect(Collectors.toList());             // 4. Sakupi u novu listu

System.out.println(result);  // [4, 16, 36]
```

**Šta se desilo?**

**Korak po korak izvršavanje:**

```
Brojevi:    1    2    3    4    5    6
            ↓    ↓    ↓    ↓    ↓    ↓
filter:     ✗    ✓    ✗    ✓    ✗    ✓    (samo parni)
            
Ostali:          2         4         6
            ↓    ↓    ↓    ↓    ↓    ↓
map:             4        16        36    (kvadrat)

Rezultat:  [4, 16, 36]
```

### 🎯 Intermedijarne vs Terminalne operacije

**Intermedijarne** (vraćaju novi Stream - mogu se nadovezivati):
```java
.filter()    // Filtrira elemente
.map()       // Transformiše elemente
.sorted()    // Sortira
.distinct()  // Uklanja duplikate
.limit(n)    // Uzima prvih n
.skip(n)     // Preskače prvih n
.peek()      // Debug - gleda šta prolazi kroz stream
```

**Terminalne** (završavaju stream - vraćaju rezultat):
```java
.collect()     // Prikuplja u kolekciju
.forEach()     // Iterira i izvršava akciju
.count()       // Broji elemente
.findFirst()   // Nalazi prvi element
.anyMatch()    // Proverava da li bar jedan odgovara uslovu
.allMatch()    // Proverava da li svi odgovaraju uslovu
.reduce()      // Redukuje sve u jedan rezultat
.min()         // Nalazi minimum
.max()         // Nalazi maksimum
```

### 💡 Praktični primeri sa objašnjenjima

#### Primer 1: Filtriranje i brojanje

```java
List<Person> persons = getPersons();

// Tradicionalni pristup
int count = 0;
for (Person p : persons) {
    if (p.getAge() >= 18) {
        count++;
    }
}

// Stream pristup
long count = persons.stream()
    .filter(p -> p.getAge() >= 18)   // Ostavi samo punoletne
    .count();                         // Prebroj ih
```

**Kako Stream radi:**
```
Person("Ana", 25)  →  filter(age >= 18)  →  ✓ prošla
Person("Marko", 17) →  filter(age >= 18)  →  ✗ odbačen
Person("Jovana", 30) → filter(age >= 18)  →  ✓ prošla
                                            
count() = 2
```

#### Primer 2: Transformacija

```java
List<Person> persons = getPersons();

// Tradicionalni pristup
List<String> names = new ArrayList<>();
for (Person p : persons) {
    names.add(p.getName().toUpperCase());
}

// Stream pristup
List<String> names = persons.stream()
    .map(p -> p.getName())           // Izvuci samo ime
    .map(name -> name.toUpperCase()) // Pretvori u VELIKA SLOVA
    .collect(Collectors.toList());   // Sakupi u listu
```

**Kako Stream radi:**
```
Person("Ana", 25)    →  map(getName)     →  "Ana"   →  map(toUpper)  →  "ANA"
Person("Marko", 17)  →  map(getName)     →  "Marko" →  map(toUpper)  →  "MARKO"
Person("Jovana", 30) →  map(getName)     →  "Jovana"→  map(toUpper)  →  "JOVANA"

collect() = ["ANA", "MARKO", "JOVANA"]
```

#### Primer 3: Sortiranje

```java
List<Person> persons = getPersons();

// Sortiraj po starosti, uzmi prvih 3
List<Person> top3Oldest = persons.stream()
    .sorted((p1, p2) -> p2.getAge() - p1.getAge())  // Opadajuće po godinama
    .limit(3)                                        // Uzmi prvih 3
    .collect(Collectors.toList());
```

#### Primer 4: Grupisanje (naprednije)

```java
List<Person> persons = getPersons();

// Grupiši osobe po gradu
Map<String, List<Person>> byCity = persons.stream()
    .collect(Collectors.groupingBy(p -> p.getCity().getName()));

// Rezultat:
// {
//   "Beograd": [Person("Ana"), Person("Marko")],
//   "Novi Sad": [Person("Jovana")]
// }
```

#### Primer 5: Provera uslova

```java
List<Person> persons = getPersons();

// Da li su svi punoletni?
boolean allAdults = persons.stream()
    .allMatch(p -> p.getAge() >= 18);

// Da li bar jedna osoba iz Beograda?
boolean hasFromBelgrade = persons.stream()
    .anyMatch(p -> p.getCity().getName().equals("Beograd"));

// Da li niko nije ispod 16 godina?
boolean noneUnder16 = persons.stream()
    .noneMatch(p -> p.getAge() < 16);
```

#### Primer 6: Kombinovanje operacija

```java
List<Person> persons = getPersons();

// Nađi prosečnu starost punoletin osoba iz Beograda
double avgAge = persons.stream()
    .filter(p -> p.getAge() >= 18)                    // Samo punoletni
    .filter(p -> p.getCity().equals("Beograd"))       // Samo iz Beograda
    .mapToInt(Person::getAge)                         // Izvuci godine kao int
    .average()                                        // Izračunaj prosek
    .orElse(0.0);                                     // Ako nema nikoga, vrati 0
```

**Kako Stream radi:**
```
Person("Ana", 25, "Beograd")   →  age >= 18 ✓  →  city="Beograd" ✓  →  25
Person("Marko", 17, "Beograd") →  age >= 18 ✗  →  (odbačen)
Person("Petar", 30, "Novi Sad")→  age >= 18 ✓  →  city="Beograd" ✗  →  (odbačen)
Person("Jovana", 22, "Beograd")→  age >= 18 ✓  →  city="Beograd" ✓  →  22

average(25, 22) = 23.5
```

### ⚡ Performanse - Lazy evaluation

Stream **ne radi ništa** dok ne pozoveš terminalnu operaciju!

```java
Stream<Integer> stream = numbers.stream()
    .filter(n -> {
        System.out.println("Filtering: " + n);
        return n % 2 == 0;
    })
    .map(n -> {
        System.out.println("Mapping: " + n);
        return n * 2;
    });

// Do ovog momenta NIŠTA se nije izvršilo!
System.out.println("Stream kreiran");

// Tek ovde se izvršava SVE
List<Integer> result = stream.collect(Collectors.toList());
```

**Output:**
```
Stream kreiran
Filtering: 1
Filtering: 2
Mapping: 2
Filtering: 3
Filtering: 4
Mapping: 4
...
```

---

## 🌐 Detaljno objašnjenje Socket programiranja

### Šta je Socket?

**Socket** je kao **telefonski poziv** između dva programa.

**Analogija:**
- **ServerSocket** = Telefonska centrala (čeka pozive)
- **Socket** = Telefon (prima/šalje poruke)
- **InputStream** = Slušalica (primaš)
- **OutputStream** = Mikrofon (šalješ)

### Kako Socket funkcioniše - Korak po korak

```
SERVER                                      KLIJENT
  │                                           │
  │ 1. ServerSocket ss = new               │
  │    ServerSocket(9000);                 │
  │    [Čekam na portu 9000...]            │
  │                                           │ 2. Socket s = new Socket(
  │                                           │    "localhost", 9000);
  │                                           │    [Povezujem se...]
  │ 3. Socket client =                      │
  │    ss.accept();                         │
  │    [Prihvaćen!] ◄──────────────────────┤
  │                                           │
  │ 4. Razmena podataka                     │
  │ ◄─────────────────────────────────────► │
  │                                           │
  │ 5. close()                              │ 5. close()
  │                                           │
```

### 📡 Kako podaci putuju kroz Socket

**Scenario:** Klijent šalje "Hello", server odgovara "Hi"

```java
// KLIJENT
Socket socket = new Socket("localhost", 9000);

// Slanje
PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
out.println("Hello");

// Primanje
BufferedReader in = new BufferedReader(
    new InputStreamReader(socket.getInputStream())
);
String response = in.readLine();  // Čita "Hi"
```

**Što se dešava "ispod haube":**

```
KLIJENT                              SERVER
  │                                    │
  │  out.println("Hello")              │
  │  ──────────────────────────────►   │
  │        TCP paketi preko mreže      │
  │                                    │ in.readLine()
  │                                    │ Prima "Hello"
  │                                    │
  │                                    │ out.println("Hi")
  │  ◄──────────────────────────────   │
  │  in.readLine()                     │
  │  Prima "Hi"                        │
```

### 🔄 Blokiranje vs Ne-blokiranje

**Važno razumevanje:**

```java
// SERVER
Socket client = serverSocket.accept();  // ⏸️ BLOKIRA dok se klijent ne poveže!

// KLIJENT/SERVER
String line = reader.readLine();        // ⏸️ BLOKIRA dok ne stigne linija!
```

**Problem:** Server može da opslužuje samo JEDNOG klijenta!

**Rešenje:** Threading (svaki klijent dobija svoj thread)

```java
// Višenitni server
while (true) {
    Socket client = serverSocket.accept();  // Čeka novog klijenta
    
    // Kreiraj novi thread za klijenta
    new Thread(() -> {
        handleClient(client);  // Ovaj klijent u svom thread-u
    }).start();
    
    // Server odmah nastavlja da čeka sledećeg klijenta
}
```

### 📦 ObjectInputStream/ObjectOutputStream - Kako radi serijalizacija

**Kada koristimo objekte umesto teksta:**

```java
// Šaljemo ceo objekat
Person person = new Person("Ana", 25);

ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
out.writeObject(person);  // Ceo objekat se šalje!

// Primamo ceo objekat
ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
Person received = (Person) in.readObject();  // Ceo objekat se prima!
```

**Šta se dešava:**

```
KLIJENT                                    MREŽA                                SERVER
Person objekat      →  Serijalizacija  →  Bajtovi  →  Deserijalizacija  →  Person objekat
(u memoriji)           (Java → bajtovi)   (TCP)       (bajtovi → Java)     (u memoriji)

firstname="Ana"    →   01101000...    →  Mreža   →   01101000...     →   firstname="Ana"
age=25                 10101111...                    10101111...         age=25
```

**Klasa MORA biti Serializable:**

```java
public class Person implements Serializable {
    private static final long serialVersionUID = 1L;  // Verzija klase
    
    private String name;
    private int age;
    
    // ...
}
```

**Zašto serialVersionUID?**
- Ako promeniš klasu (dodaš polje), serialVersionUID se menja
- Server i klijent moraju imati **istu** verziju klase
- Ako verzije ne odgovaraju → Exception!

### 🎭 Request/Response pattern - Zašto je pametan

**Problem sa običnim socket-om:**

```java
// Što ako želimo različite operacije?
out.println("LOGIN");
out.println("admin");
out.println("password");

// Ili
out.println("ADD_PERSON");
out.println("Ana");
out.println("25");

// Server ne zna šta prima! 😕
```

**Rešenje: Request/Response objekti**

```java
// Klijent šalje Request
Request req = new Request(Operation.LOGIN, user);
sender.send(req);

// Server zna šta da radi
switch (req.getOperation()) {
    case LOGIN:
        User u = (User) req.getArgument();
        // Logika za login
        break;
    case ADD_PERSON:
        Person p = (Person) req.getArgument();
        // Logika za dodavanje osobe
        break;
}

// Server šalje Response
Response res = new Response(result, null);
sender.send(res);
```

**Prednosti:**
- ✅ Struktuirano - znamo šta šaljemo/primamo
- ✅ Lakše dodavanje novih operacija
- ✅ Type-safe - kompajler proverava tipove
- ✅ Jednaka struktura za sve operacije

### 🚨 Česte greške i kako ih izbeći

#### Greška 1: Zaboravljanje flush()

```java
// ❌ LOŠE - Podaci mogu ostati u baferu
ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
out.writeObject(obj);
// Može da ne stigne odmah na drugu stranu!

// ✅ DOBRO
ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
out.writeObject(obj);
out.flush();  // Forsira slanje
```

#### Greška 2: Kreiranje ObjectOutputStream pre ObjectInputStream

```java
// Na obe strane istovremeno:

// ❌ Deadlock!
ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
// Blokira dok druga strana ne kreira ObjectInputStream
ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
// Ali druga strana čeka da ova strana kreira ObjectInputStream!

// ✅ Rešenje: Server prvo kreira streams
// SERVER
ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
out.flush();
ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

// KLIJENT (obrnuto!)
ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
out.flush();
```

#### Greška 3: Zaboravljanje zatvaranja resursa

```java
// ❌ Resource leak
Socket socket = new Socket("localhost", 9000);
// Koristimo socket...
// Zaboravili smo close()!

// ✅ Try-with-resources
try (Socket socket = new Socket("localhost", 9000);
     ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream())) {
    // Koristi socket...
} // Automatski se zatvara
```

---

## 🎓 Šabloni za brzu referencu

### Šablon 1: Osnovni JDBC SELECT

```java
public List<Person> getAllPersons() throws SQLException {
    Connection conn = null;
    PreparedStatement stmt = null;
    ResultSet rs = null;
    List<Person> persons = new ArrayList<>();
    
    try {
        conn = getConnection();
        stmt = conn.prepareStatement("SELECT * FROM person");
        rs = stmt.executeQuery();
        
        while (rs.next()) {
            Person p = new Person();
            p.setId(rs.getLong("id"));
            p.setName(rs.getString("name"));
            persons.add(p);
        }
        return persons;
    } finally {
        if (rs != null) rs.close();
        if (stmt != null) stmt.close();
        if (conn != null) conn.close();
    }
}
```

### Šablon 2: JDBC INSERT sa transakcijom

```java
public void addPerson(Person person) throws SQLException {
    Connection conn = null;
    PreparedStatement stmt = null;
    
    try {
        conn = getConnection();
        conn.setAutoCommit(false);
        
        stmt = conn.prepareStatement(
            "INSERT INTO person (name, age) VALUES (?, ?)",
            Statement.RETURN_GENERATED_KEYS
        );
        stmt.setString(1, person.getName());
        stmt.setInt(2, person.getAge());
        stmt.executeUpdate();
        
        ResultSet keys = stmt.getGeneratedKeys();
        if (keys.next()) {
            person.setId(keys.getLong(1));
        }
        
        conn.commit();
    } catch (SQLException ex) {
        if (conn != null) conn.rollback();
        throw ex;
    } finally {
        if (stmt != null) stmt.close();
        if (conn != null) conn.close();
    }
}
```

### Šablon 3: Lambda filtriranje

```java
List<Person> adults = persons.stream()
    .filter(p -> p.getAge() >= 18)
    .collect(Collectors.toList());
```

### Šablon 4: Socket server

```java
public class SimpleServer {
    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(9000);
        System.out.println("Server started on port 9000");
        
        while (true) {
            Socket client = serverSocket.accept();
            new Thread(() -> handleClient(client)).start();
        }
    }
    
    private static void handleClient(Socket client) {
        try {
            ObjectInputStream in = new ObjectInputStream(client.getInputStream());
            ObjectOutputStream out = new ObjectOutputStream(client.getOutputStream());
            
            // Handle communication...
            
        } catch (IOException ex) {
            ex.printStackTrace();
        } finally {
            try { client.close(); } catch (IOException ex) {}
        }
    }
}
```

---

**Kraj dodatnih objašnjenja** 📚
