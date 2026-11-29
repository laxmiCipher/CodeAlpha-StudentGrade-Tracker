package com.codealpha.gradetracker.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class Student {
    private final String id;
    private final String name;
    private final Map<String, Double> subjectScores = new LinkedHashMap<>();
    private double attendance = 100.0; 
    private String phone = ""; // NEW: Field to store WhatsApp number

    public Student(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId()   { return id; }
    public String getName() { return name; }
    public Map<String, Double> getSubjectScores() { return subjectScores; }
    
    // Attendance getter and setter
    public double getAttendance() { return attendance; }
    public void setAttendance(double attendance) { 
        if (attendance >= 0 && attendance <= 100) {
            this.attendance = attendance; 
        }
    }

    // NEW: Phone getter and setter
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public void addScore(String subject, double score) {
        if (score < 0 || score > 100)
            throw new IllegalArgumentException("Score must be between 0 and 100");
        subjectScores.put(subject, score);
    }

    public double getAverage() {
        if (subjectScores.isEmpty()) return 0.0;
        double sum = 0;
        for (double s : subjectScores.values()) sum += s;
        return sum / subjectScores.size();
    }

    public double getHighest() {
        return subjectScores.values().stream().mapToDouble(Double::doubleValue).max().orElse(0);
    }

    public double getLowest() {
        return subjectScores.values().stream().mapToDouble(Double::doubleValue).min().orElse(0);
    }

    public String getLetterGrade() {
        double a = getAverage();
        if (subjectScores.isEmpty()) return "—";
        if (a >= 90) return "A";
        if (a >= 80) return "B";
        if (a >= 70) return "C";
        if (a >= 60) return "D";
        return "F";
    }
}