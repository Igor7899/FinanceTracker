package com.finance.model;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Абстрактний базовий клас для всіх фінансових транзакцій.
 * Визначає спільні поля та поведінку.
 */
public abstract class Transaction {

    // Поля
    public String id;
    protected double amount;
    protected LocalDate date;
    protected String description;

    /**
     * Конструктор для ініціалізації спільних полів.
     * ID генерується автоматично.
     *
     * @param amount      Сума транзакції (завжди додатна)
     * @param date        Дата транзакції
     * @param description Опис
     */
    public Transaction(double amount, LocalDate date, String description) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сума має бути додатною.");
        }
        this.id = UUID.randomUUID().toString(); // Унікальний ID для кожної транзакції
        this.amount = amount;
        this.date = date;
        this.description = description;
    }

    // Властивості (Getters & Setters)

    public String getId() {
        return id;
    }

    // ID не має сеттера, оскільки він незмінний після створення

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сума має бути додатною.");
        }
        this.amount = amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Абстрактний метод, який змушує дочірні класи
     * реалізувати логіку визначення свого типу.
     *
     * @return Рядок, що описує тип транзакції ("Дохід" або "Витрата")
     */
    public abstract String getType();

    /**
     * Перевизначений метод для представлення об'єкта у вигляді рядка.
     * Корисно для логування або простого виводу.
     */
    @Override
    public String toString() {
        return String.format("ID: %s, Дата: %s, Сума: %.2f, Опис: %s",
                id.substring(0, 8), date, amount, description);
    }
}
