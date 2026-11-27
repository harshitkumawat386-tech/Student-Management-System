# Student Management System – Core Java Web Version

This version keeps the browser-based interface and CRUD features of the uploaded project, but replaces Spring Boot, Spring Data JPA and H2 with Core Java.

## Requirements
- JDK 17 or newer
- No Maven, Spring Boot, database or external Java libraries required

## Run on Windows
1. Extract this ZIP.
2. Open Command Prompt in the extracted `StudentManagement_CoreJava_Web` folder.
3. Compile:

   `javac --add-modules jdk.httpserver -d out src/com/example/sms/*.java`

4. Run:

   `java --add-modules jdk.httpserver -cp out com.example.sms.StudentManagementApplication`

5. Open `http://localhost:8080` in your browser.

## Features
- Add, list, search, update and delete students
- Browser interface similar to the supplied project
- Validation for name, email, age (5–100), course and marks (0–100)
- Local persistence in `data/students.dat` using object serialization
- Deserialization when the application starts
- Multithreaded HTTP server and background file saving

## Syllabus concepts
- Unit 1: data types, variables, operators, conditions, loops, arrays, classes and objects
- Unit 2: abstract class, inheritance, interface, static nested class, wrapper classes, packages, `this`, `super`, access control
- Unit 3: custom exception, `try`, `catch`, `finally`, `throw`, `throws`
- Unit 4: input/output streams, object serialization and deserialization
- Unit 5: multithreading and event-driven browser interface

Note: This is a Core Java HTTP server application. It does not use Spring Boot or a database. The HTML/CSS/JavaScript file is the browser user interface; the application logic and storage are Java.
