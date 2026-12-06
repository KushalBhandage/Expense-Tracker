
package com.expensetracker;

import java.io.*;
import java.time.YearMonth;

public class BudgetManager {

    private final String fileName = "data/budget.csv";


    // Load budget for a particular month
    public double loadBudget(YearMonth month) {

        File file = new File(fileName);

        if (!file.exists()) {
            return 0;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",");

                if (data.length == 2
                        && data[0].equals(month.toString())) {

                    return Double.parseDouble(data[1]);
                }
            }

        } catch (Exception e) {

            System.out.println(
                    "Error loading budget: " + e.getMessage());
        }

        return 0;
    }


    // Save or update monthly budget
    public void saveBudget(YearMonth month, double amount) {

        File folder = new File("data");

        folder.mkdirs();

        File file = new File(fileName);

        StringBuilder content = new StringBuilder();

        boolean updated = false;

        try {

            if (file.exists()) {

                try (BufferedReader reader =
                             new BufferedReader(new FileReader(file))) {

                    String line;

                    while ((line = reader.readLine()) != null) {

                        String[] data = line.split(",");

                        if (data.length == 2
                                && data[0].equals(month.toString())) {

                            content.append(month)
                                    .append(",")
                                    .append(amount)
                                    .append("\n");

                            updated = true;

                        } else {

                            content.append(line).append("\n");
                        }
                    }
                }
            }

            if (!updated) {

                content.append(month)
                        .append(",")
                        .append(amount)
                        .append("\n");
            }

            try (FileWriter writer = new FileWriter(file)) {

                writer.write(content.toString());
            }

        } catch (IOException e) {

            System.out.println(
                    "Error saving budget: " + e.getMessage());
        }
    }
}
