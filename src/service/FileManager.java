package service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    public List<String> readFromFile(String fileName) {
        List<String> lines = new ArrayList<>();

        try {
            File file = new File(fileName);

            if (!file.exists()) {
                file.createNewFile();
                return lines;
            }

            BufferedReader reader = new BufferedReader(new FileReader(file));

            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }

            reader.close();

        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }

        return lines;
    }

    public void writeToFile(String fileName, List<String> lines) {

        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(fileName));

            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }

            writer.close();

        } catch (IOException e) {
            System.out.println("Error writing file: " + e.getMessage());
        }
    }
}
