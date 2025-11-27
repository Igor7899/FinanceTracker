/**
 * Модуль com.finance.
 * Цей файл ПОВИНЕН знаходитись у src/main/java/
 * (НЕ всередині папки com/finance)
 */
module com.finance {
    // 1. Вказуємо, які модулі JavaFX нам потрібні
    requires javafx.controls;
    requires javafx.base;
    requires javafx.graphics;
    requires javafx.fxml; // Додаємо цей модуль, якщо плануємо використовувати FXML або CSS з модуля

    // 2. Відкриваємо наш пакет моделі для модуля javafx.base.
    // Це КРИТИЧНО необхідно для роботи TableView та PropertyValueFactory,
    // які використовують рефлексію для доступу до полів (getters)
    // у класах Transaction, Income, та Expense.
    opens com.finance.model to javafx.base;

    // 3. Відкриваємо пакет com.finance для javafx.fxml.
    // Це потрібно для завантаження ресурсів (як FXML або CSS) з цього пакету.
    opens com.finance to javafx.fxml; // <-- ДОДАНО АБО ЗМІНЕНО ЦЕЙ РЯДОК

    // 4. Експортуємо наш головний пакет (де знаходиться FinanceTrackerApp).
    // Це дозволяє модулю javafx.graphics знайти та запустити
    // наш клас, що наслідує Application.
    exports com.finance;
}