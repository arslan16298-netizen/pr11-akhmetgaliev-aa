package ru.edu.pr08;

/** Разбор одной строки CSV в ClientRecord (R2). Проверка значений – задача ClientValidator. */
public class ClientParser {

    private static final int FIELDS = 3;

    /**
     * Возвращает запись или null для пустой строки и строки-комментария (это не запись и не ошибка).
     * Кидает IllegalArgumentException с номером строки, если полей не 3 или у значения есть пробелы по краям.
     */
    public ClientRecord parse(String line, int lineNumber) {
        if (line == null || line.isBlank() || line.startsWith("#")) {
            return null;
        }
        String[] fields = line.split(";", -1);
        if (fields.length != FIELDS) {
            throw new IllegalArgumentException(
                    "строка " + lineNumber + ": ожидается 3 поля, получено " + fields.length);
        }
        for (String field : fields) {
            if (!field.equals(field.strip())) {
                throw new IllegalArgumentException(
                        "строка " + lineNumber + ": пробелы вокруг значения не допускаются");
            }
        }
        return new ClientRecord(fields[0], fields[1], fields[2]);
    }
}
