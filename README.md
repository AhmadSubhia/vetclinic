# Veterinärklinikens databas – vetclinic

Java-projektet visar två sätt att läsa djurdata från MySQL:

- `PetJdbc` använder JDBC och en parameteriserad sökning efter djurnamn.
- `PetJpa` använder JPA med Hibernate för att läsa `PetEntity`-poster.

## Krav

- Java 17 eller senare
- Maven
- MySQL med databasen `vetclinic`
- Tabellerna `pet` och `species` enligt den normaliserade modellen i rapporten

Programmet `PetJdbc` förväntar sig kolumnerna `pet.pet_id`, `pet.pet_name`, `pet.species_id`, `species.species_id` och `species.species_name`. `PetJpa` läser `pet_id`, `pet_name` och `species_id` från `pet`.

SQL-skriptet `sql/vetclinic.sql` skapar databasen och tabellerna `owner`, `species`, `pet` och `visit` med primärnycklar, främmande nycklar och datakontroller. Skriptet skapar ett tomt schema och lägger inte in uppgiftsdata. Lägg in uppgiftens ägare, arter, djur och besök innan Java-programmen körs.

Kör skriptet i DBeaver genom att ansluta till MySQL, öppna `sql/vetclinic.sql` och köra hela skriptet. Det använder `CREATE DATABASE IF NOT EXISTS` och `CREATE TABLE IF NOT EXISTS` och tar inte bort befintliga tabeller eller data.

## Databasanslutning

Lösenord och användarnamn sparas inte i projektfilerna. Ange följande miljövariabler i IntelliJ under **Run/Debug Configurations → Environment variables** för både `PetJdbc` och `PetJpa`:

- `VETCLINIC_DB_USER`: MySQL-användarnamn
- `VETCLINIC_DB_PASSWORD`: MySQL-lösenord

Databasens URL i projektet är `jdbc:mysql://localhost:3306/vetclinic`.

I PowerShell kan variablerna sättas för den aktuella terminalsessionen så här:

```powershell
$env:VETCLINIC_DB_USER = "ditt_mysql_användarnamn"
$env:VETCLINIC_DB_PASSWORD = "ditt_mysql_lösenord"
```

## Öppna och köra

1. Öppna projektmappen i IntelliJ IDEA och importera Maven-projektet.
2. Kör `sql/vetclinic.sql` i DBeaver och lägg till uppgiftens data. Kontrollera att anslutningsuppgifterna är konfigurerade.
3. Kör `PetJdbc` eller `PetJpa` från IntelliJ.

## Rapport

Rapporten finns i `report/Inlamningsuppgift2_AhmadSubhia.md`. En PDF-version ingår inte i den här leveransen.
