package com.finance.model;

import java.time.LocalDate;

/**
 * Клас "Витрата", що наслідує "Транзакцію".
 * Представляє списання коштів та має додаткове поле "категорія".
 */
public class Expense extends Transaction {

    // Додаткове поле, специфічне для витрат
    private String category;

    // --- Конструктори (з перезавантаженням) ---

    /**
     * Основний конструктор.
     *
     * @param amount      Сума витрати
     * @param date        Дата витрати
     * @param description Опис витрати
     * @param category    Категорія (напр., "Їжа", "Транспорт")
     */
    public Expense(double amount, LocalDate date, String description, String category) {
        // Виклик конструктора базового класу
        super(amount, date, description);
        this.category = category;
    }

    /**
     * Перезавантажений конструктор.
     * Дозволяє створити витрату з поточною датою за замовчуванням.
     *
     * @param amount      Сума витрати
     * @param description Опис витрати
     * @param category    Категорія
     */
    public Expense(double amount, String description, String category) {
        // Використання "this" для виклику іншого конструктора цього ж класу
        this(amount, LocalDate.now(), description, category);
    }

    // --- Властивості (Getter/Setter) для категорії ---

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    // --- Реалізація абстрактного методу ---

    @Override
    public String getType() {
        return "Витрата";
    }

    // --- Перевизначення методу toString ---

    /**
     * Перевизначаємо toString, щоб додати інформацію про категорію.
     */
    @Override
    public String toString() {
        // Використовуємо super.toString() для отримання базової інформації
        return super.toString() + ", Категорія: " + category;
    }
}
