# Lost Pet Finder App

A Java desktop application for managing lost pet reports, sightings, and recovery updates.

## Technologies Used

- Java
- Object-Oriented Programming (OOP)
- Java Collections Framework
- File Handling
- Exception Handling
- JSON
- Swing
- ANSI Console UI
- MySQL (optional)
- JDBC (optional)
- Git / GitHub ready project structure

## Features

- Register pet owners
- Create lost pet reports
- Browse active reports
- Search reports by city or species
- Add community sightings
- Mark a pet as found
- Desktop dashboard with tables, forms, and report details
- Save and load application data from JSON files
- Optional JDBC/MySQL repository support

## Project Structure

```text
lost-pet-finder-java/
  data/
    pet-data.json
  sql/
    schema.sql
  src/
    com/lpfinder/...
```

## Compile

```powershell
cd C:\Users\shanj\Downloads\prediction\lost-pet-finder-java
javac -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object { $_.FullName })
```

## Run

```powershell
cd C:\Users\shanj\Downloads\prediction\lost-pet-finder-java
java -cp out com.lpfinder.Main
```

## One-Click Run

You can also double-click `run-app.bat` after Java is installed.

## Optional MySQL Setup

1. Create a MySQL database such as `lost_pet_finder`.
2. Run the script in `sql/schema.sql`.
3. Add a MySQL JDBC driver to your classpath.
4. Update the JDBC settings inside `src/com/lpfinder/config/AppConfig.java`.

The app defaults to JSON file storage so it works immediately without extra setup.

## Optional Advanced Extensions

- Google Maps API for map-based sightings
- OpenCV / TensorFlow for pet image matching
