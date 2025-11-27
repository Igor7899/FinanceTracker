package com.finance.model;

import java.time.LocalDate;

/**
 * Клас "Дохід", що наслідує "Транзакцію".
 * Представляє надходження коштів.
 */
public class Income extends Transaction {

    // --- Конструктори (з перезавантаженням) ---

    /**
     * Основний конструктор.
     *
     * @param amount      Сума доходу
     * @param date        Дата доходу
     * @param description Джерело або опис доходу
     */
    public Income(double amount, LocalDate date, String description) {
        // Виклик конструктора базового (абстрактного) класу
        super(amount, date, description);
    }

    /**
     * Перезавантажений конструктор.
     * Дозволяє створити дохід з поточною датою за замовчуванням.
     *
     * @param amount      Сума доходу
     * @param description Джерело або опис доходу
     */
    public Income(double amount, String description) {
        // Використання "this" для виклику іншого конструктора цього ж класу
        this(amount, LocalDate.now(), description);
    }

    // --- Реалізація абстрактного методу ---

    /**
     * Реалізує абстрактний метод getType з базового класу.
     *
     * @return "Дохід"
     */
    @Override
    public String getType() {
        return "Дохід";
    }
}
