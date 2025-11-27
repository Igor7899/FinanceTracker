package com.finance.service;

import com.finance.model.Transaction;

import java.util.List;

/**
 * Інтерфейс DataStorage (Сховище Даних).
 * Оголошує "контракт" для класів, які будуть
 * відповідати за збереження та завантаження даних.
 *
 * Це дозволяє легко замінити CSV на JSON, XML або базу даних,
 * не змінюючи основної логіки програми (FinanceManager).
 */
public interface DataStorage {

    /**
     * Зберігає список транзакцій у файл.
     *
     * @param transactions Список транзакцій для збереження
     * @param filePath     Шлях до файлу
     * @throws Exception Помилка під час запису файлу
     */
    void saveData(List<Transaction> transactions, String filePath) throws Exception;

    /**
     * Завантажує список транзакцій з файлу.
     *
     * @param filePath Шлях до файлу
     * @return Список завантажених транзакцій
     * @throws Exception Помилка під час читання файлу або парсингу
     */
    List<Transaction> loadData(String filePath) throws Exception;
}
