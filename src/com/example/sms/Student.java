package com.example.sms;

import java.io.Serializable;

public class Student extends Person implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private Integer age;
    private String course;
    private Double marks;

    public Student(int id, String name, String email, Integer age, String course, Double marks) {
        super(name, email);
        this.id = id;
        this.age = age;
        this.course = course;
        this.marks = marks;
    }

    public int getId() { return id; }
    public Integer getAge() { return age; }
    public String getCourse() { return course; }
    public Double getMarks() { return marks; }
    public void setCourse(String course) { this.course = course; }
    public void setAge(Integer age) { this.age = age; }
    public void setMarks(Double marks) { this.marks = marks; }

    @Override
    public String getRole() { return "Student"; }

    public static class IdGenerator {
        private static int nextId = 1;
        public static synchronized int next() { return nextId++; }
        public static synchronized void update(int usedId) {
            if (usedId >= nextId) nextId = usedId + 1;
        }
    }
}
