package com.codealpha.gradetracker;

import com.codealpha.gradetracker.model.GradeBook;
import com.codealpha.gradetracker.service.ApiServer;
import com.codealpha.gradetracker.service.GradeService;
import com.codealpha.gradetracker.service.ReportService;
import com.codealpha.gradetracker.ui.ConsoleUI;

public class Main {
    public static void main(String[] args) throws Exception {
        String mode = args.length > 0 ? args[0].toLowerCase() : "console";

        if (mode.equals("web")) {
            runWeb();
        } else {
            runConsole();
        }
    }

    private static void runConsole() {
        new ConsoleUI("data/students.csv").run();
    }

    private static void runWeb() throws Exception {
        GradeBook gradeBook = new GradeBook();
        GradeService gradeService = new GradeService(gradeBook, "data/students.csv");
        gradeService.load();
        ReportService reportService = new ReportService(gradeBook);
        new ApiServer(gradeBook, gradeService, reportService, "src/main/webapp").start(8080);
        
        System.out.println("Press Ctrl+C or click the red Stop button in Eclipse to shut down.");
        Thread.currentThread().join(); // Keeps the server alive
    }
}