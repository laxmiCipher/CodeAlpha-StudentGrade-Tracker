package com.codealpha.gradetracker.service;

import com.codealpha.gradetracker.model.GradeBook;
import com.codealpha.gradetracker.model.Student;
import com.codealpha.gradetracker.ui.Colors;
import java.util.*;

public class ReportService {
    private final GradeBook gradeBook;

    public ReportService(GradeBook gradeBook) {
        this.gradeBook = gradeBook;
    }

    public Map<String, Object> buildReport() {
        List<Student> ranked = gradeBook.getAll().stream()
                .sorted(Comparator.comparingDouble(Student::getAverage).reversed())
                .toList();

        List<Map<String, Object>> rows = new ArrayList<>();
        int rank = 1;
        for (Student s : ranked) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("rank",    rank++);
            m.put("id",      s.getId());
            m.put("name",    s.getName());
            m.put("average", round(s.getAverage()));
            m.put("highest", round(s.getHighest()));
            m.put("lowest",  round(s.getLowest()));
            m.put("grade",   s.getLetterGrade());
            m.put("attendance", round(s.getAttendance()));
            rows.add(m);
        }

        double classAvg = gradeBook.getAll().stream()
                .mapToDouble(Student::getAverage).average().orElse(0);

        double classAttendance = gradeBook.getAll().stream()
                .mapToDouble(Student::getAttendance).average().orElse(0);

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("students", rows);
        report.put("classAverage", round(classAvg));
        report.put("classAttendance", round(classAttendance));
        report.put("count", gradeBook.size());
        report.put("distribution", distribution());
        report.put("subjectAverages", getSubjectAverages());
        report.put("curveSuggestion", curveSuggestion(classAvg));
        return report;
    }

    private Map<String, Integer> distribution() {
        int a = 0, b = 0, c = 0, d = 0, f = 0;
        for (Student s : gradeBook.getAll()) {
            switch (s.getLetterGrade()) {
                case "A" -> a++; case "B" -> b++; case "C" -> c++; case "D" -> d++; default -> f++;
            }
        }
        Map<String, Integer> m = new LinkedHashMap<>();
        m.put("A", a); m.put("B", b); m.put("C", c); m.put("D", d); m.put("F", f);
        return m;
    }

    private Map<String, Double> getSubjectAverages() {
        String[] subjects = {"Java", "DSA", "DBMS", "OS", "Networks"};
        Map<String, Double> result = new LinkedHashMap<>();
        for (String sub : subjects) {
            double total = 0; int count = 0;
            for (Student s : gradeBook.getAll()) {
                if (s.getSubjectScores().containsKey(sub)) {
                    total += s.getSubjectScores().get(sub);
                    count++;
                }
            }
            result.put(sub, count == 0 ? 0.0 : round(total / count));
        }
        return result;
    }

    private String curveSuggestion(double classAvg) {
        if (classAvg <= 0 || classAvg >= 75) return null;
        return String.format("Class average is %.2f. Consider a +%.2f point curve to reach 75.", classAvg, 75.0 - classAvg);
    }

    private double round(double d) { return Math.round(d * 100.0) / 100.0; }

    // CONSOLE METHODS
    public void printFullReport() {
        if (gradeBook.isEmpty()) { System.out.println(Colors.paint(Colors.YELLOW, "  (no students yet)")); return; }
        System.out.println(Colors.BOLD + Colors.CYAN + "\n  🏅  LEADERBOARD" + Colors.RESET);
        gradeBook.getAll().stream().sorted(Comparator.comparingDouble(Student::getAverage).reversed()).forEach(s -> 
            System.out.printf("  %-4s %-6s %-18s Avg: %5.2f | Att: %5.1f%%%n", 
                "", s.getId(), s.getName(), s.getAverage(), s.getAttendance()));
    }
}