
package com.expensetracker;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import com.formdev.flatlaf.FlatLightLaf;

public class Main {

    private static double totalIncome = 0;
    private static double totalExpense = 0;

    private static JLabel incomeLabel;
    private static JLabel expenseLabel;
    private static JLabel balanceLabel;

    private static DefaultTableModel tableModel;

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            FlatLightLaf.setup();

            createDashboard();

        });
    }

    private static void createDashboard() {

        JFrame frame = new JFrame("Expense Tracker");

        frame.setSize(1000, 650);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        frame.setLayout(new BorderLayout(15, 15));

        // Heading
        JLabel heading = new JLabel("Expense Tracker");

        heading.setFont(new Font("Arial", Font.BOLD, 28));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        topPanel.add(heading);

        frame.add(topPanel, BorderLayout.NORTH);

        // Summary cards
        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 15, 15));

        incomeLabel = new JLabel("₹ 0.00");
        expenseLabel = new JLabel("₹ 0.00");
        balanceLabel = new JLabel("₹ 0.00");

        cardsPanel.add(createCard("Total Income", incomeLabel));
        cardsPanel.add(createCard("Total Expenses", expenseLabel));
        cardsPanel.add(createCard("Available Balance", balanceLabel));

        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        centerPanel.add(cardsPanel, BorderLayout.NORTH);

        // Transaction table
        String[] columns = {
                "Type", "Category", "Amount", "Description"
        };

        tableModel = new DefaultTableModel(columns, 0);

        JTable transactionTable = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(transactionTable);

        JPanel tablePanel = new JPanel(new BorderLayout(10, 10));

        JLabel tableHeading = new JLabel("Transaction History");
        tableHeading.setFont(new Font("Arial", Font.BOLD, 18));

        tablePanel.add(tableHeading, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(tablePanel, BorderLayout.CENTER);

        frame.add(centerPanel, BorderLayout.CENTER);

        // Add transaction button
        // Transaction buttons
        JButton addButton = new JButton("Add Transaction");
        JButton editButton = new JButton("Edit Transaction");
        JButton deleteButton = new JButton("Delete Transaction");

        addButton.addActionListener(e -> addTransaction(frame));

        editButton.addActionListener(e -> editTransaction(frame, transactionTable));

        deleteButton.addActionListener(e -> deleteTransaction(frame, transactionTable));

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        bottomPanel.add(addButton);
        bottomPanel.add(editButton);
        bottomPanel.add(deleteButton);

        frame.add(bottomPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    private static JPanel createCard(String title, JLabel value) {

        JPanel panel = new JPanel(new GridLayout(2, 1, 5, 5));

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        value.setFont(new Font("Arial", Font.BOLD, 24));

        panel.add(titleLabel);
        panel.add(value);

        return panel;
    }

    private static void addTransaction(JFrame frame) {

        String[] types = { "INCOME", "EXPENSE" };

        JComboBox<String> typeBox = new JComboBox<>(types);

        JTextField categoryField = new JTextField();
        JTextField amountField = new JTextField();
        JTextField descriptionField = new JTextField();

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));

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
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String type = (String) typeBox.getSelectedItem();
            String category = categoryField.getText().trim();
            String description = descriptionField.getText().trim();

            if (category.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Enter a category.");
                return;
            }

            double amount = Double.parseDouble(amountField.getText());

            if (!Double.isFinite(amount) || amount <= 0) {
                JOptionPane.showMessageDialog(frame, "Enter a valid positive amount.");
                return;
            }

            tableModel.addRow(new Object[] {
                    type, category, amount, description
            });

            if ("INCOME".equals(type)) {
                totalIncome += amount;
            } else {
                totalExpense += amount;
            }

            updateSummary();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    frame,
                    "Please enter a valid amount.");
        }
    }

    private static void updateSummary() {

        double balance = totalIncome - totalExpense;

        incomeLabel.setText(String.format("₹ %.2f", totalIncome));
        expenseLabel.setText(String.format("₹ %.2f", totalExpense));
        balanceLabel.setText(String.format("₹ %.2f", balance));
    }

    private static void editTransaction(JFrame frame, JTable transactionTable) {

        int selectedRow = transactionTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a transaction first.");
            return;
        }

        String type = tableModel.getValueAt(selectedRow, 0).toString();
        String category = tableModel.getValueAt(selectedRow, 1).toString();
        String amount = tableModel.getValueAt(selectedRow, 2).toString();
        String description = tableModel.getValueAt(selectedRow, 3).toString();

        JComboBox<String> typeBox = new JComboBox<>(new String[] { "INCOME", "EXPENSE" });

        typeBox.setSelectedItem(type);

        JTextField categoryField = new JTextField(category);
        JTextField amountField = new JTextField(amount);
        JTextField descriptionField = new JTextField(description);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));

        form.add(new JLabel("Type:"));
        form.add(typeBox);

        form.add(new JLabel("Category:"));
        form.add(categoryField);

        form.add(new JLabel("Amount:"));
        form.add(amountField);

        form.add(new JLabel("Description:"));
        form.add(descriptionField);

        int result = JOptionPane.showConfirmDialog(
                frame, form, "Edit Transaction",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String newType = typeBox.getSelectedItem().toString();
            String newCategory = categoryField.getText().trim();
            String newDescription = descriptionField.getText().trim();

            if (newCategory.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Enter a category.");
                return;
            }

            double newAmount = Double.parseDouble(amountField.getText());

            if (!Double.isFinite(newAmount) || newAmount <= 0) {
                JOptionPane.showMessageDialog(frame, "Enter a valid positive amount.");
                return;
            }

            tableModel.setValueAt(newType, selectedRow, 0);
            tableModel.setValueAt(newCategory, selectedRow, 1);
            tableModel.setValueAt(newAmount, selectedRow, 2);
            tableModel.setValueAt(newDescription, selectedRow, 3);

            recalculateSummary();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(frame, "Enter a valid amount.");
        }
    }

    private static void deleteTransaction(JFrame frame, JTable transactionTable) {

        int selectedRow = transactionTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a transaction first.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                frame,
                "Are you sure you want to delete this transaction?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {

            tableModel.removeRow(selectedRow);

            recalculateSummary();
        }
    }

    private static void recalculateSummary() {

        totalIncome = 0;
        totalExpense = 0;

        for (int i = 0; i < tableModel.getRowCount(); i++) {

            String type = tableModel.getValueAt(i, 0).toString();

            double amount = Double.parseDouble(
                    tableModel.getValueAt(i, 2).toString());

            if (type.equals("INCOME")) {
                totalIncome += amount;
            } else {
                totalExpense += amount;
            }
        }

        updateSummary();
    }
}
