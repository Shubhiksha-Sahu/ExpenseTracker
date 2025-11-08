package expense;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;

public class ExpenseTrackerApp extends JFrame {
    private JTextField dateField, itemField, amountField, categoryField;
    private DefaultListModel<String> listModel;
    private JList<String> expenseList;
    private ArrayList<Expense> expenses = new ArrayList<>();
    private File file = new File("expenses.txt");

    public ExpenseTrackerApp() {
        setTitle("Personal Expense Tracker");
        setSize(600, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ---- Input Panel ----
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add Expense"));

        inputPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        dateField = new JTextField();
        inputPanel.add(dateField);

        inputPanel.add(new JLabel("Item:"));
        itemField = new JTextField();
        inputPanel.add(itemField);

        inputPanel.add(new JLabel("Amount:"));
        amountField = new JTextField();
        inputPanel.add(amountField);

        inputPanel.add(new JLabel("Category:"));
        categoryField = new JTextField();
        inputPanel.add(categoryField);

        JButton addButton = new JButton("Add Expense");
        JButton deleteButton = new JButton("Delete Selected");
        JButton reportButton = new JButton("Show Report");

        inputPanel.add(addButton);
        inputPanel.add(deleteButton);

        add(inputPanel, BorderLayout.NORTH);

        // ---- Expense List ----
        listModel = new DefaultListModel<>();
        expenseList = new JList<>(listModel);
        add(new JScrollPane(expenseList), BorderLayout.CENTER);

        // ---- Bottom Report Button ----
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(reportButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // ---- Load existing data ----
        loadExpenses();
        refreshExpenseList();

        // ---- Button Actions ----
        addButton.addActionListener(e -> addExpense());
        deleteButton.addActionListener(e -> deleteSelectedExpense());
        reportButton.addActionListener(e -> showReport());
    }

    private void addExpense() {
        try {
            String date = dateField.getText().trim();
            String item = itemField.getText().trim();
            double amount = Double.parseDouble(amountField.getText().trim());
            String category = categoryField.getText().trim();

            Expense exp = new Expense(date, item, amount, category);
            expenses.add(exp);
            saveExpensesToFile();

            JOptionPane.showMessageDialog(this, "Expense Added Successfully!");
            clearFields();
            refreshExpenseList();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: Please enter valid data!");
        }
    }

    private void deleteSelectedExpense() {
        int selectedIndex = expenseList.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this, "Please select an expense to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Delete this expense?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            expenses.remove(selectedIndex);
            saveExpensesToFile();
            refreshExpenseList();
            JOptionPane.showMessageDialog(this, "Expense Deleted!");
        }
    }

    private void showReport() {
        StringBuilder sb = new StringBuilder();
        double total = 0;

        sb.append("------ Expense Report ------\n");
        for (Expense exp : expenses) {
            sb.append(exp.displayString()).append("\n");
            total += exp.getAmount();
        }
        sb.append("\nTotal: Rs. ").append(total);

        JTextArea reportArea = new JTextArea(sb.toString());
        reportArea.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(reportArea), "Expense Report", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearFields() {
        dateField.setText("");
        itemField.setText("");
        amountField.setText("");
        categoryField.setText("");
    }

    private void refreshExpenseList() {
        listModel.clear();
        for (Expense exp : expenses) {
            listModel.addElement(exp.displayString());
        }
    }

    private void loadExpenses() {
        expenses.clear();
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                Expense exp = Expense.fromString(line);
                if (exp != null) expenses.add(exp);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading expenses!");
        }
    }

    private void saveExpensesToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (Expense exp : expenses) {
                bw.write(exp.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving to file!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ExpenseTrackerApp().setVisible(true));
    }
}





// cd src
// javac expense/*.java
// java expense.ExpenseTrackerApp
