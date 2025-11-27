package com.finance.logic;

import com.finance.model.Expense;
import com.finance.model.Transaction;
import com.finance.service.CsvDataStorage;
import com.finance.service.DataStorage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Основний клас для управління фінансами ("Модель" в термінах MVC).
 * Зберігає список транзакцій та виконує всю бізнес-логіку.
 */
public class FinanceManager {

    private List<Transaction> transactions;
    private DataStorage storageStrategy; // Посилання на інтерфейс

    /**
     * Конструктор.
     * Ініціалізує список та встановлює стратегію збереження за замовчуванням.
     */
    public FinanceManager() {
        this.transactions = new ArrayList<>();
        // За замовчуванням використовуємо CSV.
        // Ми можемо легко це змінити, просто передавши інший об'єкт,
        // що реалізує DataStorage (напр., new JsonDataStorage()).
        this.storageStrategy = new CsvDataStorage();
    }

    // --- Методи управління транзакціями ---

    public void addTransaction(Transaction t) {
        this.transactions.add(t);
    }

    public void removeTransaction(Transaction t) {
        this.transactions.remove(t);
    }

    // Тут можна додати метод updateTransaction(String id, Transaction newData)

    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions); // Повертаємо копію, щоб запобігти змінам ззовні
    }

    // --- Методи розрахунків ---

    public double getTotalIncome() {
        return transactions.stream()
                .filter(t -> t instanceof com.finance.model.Income)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getTotalExpense() {
        return transactions.stream()
                .filter(t -> t instanceof Expense)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getBalance() {
        return getTotalIncome() - getTotalExpense();
    }

    /**
     * Розраховує суми витрат по кожній категорії.
     *
     * @return Map, де ключ - назва категорії, а значення - загальна сума.
     */
    public Map<String, Double> getExpenseByCategory() {
        return transactions.stream()
                .filter(t -> t instanceof Expense)
                .map(t -> (Expense) t)
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.summingDouble(Expense::getAmount)
                ));
    }

    // --- Методи збереження/завантаження ---

    /**
     * Дозволяє змінити стратегію збереження (напр., з CSV на JSON).
     */
    public void setStorageStrategy(DataStorage storageStrategy) {
        this.storageStrategy = storageStrategy;
    }

    public void saveData(String filePath) throws Exception {
        storageStrategy.saveData(transactions, filePath);
    }

    public void loadData(String filePath) throws Exception {
        // Очищуємо поточний список перед завантаженням
        this.transactions.clear();
        this.transactions.addAll(storageStrategy.loadData(filePath));
    }
}
