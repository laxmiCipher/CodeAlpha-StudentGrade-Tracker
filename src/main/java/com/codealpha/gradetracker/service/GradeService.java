package com.codealpha.gradetracker.service;

import com.codealpha.gradetracker.model.GradeBook;
import com.codealpha.gradetracker.model.Student;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class GradeService {
    private static final Object LOCK = new Object();
    private final GradeBook gradeBook;
    private final Path dataFile;

    public GradeService(GradeBook gradeBook, String dataFilePath) {
        this.gradeBook = gradeBook;
        this.dataFile  = Paths.get(dataFilePath);
    }

    public void load() throws IOException {
        synchronized (LOCK) {
            if (!Files.exists(dataFile)) return;
            List<String> lines = Files.readAllLines(dataFile);
            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split(",");
                if (parts.length < 3) continue;
                
                Student s = new Student(parts[0].trim(), parts[1].trim());
                s.setAttendance(Double.parseDouble(parts[2].trim())); // Load attendance
                
                for (int i = 3; i < parts.length; i++) {
                    String[] pair = parts[i].split(":");
                    if (pair.length == 2) {
                        try { s.addScore(pair[0].trim(), Double.parseDouble(pair[1].trim())); }
                        catch (NumberFormatException ignored) {}
                    }
                }
                gradeBook.addStudent(s);
            }
        }
    }

    public void save() throws IOException {
        synchronized (LOCK) {
            if (dataFile.getParent() != null)
                Files.createDirectories(dataFile.getParent());

            List<String> out = new ArrayList<>();
            out.add("# id,name,attendance,Subject1:Score1,...");
            for (Student s : gradeBook.getAll()) {
                StringBuilder sb = new StringBuilder();
                sb.append(s.getId()).append(",")
                  .append(s.getName()).append(",")
                  .append(s.getAttendance()); // Save attendance
                
                s.getSubjectScores().forEach((subject, score) -> {
                    sb.append(",").append(subject).append(":").append(score);
                });
                out.add(sb.toString());
            }
            Files.write(dataFile, out);
        }
    }
}