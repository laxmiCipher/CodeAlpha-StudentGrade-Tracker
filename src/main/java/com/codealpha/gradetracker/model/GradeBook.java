package com.codealpha.gradetracker.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GradeBook {
    private final List<Student> students = new ArrayList<>();
    private int nextStudentNumber = 1;

    public Student createStudent(String name) {
        String id = String.format("STU-%04d", nextStudentNumber++);
        Student s = new Student(id, name);
        students.add(s);
        return s;
    }

    public void addStudent(Student s) {
        students.add(s);
        try {
            int n = Integer.parseInt(s.getId().replace("STU-", ""));
            if (n >= nextStudentNumber) nextStudentNumber = n + 1;
        } catch (NumberFormatException ignored) {}
    }

    public Optional<Student> findById(String id) {
        return students.stream().filter(s -> s.getId().equalsIgnoreCase(id)).findFirst();
    }

    public boolean nameExists(String name) {
        return students.stream().anyMatch(s -> s.getName().equalsIgnoreCase(name));
    }

    public boolean removeById(String id) {
        return students.removeIf(s -> s.getId().equalsIgnoreCase(id));
    }

    public List<Student> getAll() { return students; }
    public boolean isEmpty()      { return students.isEmpty(); }
    public int size()             { return students.size(); }
}