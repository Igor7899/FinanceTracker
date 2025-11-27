package com.finance.service;

import com.finance.model.Expense;
import com.finance.model.Income;
import com.finance.model.Transaction;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale; // Імпортуємо Locale

/**
 * Реалізація інтерфейсу DataStorage для роботи з CSV файлами.
 *
 * Формат CSV:
 * Тип,ID,Дата,Сума,Опис,Категорія (для витрат)
 */
public class CsvDataStorage implements DataStorage {

    private static final String SEPARATOR = ",";
    private static final String HEADER = "Type,ID,Date,Amount,Description,Category";

    @Override
    public void saveData(List<Transaction> transactions, String filePath) throws Exception {
        // Використання try-with-resources для автоматичного закриття файлу
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(HEADER);
            writer.newLine();

            for (Transaction t : transactions) {
                writer.write(transactionToCsv(t));
                writer.newLine();
            }
        }
    }

    @Override
    public List<Transaction> loadData(String filePath) throws Exception {
        List<Transaction> transactions = new ArrayList<>();
        // Використання try-with-resources для автоматичного закриття файлу
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // Пропускаємо заголовок

            // Читаємо файл рядок за рядком
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) { // Пропускаємо порожні рядки
                    continue;
                }
                Transaction t = csvToTransaction(line);
                if (t != null) {
                    transactions.add(t);
                }
            }
        }
        return transactions;
    }

    // --- Допоміжні методи ---

    /**
     * Конвертує об'єкт Транзакції в рядок CSV.
     */
    private String transactionToCsv(Transaction t) {
        StringBuilder sb = new StringBuilder();
        sb.append(t.getType()).append(SEPARATOR);
        sb.append(t.getId()).append(SEPARATOR);
        sb.append(t.getDate().toString()).append(SEPARATOR);

        // --- ВИПРАВЛЕННЯ ТУТ ---
        // Ми примусово використовуємо Locale.US, щоб десятковим роздільником
        // ЗАВЖДИ була крапка (.), а не кома (,) згідно з локаллю системи.
        sb.append(String.format(Locale.US, "%.2f", t.getAmount())).append(SEPARATOR);
        // -------------------------

        sb.append(t.getDescription()); // Опис

        // Якщо це Витрата, додаємо категорію
        if (t instanceof Expense) {
            Expense e = (Expense) t;
            sb.append(SEPARATOR).append(e.getCategory());
        }

        return sb.toString();
    }

    /**
     * Парсить рядок CSV і створює об'єкт Транзакції.
     */
    private Transaction csvToTransaction(String line) {
        try {
            String[] parts = line.split(SEPARATOR);
            String type = parts[0];
            // ID (parts[1]) ми не використовуємо при завантаженні, але він є
            LocalDate date = LocalDate.parse(parts[2]);

            // Цей код .replace(',', '.') тепер коректно обробить
            // і старі файли (де могла бути кома), і нові (де гарантовано крапка).
            double amount = Double.parseDouble(parts[3].replace(',', '.'));

            String description = parts[4];

            if ("Дохід".equals(type)) {
                Income income = new Income(amount, date, description);
                income.id = parts[1]; // Встановлюємо ID вручну
                return income;
            } else if ("Витрата".equals(type)) {
                String category = (parts.length > 5) ? parts[5] : "Без категорії"; // Перевірка на випадок, якщо категорія відсутня
                Expense expense = new Expense(amount, date, description, category);
                expense.id = parts[1]; // Встановлюємо ID вручну
                return expense;
            }
        } catch (Exception e) {
            System.err.println("Помилка парсингу рядка CSV: " + line);
            e.printStackTrace(); // Додаємо, щоб бачити повну помилку в консолі
        }
        return null;
    }
}
