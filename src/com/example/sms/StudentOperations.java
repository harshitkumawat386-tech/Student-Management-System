package com.example.sms;

import java.util.List;

public interface StudentOperations {
    Student add(String name, String email, Integer age, String course, Double marks)
            throws InvalidStudentException;
    Student update(int id, String name, String email, Integer age, String course, Double marks)
            throws InvalidStudentException;
    void delete(int id);
    List<Student> all();
    List<Student> search(String keyword);
}
