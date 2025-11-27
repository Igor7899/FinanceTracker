package com.finance;

import com.finance.logic.FinanceManager;
import com.finance.model.Expense;
import com.finance.model.Income;
import com.finance.model.Transaction;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

/**
 * Головний клас програми.
 * Відповідає за створення та відображення графічного інтерфейсу (GUI) на JavaFX.
 */
public class FinanceTrackerApp extends Application {

    // --- Поля класу ---
    private FinanceManager manager; // Наша бізнес-логіка
    private Stage primaryStage;

    // --- Компоненти GUI ---
    private TableView<Transaction> transactionTable;
    private PieChart expensePieChart;
    private Label balanceLabel;
    private Label incomeLabel;
    private Label expenseLabel;

    private TextField amountField;
    private TextField descriptionField;
    private TextField categoryField;
    private DatePicker datePicker;
    private ToggleGroup typeToggleGroup;
    private RadioButton incomeRadio;
    private RadioButton expenseRadio;
    private Button removeButton; // Оголошуємо кнопку глобально для ID

    private static final String DEFAULT_FILE = "finance_data.csv";

    /**
     * Головний метод, точка входу в програму.
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Основний метод JavaFX, викликається при старті програми.
     *
     * @param primaryStage Головна "сцена" (вікно)
     */
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.manager = new FinanceManager(); // Ініціалізуємо логіку

        primaryStage.setTitle("Облік особистих фінансів");

        // --- Створення головного макету ---
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // --- Верхня частина: Меню ---
        root.setTop(createMenuBar());

        // --- Ліва частина: Форма додавання ---
        VBox addFormPane = createAddForm();
        addFormPane.setId("addFormPane"); // Додаємо ID для CSS
        root.setLeft(addFormPane);

        // --- Центральна частина: Таблиця транзакцій ---
        root.setCenter(createTransactionTable());

        // --- Права частина: Статистика (Баланс та Діаграма) ---
        VBox statisticsPane = createStatisticsPane();
        statisticsPane.setId("statisticsPane"); // Додаємо ID для CSS
        root.setRight(statisticsPane);

        // --- Налаштування сцени ---
        Scene scene = new Scene(root, 1200, 700);
        // Завантажуємо CSS
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.show();

        // --- Завантажуємо дані при старті ---
        loadData(new File(DEFAULT_FILE));
        updateUI(); // Оновлюємо GUI після завантаження
    }

    // ========== Методи створення компонентів GUI ==========

    /**
     * Створює верхнє меню (Файл -> Зберегти/Завантажити)
     */
    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();
        Menu fileMenu = new Menu("Файл");

        MenuItem saveItem = new MenuItem("Зберегти як...");
        saveItem.setOnAction(e -> handleSaveAs());

        MenuItem loadItem = new MenuItem("Завантажити з...");
        loadItem.setOnAction(e -> handleLoad());

        MenuItem saveDefaultItem = new MenuItem("Зберегти (у " + DEFAULT_FILE + ")");
        saveDefaultItem.setOnAction(e -> saveData(new File(DEFAULT_FILE)));

        fileMenu.getItems().addAll(saveDefaultItem, loadItem, new SeparatorMenuItem(), saveItem);
        menuBar.getMenus().add(fileMenu);
        return menuBar;
    }

    /**
     * Створює ліву панель з формою для додавання нової транзакції.
     */
    private VBox createAddForm() {
        VBox formBox = new VBox(10);
        formBox.setPadding(new Insets(10));
        formBox.setPrefWidth(250);
        // formBox.setStyle("-fx-border-color: lightgray; -fx-border-width: 1; -fx-border-radius: 5;"); // Видаляємо, бо є CSS

        Label titleLabel = new Label("Додати транзакцію");
        titleLabel.getStyleClass().add("title-label"); // Додаємо стиль через клас

        // Тип транзакції (Дохід/Витрата)
        typeToggleGroup = new ToggleGroup();
        incomeRadio = new RadioButton("Дохід");
        incomeRadio.setToggleGroup(typeToggleGroup);
        incomeRadio.setSelected(true);
        expenseRadio = new RadioButton("Витрата");
        expenseRadio.setToggleGroup(typeToggleGroup);
        HBox typeBox = new HBox(10, incomeRadio, expenseRadio);

        // Поля вводу
        amountField = new TextField();
        amountField.setPromptText("Сума (напр., 150.50)");
        descriptionField = new TextField();
        descriptionField.setPromptText("Опис (напр., 'Зарплата')");
        categoryField = new TextField();
        categoryField.setPromptText("Категорія (тільки для витрат)");
        datePicker = new DatePicker(LocalDate.now());

        // Кнопка додавання
        Button addButton = new Button("Додати");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setOnAction(e -> handleAddTransaction());

        // Кнопка видалення
        removeButton = new Button("Видалити обране"); // Ініціалізуємо глобальну змінну
        removeButton.setId("removeButton"); // Додаємо ID для CSS
        removeButton.setMaxWidth(Double.MAX_VALUE);
        removeButton.setOnAction(e -> handleRemoveTransaction());

        // Вмикаємо/вимикаємо поле "Категорія"
        categoryField.disableProperty().bind(incomeRadio.selectedProperty());

        formBox.getChildren().addAll(
                titleLabel, typeBox, datePicker,
                amountField, descriptionField, categoryField,
                addButton, removeButton
        );
        return formBox;
    }

    /**
     * Створює центральну таблицю для відображення всіх транзакцій.
     */
    private TableView<Transaction> createTransactionTable() {
        transactionTable = new TableView<>();
        transactionTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Налаштування колонок
        TableColumn<Transaction, String> typeCol = new TableColumn<>("Тип");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type")); // Викликає t.getType()

        TableColumn<Transaction, LocalDate> dateCol = new TableColumn<>("Дата");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<Transaction, String> descCol = new TableColumn<>("Опис");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));

        TableColumn<Transaction, Double> amountCol = new TableColumn<>("Сума");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        // Форматування суми
        amountCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setTextFill(javafx.scene.paint.Color.BLACK); // Скидання кольору
                } else {
                    // Використовуємо PropertyValueFactory("type"), щоб отримати тип
                    Transaction rowItem = getTableRow().getItem();
                    if (rowItem != null && "Дохід".equals(rowItem.getType())) { // Перевірка на null
                        setText(String.format("+%.2f грн", item));
                        setTextFill(javafx.scene.paint.Color.GREEN);
                    } else {
                        setText(String.format("-%.2f грн", item));
                        setTextFill(javafx.scene.paint.Color.RED);
                    }
                }
            }
        });

        TableColumn<Transaction, String> categoryCol = new TableColumn<>("Категорія");
        categoryCol.setCellValueFactory(cellData -> {
            // Категорія є тільки у Витрат (Expense)
            if (cellData.getValue() instanceof Expense) {
                return new javafx.beans.property.SimpleStringProperty(((Expense) cellData.getValue()).getCategory());
            }
            return new javafx.beans.property.SimpleStringProperty("N/A");
        });

        transactionTable.getColumns().addAll(typeCol, dateCol, descCol, amountCol, categoryCol);
        // Сортування за датою за замовчуванням
        dateCol.setSortType(TableColumn.SortType.DESCENDING);
        transactionTable.getSortOrder().add(dateCol);

        return transactionTable;
    }

    /**
     * Створює праву панель зі статистикою (баланс, доходи, витрати, діаграма).
     */
    private VBox createStatisticsPane() {
        VBox statsBox = new VBox(15);
        statsBox.setPadding(new Insets(10));
        statsBox.setPrefWidth(350);
        statsBox.setAlignment(Pos.TOP_CENTER);

        // --- Панель балансу ---
        VBox balancePane = new VBox(5);
        balancePane.setAlignment(Pos.CENTER);
        balancePane.setId("balancePane"); // Додаємо ID для CSS

        Label balanceTitle = new Label("Загальний баланс:");
        balanceTitle.setId("balanceTitle"); // Додаємо ID для CSS

        balanceLabel = new Label("0.00 грн");
        balanceLabel.setId("balanceLabel"); // Додаємо ID для CSS

        incomeLabel = new Label("Доходи: 0.00 грн");
        incomeLabel.setId("incomeLabel"); // Додаємо ID для CSS

        expenseLabel = new Label("Витрати: 0.00 грн");
        expenseLabel.setId("expenseLabel"); // Додаємо ID для CSS

        balancePane.getChildren().addAll(balanceTitle, balanceLabel, incomeLabel, expenseLabel);

        // --- Діаграма ---
        Label chartTitle = new Label("Структура витрат");
        chartTitle.getStyleClass().add("title-label"); // Додаємо стиль через клас

        expensePieChart = new PieChart();
        expensePieChart.setTitle("Витрати за категоріями");
        expensePieChart.setLegendVisible(true);

        statsBox.getChildren().addAll(balancePane, chartTitle, expensePieChart);
        return statsBox;
    }

    // ========== Обробники подій (Event Handlers) ==========

    /**
     * Обробляє натискання кнопки "Додати".
     * Зчитує дані з форми, створює об'єкт та додає його в менеджер.
     */
    private void handleAddTransaction() {
        try {
            double amount = Double.parseDouble(amountField.getText().replace(',', '.'));
            String description = descriptionField.getText();
            LocalDate date = datePicker.getValue();

            if (description.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Помилка вводу", "Опис не може бути порожнім.");
                return;
            }

            Transaction newTransaction;
            if (expenseRadio.isSelected()) {
                String category = categoryField.getText();
                if (category.isEmpty()) {
                    showAlert(Alert.AlertType.ERROR, "Помилка вводу", "Категорія не може бути порожньою для витрати.");
                    return;
                }
                newTransaction = new Expense(amount, date, description, category);
            } else {
                newTransaction = new Income(amount, date, description);
            }

            manager.addTransaction(newTransaction);
            clearForm();
            updateUI();

            // Автозбереження
            saveData(new File(DEFAULT_FILE));

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Помилка вводу", "Будь ласка, введіть коректну суму (напр., 150.50).");
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, "Помилка вводу", e.getMessage());
        }
    }

    /**
     * Обробляє видалення обраної транзакції
     */
    private void handleRemoveTransaction() {
        Transaction selectedTransaction = transactionTable.getSelectionModel().getSelectedItem();
        if (selectedTransaction == null) {
            showAlert(Alert.AlertType.INFORMATION, "Нічого не обрано", "Будь ласка, оберіть транзакцію в таблиці для видалення.");
            return;
        }

        // Діалог підтвердження
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Підтвердження видалення");
        confirmAlert.setHeaderText("Ви впевнені, що хочете видалити цю транзакцію?");
        confirmAlert.setContentText(selectedTransaction.toString());

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            manager.removeTransaction(selectedTransaction);
            updateUI();
            saveData(new File(DEFAULT_FILE)); // Автозбереження
        }
    }


    /**
     * Обробляє збереження даних у вибраний файл.
     */
    private void handleSaveAs() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Зберегти дані як...");
        fileChooser.setInitialFileName(DEFAULT_FILE);
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Файли (*.csv)", "*.csv")
        );
        File file = fileChooser.showSaveDialog(primaryStage);
        if (file != null) {
            saveData(file);
        }
    }

    /**
     * Обробляє завантаження даних з вибраного файлу.
     */
    private void handleLoad() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Завантажити дані з...");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Файли (*.csv)", "*.csv")
        );
        File file = fileChooser.showOpenDialog(primaryStage);
        if (file != null) {
            loadData(file);
            updateUI();
        }
    }

    // ========== Допоміжні методи ==========

    /**
     * Оновлює всі компоненти GUI (таблицю, баланс, діаграму)
     * на основі поточних даних з FinanceManager.
     */
    private void updateUI() {
        // Оновлення таблиці
        transactionTable.setItems(FXCollections.observableArrayList(manager.getTransactions()));
        transactionTable.sort(); // Оновити сортування

        // Оновлення статистики
        double totalIncome = manager.getTotalIncome();
        double totalExpense = manager.getTotalExpense();
        double balance = manager.getBalance();

        incomeLabel.setText(String.format("Доходи: +%.2f грн", totalIncome));
        expenseLabel.setText(String.format("Витрати: -%.2f грн", totalExpense));
        balanceLabel.setText(String.format("%.2f грн", balance));

        if (balance < 0) {
            balanceLabel.setTextFill(javafx.scene.paint.Color.RED);
        } else {
            balanceLabel.setTextFill(javafx.scene.paint.Color.GREEN);
        }

        // Оновлення діаграми
        Map<String, Double> categoryData = manager.getExpenseByCategory();
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();

        if (categoryData.isEmpty()) {
            expensePieChart.setData(FXCollections.observableArrayList(new PieChart.Data("Немає витрат", 1)));
            expensePieChart.setTitle("Немає даних про витрати");
            expensePieChart.getData().get(0).getNode().setStyle("-fx-pie-color: #cccccc;"); // Стиль для "Немає витрат"
        } else {
            for (Map.Entry<String, Double> entry : categoryData.entrySet()) {
                pieChartData.add(new PieChart.Data(
                        String.format("%s (%.2f)", entry.getKey(), entry.getValue()),
                        entry.getValue()
                ));
            }
            expensePieChart.setData(pieChartData);
            expensePieChart.setTitle("Витрати за категоріями");
        }
    }

    /**
     * Очищує поля форми вводу.
     */
    private void clearForm() {
        amountField.clear();
        descriptionField.clear();
        categoryField.clear();
        datePicker.setValue(LocalDate.now());
        incomeRadio.setSelected(true);
    }

    /**
     * Логіка збереження даних у файл.
     */
    private void saveData(File file) {
        try {
            manager.saveData(file.getAbsolutePath());
            showAlert(Alert.AlertType.INFORMATION, "Збереження", "Дані успішно збережено у " + file.getName());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Помилка збереження", "Не вдалося зберегти дані: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Логіка завантаження даних з файлу.
     */
    private void loadData(File file) {
        if (!file.exists()) {
            // showAlert(Alert.AlertType.INFORMATION, "Завантаження", "Файл " + file.getName() + " не знайдено. Буде створено новий при збереженні.");
            return; // Просто повертаємося, якщо файл не знайдено, без спливаючого вікна
        }
        try {
            manager.loadData(file.getAbsolutePath());
            // showAlert(Alert.AlertType.INFORMATION, "Завантаження", "Дані успішно завантажено з " + file.getName());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Помилка завантаження", "Не вдалося завантажити дані: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Утиліта для показу спливаючих вікон.
     */
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

