
package com.expensetracker;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import com.formdev.flatlaf.FlatLightLaf;

public class Main {

    // Transaction storage
    private static TransactionManager transactionManager =
            new TransactionManager();

    private static ArrayList<Transaction> transactions =
            new ArrayList<>();

    // Dashboard totals
    private static double totalIncome = 0;
    private static double totalExpense = 0;

    // Dashboard components
    private static JLabel incomeLabel;
    private static JLabel expenseLabel;
    private static JLabel balanceLabel;

    private static DefaultTableModel tableModel;

    // Monthly Budget
    private static BudgetManager budgetManager =
            new BudgetManager();

    private static JLabel budgetLabel;
    private static JLabel spentLabel;
    private static JLabel remainingLabel;
    private static JLabel percentageLabel;

    private static JProgressBar budgetProgress;

    private static double monthlyBudget = 0;


    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            FlatLightLaf.setup();

            createDashboard();
        });
    }


    // Create main dashboard
    private static void createDashboard() {

        // Load saved transactions
        transactions = transactionManager.loadTransactions();

        JFrame frame = new JFrame("Personal Expense Tracker and Monthly Budget Planner");

        frame.setSize(1000, 750);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        frame.setLayout(new BorderLayout(15, 15));

        // Heading
        JLabel heading = new JLabel(
                "Personal Expense Tracker and Monthly Budget Planner");

        heading.setFont(new Font("Arial", Font.BOLD, 23));

        JPanel topPanel =
                new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));

        topPanel.add(heading);

        frame.add(topPanel, BorderLayout.NORTH);


        // Dashboard summary cards
        JPanel cardsPanel = new JPanel(
                new GridLayout(1, 3, 15, 15));

        incomeLabel = new JLabel("₹ 0.00");
        expenseLabel = new JLabel("₹ 0.00");
        balanceLabel = new JLabel("₹ 0.00");

        cardsPanel.add(createCard("Total Income", incomeLabel));
        cardsPanel.add(createCard("Total Expenses", expenseLabel));
        cardsPanel.add(createCard("Available Balance", balanceLabel));


        // Top section: Cards and Budget Planner
        JPanel topContent = new JPanel();

        topContent.setLayout(
                new BoxLayout(topContent, BoxLayout.Y_AXIS));

        topContent.add(cardsPanel);
        topContent.add(Box.createVerticalStrut(15));

        topContent.add(createBudgetPanel(frame));


        JPanel centerPanel = new JPanel(
                new BorderLayout(15, 15));

        centerPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 20, 20, 20));

        centerPanel.add(topContent, BorderLayout.NORTH);


        // Transaction table
        String[] columns = {
                "Type",
                "Category",
                "Amount",
                "Description",
                "Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable transactionTable = new JTable(tableModel);

        JScrollPane scrollPane =
                new JScrollPane(transactionTable);

        JPanel tablePanel =
                new JPanel(new BorderLayout(10, 10));

        JLabel tableHeading =
                new JLabel("Transaction History");

        tableHeading.setFont(
                new Font("Arial", Font.BOLD, 18));

        tablePanel.add(tableHeading, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(tablePanel, BorderLayout.CENTER);

        frame.add(centerPanel, BorderLayout.CENTER);


        // Add, Edit and Delete buttons
        JButton addButton = new JButton("Add Transaction");
        JButton editButton = new JButton("Edit Transaction");
        JButton deleteButton = new JButton("Delete Transaction");

        addButton.addActionListener(
                e -> addTransaction(frame));

        editButton.addActionListener(
                e -> editTransaction(frame, transactionTable));

        deleteButton.addActionListener(
                e -> deleteTransaction(frame, transactionTable));

        JPanel bottomPanel =
                new JPanel(new FlowLayout(FlowLayout.RIGHT));

        bottomPanel.add(addButton);
        bottomPanel.add(editButton);
        bottomPanel.add(deleteButton);

        frame.add(bottomPanel, BorderLayout.SOUTH);


        // Display saved transactions
        refreshTable();

        frame.setVisible(true);
    }


    // Create dashboard summary card
    private static JPanel createCard(String title, JLabel value) {

        JPanel panel =
                new JPanel(new GridLayout(2, 1, 5, 5));

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)
                )
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Arial", Font.PLAIN, 16));

        value.setFont(
                new Font("Arial", Font.BOLD, 24));

        panel.add(titleLabel);
        panel.add(value);

        return panel;
    }


    // Add a new transaction
    private static void addTransaction(JFrame frame) {

        String[] types = {"INCOME", "EXPENSE"};

        JComboBox<String> typeBox =
                new JComboBox<>(types);

        JTextField categoryField = new JTextField();
        JTextField amountField = new JTextField();
        JTextField descriptionField = new JTextField();

        JPanel form = new JPanel(
                new GridLayout(4, 2, 10, 10));

        form.add(new JLabel("Transaction Type:"));
        form.add(typeBox);

        form.add(new JLabel("Category:"));
        form.add(categoryField);

        form.add(new JLabel("Amount:"));
        form.add(amountField);

        form.add(new JLabel("Description:"));
        form.add(descriptionField);

        int result = JOptionPane.showConfirmDialog(
                frame,
                form,
                "Add Transaction",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String type =
                    typeBox.getSelectedItem().toString();

            String category =
                    categoryField.getText().trim();

            String description =
                    descriptionField.getText().trim();

            if (category.isEmpty()) {
                JOptionPane.showMessageDialog(
                        frame, "Enter a category.");
                return;
            }

            double amount =
                    Double.parseDouble(amountField.getText());

            if (!Double.isFinite(amount) || amount <= 0) {
                JOptionPane.showMessageDialog(
                        frame, "Enter a valid positive amount.");
                return;
            }

            Transaction transaction = new Transaction(
                    type,
                    category,
                    amount,
                    description,
                    LocalDate.now()
            );

            transactions.add(transaction);

            saveAndRefresh();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    frame, "Please enter a valid amount.");
        }
    }


    // Edit an existing transaction
    private static void editTransaction(
            JFrame frame, JTable transactionTable) {

        int selectedRow =
                transactionTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    frame, "Please select a transaction first.");
            return;
        }

        Transaction oldTransaction =
                transactions.get(selectedRow);

        JComboBox<String> typeBox =
                new JComboBox<>(
                        new String[]{"INCOME", "EXPENSE"});

        typeBox.setSelectedItem(
                oldTransaction.getType());

        JTextField categoryField =
                new JTextField(oldTransaction.getCategory());

        JTextField amountField =
                new JTextField(
                        String.valueOf(oldTransaction.getAmount()));

        JTextField descriptionField =
                new JTextField(oldTransaction.getDescription());

        JPanel form = new JPanel(
                new GridLayout(4, 2, 10, 10));

        form.add(new JLabel("Type:"));
        form.add(typeBox);

        form.add(new JLabel("Category:"));
        form.add(categoryField);

        form.add(new JLabel("Amount:"));
        form.add(amountField);

        form.add(new JLabel("Description:"));
        form.add(descriptionField);

        int result = JOptionPane.showConfirmDialog(
                frame,
                form,
                "Edit Transaction",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String newType =
                    typeBox.getSelectedItem().toString();

            String newCategory =
                    categoryField.getText().trim();

            String newDescription =
                    descriptionField.getText().trim();

            if (newCategory.isEmpty()) {
                JOptionPane.showMessageDialog(
                        frame, "Enter a category.");
                return;
            }

            double newAmount =
                    Double.parseDouble(amountField.getText());

            if (!Double.isFinite(newAmount) || newAmount <= 0) {
                JOptionPane.showMessageDialog(
                        frame, "Enter a valid positive amount.");
                return;
            }

            Transaction updatedTransaction =
                    new Transaction(
                            newType,
                            newCategory,
                            newAmount,
                            newDescription,
                            oldTransaction.getDate()
                    );

            transactions.set(
                    selectedRow, updatedTransaction);

            saveAndRefresh();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    frame, "Enter a valid amount.");
        }
    }


    // Delete a transaction
    private static void deleteTransaction(
            JFrame frame, JTable transactionTable) {

        int selectedRow =
                transactionTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    frame, "Please select a transaction first.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                frame,
                "Are you sure you want to delete this transaction?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            transactions.remove(selectedRow);

            saveAndRefresh();
        }
    }


    // Save transactions and refresh dashboard
    private static void saveAndRefresh() {

        transactionManager.saveTransactions(transactions);

        refreshTable();
    }


    // Refresh transaction table and calculate totals
    private static void refreshTable() {

        tableModel.setRowCount(0);

        totalIncome = 0;
        totalExpense = 0;

        for (Transaction t : transactions) {

            tableModel.addRow(new Object[]{
                    t.getType(),
                    t.getCategory(),
                    t.getAmount(),
                    t.getDescription(),
                    t.getDate()
            });

            if (t.getType().equals("INCOME")) {

                totalIncome += t.getAmount();

            } else if (t.getType().equals("EXPENSE")) {

                totalExpense += t.getAmount();
            }
        }

        updateSummary();

        updateBudgetSummary();
    }


    // Update dashboard totals
    private static void updateSummary() {

        double balance =
                totalIncome - totalExpense;

        incomeLabel.setText(
                String.format("₹ %.2f", totalIncome));

        expenseLabel.setText(
                String.format("₹ %.2f", totalExpense));

        balanceLabel.setText(
                String.format("₹ %.2f", balance));
    }


    // Create Monthly Budget Panel
    private static JPanel createBudgetPanel(JFrame frame) {

        JPanel panel = new JPanel(
                new GridLayout(3, 2, 10, 10));

        panel.setBorder(
                BorderFactory.createTitledBorder(
                        "Monthly Budget Planner"));

        budgetLabel = new JLabel("Budget: ₹0.00");
        spentLabel = new JLabel("Spent: ₹0.00");
        remainingLabel = new JLabel("Remaining: ₹0.00");
        percentageLabel = new JLabel("0% Used");

        budgetProgress = new JProgressBar(0, 100);

        budgetProgress.setStringPainted(true);

        JButton setBudgetButton =
                new JButton("Set Monthly Budget");

        setBudgetButton.addActionListener(
                e -> setMonthlyBudget(frame));

        panel.add(budgetLabel);
        panel.add(spentLabel);
        panel.add(remainingLabel);
        panel.add(percentageLabel);
        panel.add(budgetProgress);
        panel.add(setBudgetButton);

        updateBudgetSummary();

        return panel;
    }


    // Set monthly budget
    private static void setMonthlyBudget(JFrame frame) {

        String input = JOptionPane.showInputDialog(
                frame,
                "Enter your monthly budget:",
                "Set Monthly Budget",
                JOptionPane.QUESTION_MESSAGE
        );

        if (input == null) {
            return;
        }

        try {

            double amount = Double.parseDouble(input);

            if (!Double.isFinite(amount) || amount <= 0) {
                JOptionPane.showMessageDialog(
                        frame, "Enter a valid positive amount.");
                return;
            }

            YearMonth currentMonth = YearMonth.now();

            budgetManager.saveBudget(
                    currentMonth, amount);

            monthlyBudget = amount;

            updateBudgetSummary();

            JOptionPane.showMessageDialog(
                    frame, "Monthly budget saved successfully!");

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    frame, "Please enter a valid amount.");
        }
    }


    // Update monthly budget details
    private static void updateBudgetSummary() {

        if (budgetLabel == null) {
            return;
        }

        YearMonth currentMonth = YearMonth.now();

        monthlyBudget =
                budgetManager.loadBudget(currentMonth);

        double monthlySpent = 0;

        for (Transaction t : transactions) {

            if (t.getType().equals("EXPENSE")
                    && YearMonth.from(t.getDate())
                            .equals(currentMonth)) {

                monthlySpent += t.getAmount();
            }
        }

        double remaining =
                monthlyBudget - monthlySpent;

        int percentage = 0;

        if (monthlyBudget > 0) {

            percentage = (int) Math.round(
                    (monthlySpent / monthlyBudget) * 100);
        }

        budgetLabel.setText(
                String.format("Budget: ₹%.2f", monthlyBudget));

        spentLabel.setText(
                String.format("Spent: ₹%.2f", monthlySpent));

        remainingLabel.setText(
                String.format("Remaining: ₹%.2f", remaining));

        percentageLabel.setText(
                percentage + "% Used");

        budgetProgress.setValue(
                Math.max(0, Math.min(percentage, 100)));

        if (monthlyBudget == 0) {

            budgetProgress.setString("Set a budget");

        } else if (percentage >= 100) {

            budgetProgress.setString("Budget exceeded!");

        } else if (percentage >= 80) {

            budgetProgress.setString(
                    "Warning: Budget almost used");

        } else {

            budgetProgress.setString(
                    percentage + "%");
        }
    }
}
