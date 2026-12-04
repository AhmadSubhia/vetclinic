# Inlämningsuppgift 2 – LR 2, 4 och 5
## Veterinärklinikens databas – vetclinic

**Namn:** Ahmad Subhia

---

# Del A – Normalisera (LR 2)

## 1. Rita upp en upprepning av data i tabellen och förklara vilket problem den ger vid uppdatering

Den ursprungliga tabellen innehåller information om ägare, djur och besök i samma tabell.

Problemet är att information om samma ägare och djur upprepas flera gånger.

Exempelvis förekommer Anna Berg och hennes telefonnummer på flera rader eftersom hon har flera besök.

Detta kan skapa tre typer av anomalier:

- **Uppdateringsanomali:** Om Annas telefonnummer ändras måste det uppdateras på flera rader. Om en rad missas kan databasen innehålla olika telefonnummer för samma person.
- **Insättningsanomali:** Det kan vara svårt att registrera en ny ägare innan ägaren har ett djur eller ett besök.
- **Borttagningsanomali:** Om det enda besöket för ett djur tas bort kan även information om djuret och dess ägare försvinna.

För att lösa problemet delar jag upp informationen i tre tabeller:

1. `owner` – innehåller information om ägarna.
2. `pet` – innehåller information om djuren och deras ägare.
3. `visit` – innehåller information om djurens besök.

Relationerna mellan tabellerna:

- En ägare kan ha flera djur (One-to-Many).
- Ett djur kan ha flera besök (One-to-Many).

## 2. Skapa databasen vetclinic och tabellerna owner, pet och visit

Jag skapade databasen `vetclinic` och tre tabeller med primärnycklar och främmande nycklar.

```sql
CREATE DATABASE vetclinic;
USE vetclinic;

CREATE TABLE owner (
    owner_id INT AUTO_INCREMENT PRIMARY KEY,
    owner_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20)
);

CREATE TABLE pet (
    pet_id INT AUTO_INCREMENT PRIMARY KEY,
    pet_name VARCHAR(100) NOT NULL,
    species VARCHAR(50),
    owner_id INT NOT NULL,
    FOREIGN KEY (owner_id)
        REFERENCES owner(owner_id)
);

CREATE TABLE visit (
    visit_id INT AUTO_INCREMENT PRIMARY KEY,
    pet_id INT NOT NULL,
    visit_date DATE,
    diagnosis VARCHAR(255),
    fee DECIMAL(10,2),
    FOREIGN KEY (pet_id)
        REFERENCES pet(pet_id)
);
```

**Förklaring:**

- `PRIMARY KEY` identifierar varje rad unikt.
- `AUTO_INCREMENT` skapar automatiskt ett nytt ID.
- `FOREIGN KEY` kopplar ihop tabellerna och säkerställer att relationerna är giltiga.

## 3. Lägg in all data och kontrollera antal rader

Jag lade in informationen från uppgiften i rätt tabeller.

Varje ägare registrerades bara en gång, varje djur registrerades bara en gång och varje besök registrerades separat.

Jag lade även till mig själv och mitt eget djur:

- Ägare: Ahmad Subhia
- Djur: Wolf
- Art: Wolf

För att kontrollera antalet rader använde jag:

```sql
SELECT COUNT(*) AS total_owners FROM owner;

SELECT COUNT(*) AS total_pets FROM pet;

SELECT COUNT(*) AS total_visits FROM visit;
```

Jag använde även en fråga för att visa alla tre resultaten samtidigt:

```sql
SELECT
    (SELECT COUNT(*) FROM owner) AS total_owners,
    (SELECT COUNT(*) FROM pet) AS total_pets,
    (SELECT COUNT(*) FROM visit) AS total_visits;
```

**Resultat från databasen:**

| Tabell | Antal rader |
|---|---:|
| owner | 5 |
| pet | 5 |
| visit | 6 |

Resultatet visar att databasen innehåller fem ägare, fem djur och sex besök.

---

# Del B – Skydda data (LR 4)

## 4. Se till att pet.name är NOT NULL, owner.phone är UNIQUE och visit.fee har CHECK

Jag lade till regler för att skydda informationen i databasen.

```sql
ALTER TABLE pet
MODIFY pet_name VARCHAR(100) NOT NULL;

ALTER TABLE owner
ADD CONSTRAINT unique_phone UNIQUE (phone);

ALTER TABLE visit
ADD CONSTRAINT chk_fee CHECK (fee >= 0);
```

**Förklaring:**

- `NOT NULL` betyder att djurets namn inte får saknas.
- `UNIQUE` betyder att två ägare inte kan ha samma telefonnummer.
- `CHECK (fee >= 0)` betyder att besöksavgiften inte får vara negativ.

## 5. Försök bryta mot två regler

Jag testade att bryta mot två regler för att kontrollera att databasen fungerar korrekt.

**Test 1 – FOREIGN KEY**

```sql
INSERT INTO visit
(pet_id, visit_date, diagnosis, fee)
VALUES
(9999, '2026-05-01', 'Test', 100);
```

**Resultat:** MySQL gav ett FOREIGN KEY-fel eftersom djuret med `pet_id = 9999` inte finns i tabellen `pet`.

**Test 2 – CHECK**

```sql
INSERT INTO visit
(pet_id, visit_date, diagnosis, fee)
VALUES
(1, '2026-05-01', 'Test', -100);
```

**Resultat:** MySQL gav ett CHECK-fel eftersom avgiften är negativ.

Testerna visar att databasen förhindrar ogiltiga relationer och negativa avgifter.

## 6. Skriv en transaktion som lägger till en ny ägare och flyttar ett djur till den nya ägaren

Jag använde en transaktion för att skapa en ny ägare och flytta djuret Pelle till den nya ägaren.

```sql
START TRANSACTION;

INSERT INTO owner (owner_name, phone)
VALUES ('Test Owner', '070-999 99 99');

SET @new_owner_id = LAST_INSERT_ID();

UPDATE pet
SET owner_id = @new_owner_id
WHERE pet_id = 4;

COMMIT;
```

**Förklaring:**

1. `START TRANSACTION` startar transaktionen.
2. `INSERT` skapar en ny ägare.
3. `LAST_INSERT_ID()` hämtar ID-numret för den nya ägaren.
4. `UPDATE` flyttar djuret Pelle till den nya ägaren.
5. `COMMIT` sparar ändringarna.

---

# Del C – Java mot databasen (LR 5)

## 7. Skriv en liten Java-klass som listar alla djur med JDBC och en som gör det med JPA/Hibernate

Jag skapade Java-klasser för att hämta information om djuren från databasen.

### JDBC

Med JDBC skriver jag SQL-frågor direkt och använder `Connection`, `Statement` och `ResultSet` för att ansluta till databasen och läsa resultatet.

Exempel på SQL-fråga:

```sql
SELECT p.pet_id, p.pet_name, s.species_name
FROM pet p
JOIN species s
ON p.species_id = s.species_id;
```

Frågan hämtar djurens ID, namn och artnamn genom att koppla ihop tabellerna `pet` och `species`.

### JPA/Hibernate

Jag skapade också en entitetsklass som heter `PetEntity` och använder JPA/Hibernate för att hämta information från databasen.

Jag aktiverade SQL-logging för att se vilka SQL-frågor Hibernate genererar.

Exempel på SQL-logg:

```sql
select
    pe1_0.pet_id,
    pe1_0.pet_name,
    pe1_0.species_id
from pet pe1_0;
```

Min JPA-entitet hämtade `species_id`, medan JDBC-frågan använde JOIN för att hämta artnamnet.

### Skillnader mellan JDBC och JPA/Hibernate

- JDBC kräver att programmeraren skriver SQL-frågorna själv.
- JPA/Hibernate använder entiteter och ORM för att koppla Java-objekt till databastabeller.
- JDBC ger mer direkt kontroll över SQL-frågorna.
- JPA/Hibernate kan minska mängden kod som behövs för vanliga databasoperationer.



## 8. Skriv en JDBC-metod findPetsByName(String name) och anropa den på ett säkert sätt

Jag skapade en metod som söker efter ett djur med ett visst namn.

Jag använder `PreparedStatement` för att skydda frågan mot SQL injection.

```java
public static void findPetsByName(String name) {

    String sql = """
        SELECT p.pet_id, p.pet_name, s.species_name
        FROM pet p
        JOIN species s
        ON p.species_id = s.species_id
        WHERE p.pet_name = ?
        """;

    try (Connection connection =
             DriverManager.getConnection(URL, USER, PASSWORD);

         PreparedStatement statement =
             connection.prepareStatement(sql)) {

        statement.setString(1, name);

        try (ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                System.out.println(
                    resultSet.getInt("pet_id") + " | " +
                    resultSet.getString("pet_name") + " | " +
                    resultSet.getString("species_name")
                );
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }
}
```

Jag anropar metoden så här:

```java
findPetsByName("Rex");
```

**Förklaring:**

- `?` används som parameter i SQL-frågan.
- `setString(1, name)` skickar in sökvärdet på ett säkert sätt.
- `PreparedStatement` skyddar mot SQL injection.
- `try-with-resources` ser till att databasresurserna stängs automatiskt.

Jag använder inte strängkonkatenering för att bygga SQL-frågan.

---

# Del D – Fördjupning (krävs för VG)

## 9. Skapa en tabell species och ersätt textkolumnen i pet med en främmande nyckel

Jag skapade en separat tabell som heter `species` för att lagra djurarter.

```sql
CREATE TABLE species (
    species_id INT AUTO_INCREMENT PRIMARY KEY,
    species_name VARCHAR(50) NOT NULL UNIQUE
);
```

Jag lade in arterna Hund, Katt och Kanin. Jag lade även till Wolf för mitt eget djur.

Därefter lade jag till en kolumn `species_id` i tabellen `pet`.

```sql
ALTER TABLE pet
ADD COLUMN species_id INT;
```

För att flytta den befintliga informationen från den gamla textkolumnen till den nya kolumnen använde jag `UPDATE JOIN`.

```sql
UPDATE pet p
JOIN species s
ON p.species = s.species_name
SET p.species_id = s.species_id;
```

Sedan lade jag till en FOREIGN KEY:

```sql
ALTER TABLE pet
ADD CONSTRAINT fk_pet_species
FOREIGN KEY (species_id)
REFERENCES species(species_id);
```

När informationen hade flyttats tog jag bort den gamla textkolumnen:

```sql
ALTER TABLE pet
DROP COLUMN species;
```

### Demonstration av INSERT ... SELECT

För att visa hur `INSERT ... SELECT` fungerar skapade jag även en temporär tabell med de befintliga arterna:

```sql
CREATE TEMPORARY TABLE species_source AS
SELECT DISTINCT species_name
FROM species;
```

Därefter använde jag:

```sql
INSERT INTO species (species_name)
SELECT DISTINCT species_name
FROM species_source
WHERE species_name NOT IN (
    SELECT species_name FROM species
);
```

Jag kontrollerade resultatet med:

```sql
SELECT * FROM species
ORDER BY species_id;
```

Resultatet visade fyra arter:

| species_id | species_name |
|---:|---|
| 1 | Hund |
| 2 | Katt |
| 3 | Kanin |
| 7 | Wolf |

Inga dubbletter skapades eftersom alla arter redan fanns i tabellen.

**Vilken anomali förhindras?**

När arterna lagras i en separat tabell behöver artnamnet bara registreras på ett ställe.

Om ett artnamn ändras behöver man bara uppdatera en rad i tabellen `species`, i stället för flera rader i tabellen `pet`.

Det minskar risken för uppdateringsanomali.

**Obs:** Den praktiska migreringen från den gamla kolumnen `pet.species` gjordes med `UPDATE JOIN`. Demonstrationen med `INSERT ... SELECT` gjordes senare med en temporär tabell, eftersom den gamla textkolumnen redan hade tagits bort.

## 10. Förklara när man medvetet kan välja att inte normalisera, med ett exempel

I vissa situationer kan man välja att inte normalisera databasen helt.

Ett exempel är en rapporteringsdatabas eller ett system som ofta behöver visa information från flera tabeller samtidigt.

Genom att lagra viss information tillsammans kan man minska antalet JOIN-frågor och ibland förbättra läsprestandan.

Nackdelen är att information kan upprepas och att risken för uppdateringsanomali ökar.

Därför kan denormalisering vara ett medvetet val när läsprestanda är viktigare än att undvika all redundans.

---

# Sammanfattning

I den här uppgiften har jag skapat databasen `vetclinic` och arbetat med normalisering, primärnycklar, främmande nycklar och dataintegritet.

Jag har även testat regler med FOREIGN KEY och CHECK, använt transaktioner och anslutit Java till databasen med både JDBC och JPA/Hibernate.

Jag har skapat en separat tabell för djurarter och kopplat den till tabellen `pet`.

Databasen innehåller nu:

- 5 ägare
- 5 djur
- 6 besök

Mitt eget djur, Wolf, finns registrerat med ägaren Ahmad Subhia.