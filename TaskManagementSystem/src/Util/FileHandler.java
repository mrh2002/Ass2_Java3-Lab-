package Util;

import model.Task;
import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class FileHandler {

    public static List<Task> loadTasks(String fileName) throws Exception {
        List<Task> tasks = new ArrayList<>();
        File file = new File(fileName);

        if (!file.exists()) {
            createSampleDataFile(fileName);
            return loadTasks(fileName);
        }

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            boolean firstLine = true;

            while ((line = br.readLine()) != null) {
                if (firstLine && line.toLowerCase().contains("id")) {
                    firstLine = false;
                    continue;
                }
                firstLine = false;

                try {
                    String[] p = line.split(",");
                    if (p.length >= 5) {
                        Task task = new Task(
                                Integer.parseInt(p[0].trim()),
                                p[1].trim(),
                                p[2].trim(),
                                p[3].trim(),
                                LocalDate.parse(p[4].trim())
                        );
                        tasks.add(task);
                    }
                } catch (Exception e) {
                    System.out.println("ERROR in line: " + line);
                }
            }
        }
        return tasks;
    }

    public static void saveTasks(String fileName, List<Task> tasks) throws Exception {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            bw.write("ID,Title,Status,AddedBy,Date");
            bw.newLine();

            for (Task task : tasks) {
                bw.write(task.getId() + ","
                        + task.getTitle() + ","
                        + task.getStatus() + ","
                        + task.getAddedBy() + ","
                        + task.getDate());
                bw.newLine();
            }
        }
    }

    private static void createSampleDataFile(String fileName) throws Exception {
        List<Task> sampleTasks = new ArrayList<>();

        sampleTasks.add(new Task(1, "Complete project", "open", "Ahmed", LocalDate.of(2025, 1, 15)));
        sampleTasks.add(new Task(2, "Review code", "closed", "Sara", LocalDate.of(2024, 1, 14)));
        sampleTasks.add(new Task(3, "aWebTask", "open", "Ali", LocalDate.of(2023, 1, 13)));
        sampleTasks.add(new Task(4, "Write tests", "open", "Sami", LocalDate.of(2025, 1, 12)));
        sampleTasks.add(new Task(5, "Fix bugs", "closed", "Ahmed", LocalDate.of(2026, 1, 11)));
        sampleTasks.add(new Task(6, "aexample", "open", "Ali", LocalDate.of(2024, 1, 10)));
        sampleTasks.add(new Task(7, "Update docs", "open", "Sara", LocalDate.of(2023, 1, 9)));
        sampleTasks.add(new Task(8, "Deploy app", "closed", "Sami", LocalDate.of(2024, 1, 8)));

        saveTasks(fileName, sampleTasks);
    }

}
