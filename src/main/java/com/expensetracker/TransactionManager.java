package com.expensetracker;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class TransactionManager {

    private final String fileName = "data/transactions.csv";

    // Save transactions into CSV file
    public void saveTransactions(ArrayList<Transaction> transactions) {

        try {
            File folder = new File("data");
            folder.mkdirs();

            FileWriter writer = new FileWriter(fileName);

            for (Transaction t : transactions) {

                writer.write(
                    t.getType() + "," +
                    t.getCategory() + "," +
                    t.getAmount() + "," +
                    t.getDescription().replace(",", " ") + "," +
                    t.getDate() + "\n"
                );
            }

            writer.close();

        } catch (IOException e) {
            System.out.println("Error saving transactions: " + e.getMessage());
        }
    }

    // Load transactions from CSV file
    public ArrayList<Transaction> loadTransactions() {

        ArrayList<Transaction> transactions = new ArrayList<>();

        File file = new File(fileName);

        if (!file.exists()) {
            return transactions;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",", 5);

                if (data.length == 5) {

                    Transaction t = new Transaction(
                        data[0],
                        data[1],
                        Double.parseDouble(data[2]),
                        data[3],
                        LocalDate.parse(data[4])
                    );

                    transactions.add(t);
                }
            }

        } catch (Exception e) {
            System.out.println("Error loading transactions: " + e.getMessage());
        }

        return transactions;
    }
}
