package com.example.sms;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FileStorage {
    private final Path file = Path.of("data", "students.dat");

    public synchronized void save(List<Student> students) {
        try {
            Files.createDirectories(file.getParent());
            try (ObjectOutputStream out = new ObjectOutputStream(
                    new FileOutputStream(file.toFile()))) {
                out.writeObject(new ArrayList<>(students));
            }
        } catch (IOException e) {
            System.err.println("Could not save student records: " + e.getMessage());
        } finally {
            System.out.println("File save operation finished.");
        }
    }

    @SuppressWarnings("unchecked")
    public List<Student> load() {
        if (!Files.exists(file)) return new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file.toFile()))) {
            return (List<Student>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Could not load student records: " + e.getMessage());
            return new ArrayList<>();
        } finally {
            System.out.println("File load operation finished.");
        }
    }
}
