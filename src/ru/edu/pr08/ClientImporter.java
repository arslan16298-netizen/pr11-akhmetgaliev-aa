package ru.edu.pr08;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Координатор импорта: читает файл, делегирует разбор и проверку, собирает ImportResult. */
public class ClientImporter {

    private final ClientParser parser = new ClientParser();
    private final ClientValidator validator = new ClientValidator();
    /** Принятые клиенты по ИНН; очищается в начале каждого импорта. */
    private final Map<String, ClientRecord> clients = new LinkedHashMap<>();

    /**
     * Импортирует файл. Ошибка открытия файла прерывает импорт (R7, IOException);
     * ошибка одной строки только записывается и импорт идёт дальше (R5, R6).
     * Дубликат ИНН отклоняется (R8).
     */
    public ImportResult importFromFile(Path path) throws IOException {
        if (!Files.exists(path)) {
            throw new IOException("Файл не найден: " + path);
        }
        clients.clear();
        int accepted = 0;
        List<String> errors = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            br.readLine(); // R1: первая строка – заголовок, пропускаем
            int lineNumber = 1;
            String line;
            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (line.isBlank() || line.startsWith("#")) {
                    continue; // пустые строки и комментарии – не записи
                }
                try { // R6: try/catch внутри цикла
                    ClientRecord record = parser.parse(line, lineNumber);
                    validator.validate(record, lineNumber);
                    if (clients.containsKey(record.inn())) { // R8: дубликат отклоняется
                        throw new IllegalArgumentException(
                                "строка " + lineNumber + ": дубликат ИНН " + record.inn());
                    }
                    clients.put(record.inn(), record);
                    accepted++;
                } catch (IllegalArgumentException e) {
                    errors.add(e.getMessage()); // R5: «строка N: причина»
                }
            }
        }
        return new ImportResult(accepted, errors.size(), errors);
    }

    /** Копия принятых записей последнего импорта. */
    public Map<String, ClientRecord> getClients() {
        return new LinkedHashMap<>(clients);
    }
}
