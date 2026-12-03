package ru.edu.pr08;

/** Проверка инвариантов клиента: ИНН (R3, вариант 2 – код региона) и email (R4). */
public class ClientValidator {

    /** Бросает IllegalArgumentException с номером строки и причиной. */
    public void validate(ClientRecord r, int lineNumber) {
        validateInn(r.inn(), lineNumber);
        validateName(r.name(), lineNumber);
        validateEmail(r.email(), lineNumber);
    }

    private void validateInn(String inn, int lineNumber) {
        if (inn == null || inn.isEmpty()) {
            throw fail(lineNumber, "ИНН должен содержать 10 или 12 цифр");
        }
        for (int i = 0; i < inn.length(); i++) {
            char c = inn.charAt(i);
            if (c < '0' || c > '9') {
                throw fail(lineNumber, "ИНН должен содержать только цифры");
            }
        }
        if (inn.length() != 10 && inn.length() != 12) {
            throw fail(lineNumber, "ИНН должен содержать 10 или 12 цифр");
        }
        // Вариант 2, часть А: первые две цифры – код региона от 01 до 99
        int region = addInnRegion(inn);
        if (region < 1 || region > 99) {
            throw fail(lineNumber, "ИНН: код региона должен быть от 01 до 99");
        }
    }

    private void validateName(String name, int lineNumber) {
        if (name == null || name.isBlank()) {
            throw fail(lineNumber, "наименование не должно быть пустым");
        }
    }

    private void validateEmail(String email, int lineNumber) {
        if (email == null || email.isEmpty()) {
            throw fail(lineNumber, "email должен содержать @");
        }
        int first = email.indexOf('@');
        if (first < 0) {
            throw fail(lineNumber, "email должен содержать @");
        }
        if (email.indexOf('@', first + 1) >= 0) {
            throw fail(lineNumber, "email должен содержать ровно один @");
        }
        if (first == 0) {
            throw fail(lineNumber, "email: пустая левая часть");
        }
        if (first == email.length() - 1) {
            throw fail(lineNumber, "email: пустая правая часть");
        }
    }

    private IllegalArgumentException fail(int lineNumber, String reason) {
        return new IllegalArgumentException("строка " + lineNumber + ": " + reason);
    }

    /**
     * Вариант 2, часть Б: код региона – первые две цифры ИНН (например, "7701234567" -> 77).
     * Возвращает -1, если ИНН некорректен (null, не из 10 или 12 цифр).
     */
    public static int addInnRegion(String inn) {
        if (inn == null || (inn.length() != 10 && inn.length() != 12)) {
            return -1;
        }
        for (int i = 0; i < inn.length(); i++) {
            char c = inn.charAt(i);
            if (c < '0' || c > '9') {
                return -1;
            }
        }
        return (inn.charAt(0) - '0') * 10 + (inn.charAt(1) - '0');
    }
}
