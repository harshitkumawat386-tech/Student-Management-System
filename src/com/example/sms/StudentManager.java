package com.example.sms;

import java.util.ArrayList;
import java.util.List;

public class StudentManager implements StudentOperations {
    private final List<Student> students;
    private final FileStorage storage = new FileStorage();

    public StudentManager() {
        students = storage.load();
        for (Student s : students) Student.IdGenerator.update(s.getId());
    }

    private void validate(String name, String email, Integer age, String course, Double marks)
            throws InvalidStudentException {
        if (name == null || name.isBlank()) throw new InvalidStudentException("Name is required.");
        if (email == null || !email.matches("^[\\w.-]+@[\\w.-]+\\.[A-Za-z]{2,}$"))
            throw new InvalidStudentException("Email is not valid.");
        if (age == null || age < 5 || age > 100)
            throw new InvalidStudentException("Age must be between 5 and 100.");
        if (course == null || course.isBlank())
            throw new InvalidStudentException("Course is required.");
        if (marks == null || marks < 0 || marks > 100)
            throw new InvalidStudentException("Marks must be between 0 and 100.");
    }

    @Override
    public synchronized Student add(String name, String email, Integer age, String course, Double marks)
            throws InvalidStudentException {
        validate(name, email, age, course, marks);
        Student s = new Student(Student.IdGenerator.next(), name.trim(), email.trim(),
                age, course.trim(), marks);
        students.add(s);
        saveInBackground();
        return s;
    }

    @Override
    public synchronized Student update(int id, String name, String email, Integer age,
                                       String course, Double marks) throws InvalidStudentException {
        validate(name, email, age, course, marks);
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId() == id) {
                Student updated = new Student(id, name.trim(), email.trim(), age, course.trim(), marks);
                students.set(i, updated);
                saveInBackground();
                return updated;
            }
        }
        throw new IllegalArgumentException("Student not found.");
    }

    @Override
    public synchronized void delete(int id) {
        boolean removed = students.removeIf(s -> s.getId() == id);
        if (!removed) throw new IllegalArgumentException("Student not found.");
        saveInBackground();
    }

    @Override
    public synchronized List<Student> all() {
        return new ArrayList<>(students);
    }

    @Override
    public synchronized List<Student> search(String keyword) {
        List<Student> result = new ArrayList<>();
        String key = keyword == null ? "" : keyword.toLowerCase();
        for (Student s : students) {
            if (s.getName().toLowerCase().contains(key)
                    || s.getCourse().toLowerCase().contains(key)) result.add(s);
        }
        return result;
    }

    private void saveInBackground() {
        List<Student> copy = new ArrayList<>(students);
        Thread saveThread = new Thread(() -> storage.save(copy), "student-file-save");
        saveThread.setDaemon(true);
        saveThread.start();
    }
}
