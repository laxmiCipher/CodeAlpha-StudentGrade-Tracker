package com.codealpha.gradetracker.ui;

import com.codealpha.gradetracker.model.GradeBook;
import com.codealpha.gradetracker.model.Student;
import com.codealpha.gradetracker.service.GradeService;
import com.codealpha.gradetracker.service.ReportService;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private final Scanner sc = new Scanner(System.in);
    private final GradeBook gradeBook = new GradeBook();
    private final GradeService service;
    private final ReportService reports;

    public ConsoleUI(String dataFile) {
        this.service = new GradeService(gradeBook, dataFile);
        this.reports = new ReportService(gradeBook);
    }

    public void run() {
        printBanner();
        try {
            service.load();
            if (!gradeBook.isEmpty())
                System.out.println("  " + Colors.paint(Colors.DIM, "Loaded " + gradeBook.size() + " student(s) from disk."));
        } catch (IOException e) {
            System.out.println(Colors.paint(Colors.RED, "  Load error: " + e.getMessage()));
        }

        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> addStudent();
                    case "2" -> addScore();
                    case "3" -> reports.printFullReport();
                    case "4" -> searchStudent();
                    case "5" -> deleteStudent();
                    case "6" -> { service.save(); System.out.println("  " + Colors.paint(Colors.GREEN, "✔ Saved.")); }
                    case "0" -> { service.save(); System.out.println("\n  " + Colors.paint(Colors.CYAN, "Goodbye 👋")); running = false; }
                    default  -> System.out.println("  " + Colors.paint(Colors.RED, "Invalid choice."));
                }
            } catch (Exception e) {
                System.out.println("  " + Colors.paint(Colors.RED, "⚠ " + e.getMessage()));
            }
        }
        sc.close();
    }

    private void printBanner() {
        String c = Colors.CYAN + Colors.BOLD;
        System.out.println(c + """
                ╔══════════════════════════════════════════════════════════════╗
                ║                                                              ║
                ║           🎓  STUDENT GRADE TRACKER  🎓                       ║
                ║           A CodeAlpha Java Internship Project                ║
                ║                                                              ║
                ╚══════════════════════════════════════════════════════════════╝
                """ + Colors.RESET);
    }

    private void printMenu() {
        System.out.println("\n" + Colors.BOLD + Colors.BLUE + "  ┌──────── MAIN MENU ────────┐" + Colors.RESET);
        System.out.println("  │ 1) Add student            │");
        System.out.println("  │ 2) Add score              │");
        System.out.println("  │ 3) Show full report       │");
        System.out.println("  │ 4) Search student         │");
        System.out.println("  │ 5) Delete student         │");
        System.out.println("  │ 6) Save                   │");
        System.out.println("  │ 0) Exit                   │");
        System.out.println(Colors.BOLD + Colors.BLUE + "  └───────────────────────────┘" + Colors.RESET);
        System.out.print("  Choose: ");
    }

    private void addStudent() {
        System.out.print("  Student name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) throw new IllegalArgumentException("Name cannot be empty");
        if (gradeBook.nameExists(name)) System.out.println("  " + Colors.paint(Colors.YELLOW, "⚠ A student with this name already exists — adding anyway."));
        Student s = gradeBook.createStudent(name);
        System.out.println("  " + Colors.paint(Colors.GREEN, "✔ Added " + s.getName() + " (" + s.getId() + ")"));
    }

    private void addScore() {
        if (gradeBook.isEmpty()) throw new IllegalStateException("Add a student first");
        System.out.print("  Student ID (e.g. STU-0001): ");
        String id = sc.nextLine().trim();
        Student s = gradeBook.findById(id).orElseThrow(() -> new IllegalArgumentException("No student with ID " + id));
        
        // UPDATED: Ask for the subject
        System.out.print("  Subject (e.g. Java, DSA, DBMS, OS, Networks): ");
        String subject = sc.nextLine().trim();
        if (subject.isEmpty()) throw new IllegalArgumentException("Subject cannot be empty");

        System.out.print("  Score (0-100): ");
        double score = Double.parseDouble(sc.nextLine().trim());
        
        // UPDATED: Pass the subject to the Student model
        s.addScore(subject, score); 
        
        System.out.println("  " + Colors.paint(Colors.GREEN, "✔ " + subject + " score added to " + s.getName() + " — new avg: " + String.format("%.2f", s.getAverage())));
    }

    private void searchStudent() {
        System.out.print("  Search by name: ");
        String q = sc.nextLine().trim();
        // Note: findByName was removed from GradeBook during the web update, so we'll just stream it here safely
        List<Student> results = gradeBook.getAll().stream()
                .filter(s -> s.getName().toLowerCase().contains(q.toLowerCase()))
                .toList();
                
        if (results.isEmpty()) { System.out.println("  " + Colors.paint(Colors.YELLOW, "No matches.")); return; }
        System.out.println("  " + Colors.BOLD + "Matches:" + Colors.RESET);
        results.forEach(s -> System.out.printf("   %s  %-18s  avg=%.2f  grade=%s%n", s.getId(), s.getName(), s.getAverage(), s.getLetterGrade()));
    }

    private void deleteStudent() {
        if (gradeBook.isEmpty()) throw new IllegalStateException("Grade book is empty");
        System.out.print("  Student ID to delete: ");
        String id = sc.nextLine().trim();
        boolean ok = gradeBook.removeById(id);
        if (!ok) throw new IllegalArgumentException("No student with ID " + id);
        System.out.println("  " + Colors.paint(Colors.GREEN, "✔ Deleted."));
    }
}