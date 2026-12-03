package ru.edu.pr08;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

/**
 * Единственная точка входа и тестовый раннер.
 * Без аргументов: unit-проверки + data/sample.csv; csv (или --csv): только data/sample.csv;
 * interactive (или --interactive): ввод клиентов или путей к файлам из System.in.
 */
public class SelfCheck {

    private static final String CSV_PATH = "data/sample.csv";
    private static final ClientParser PARSER = new ClientParser();
    private static final ClientValidator VALIDATOR = new ClientValidator();

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "all";
        if (mode.equals("interactive") || mode.equals("--interactive")) {
            interactive();
            return;
        }
        if (!mode.equals("csv") && !mode.equals("--csv")) {
            unitChecks();
        }
        dataDriven();
        System.out.println("Итого: PASS " + passed + ", FAIL " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ================= Режим 1: unit-проверки =================

    private static void unitChecks() {
        parserChecks();     // 1–3
        validatorChecks();  // 4–10
        importerChecks();   // 11–16
        resultChecks();     // 17–18
        variantPartA();
        variantPartB();
        System.out.println("Unit-проверок выполнено: " + (passed + failed));
    }

    /** Сообщение исключения парсера/валидатора или «нет исключения». */
    private static String parseError(String line, int n) {
        try {
            PARSER.parse(line, n);
            return "нет исключения";
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    private static String validateError(String inn, String name, String email) {
        try {
            VALIDATOR.validate(new ClientRecord(inn, name, email), 1);
            return "нет исключения";
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    private static void parserChecks() {
        // 1 ClientParser: корректная строка
        ClientRecord r = PARSER.parse("1234567890;Иван;ivan@mail.ru", 2);
        check("1 parse: корректная строка", r != null && r.inn().equals("1234567890") && r.name().equals("Иван")
                && r.email().equals("ivan@mail.ru"), "record=" + r);
        // 2 два поля вместо трёх
        String m2 = parseError("1234567890;Иван", 2);
        check("2 parse: 2 поля -> IAE «ожидается 3 поля»", m2.contains("ожидается 3 поля"), "получено: " + m2);
        // 3 пустая строка
        check("3 parse: пустая строка -> null (пропуск)", PARSER.parse("", 5) == null && PARSER.parse("   ", 6) == null,
                "вернулась запись");
    }

    private static void validatorChecks() {
        // 4, 5 валидные ИНН
        check("4 validate: ИНН 10 цифр", validateError("1234567890", "Иван", "a@b.ru").equals("нет исключения"), "исключение");
        check("5 validate: ИНН 12 цифр", validateError("123456789012", "Иван", "a@b.ru").equals("нет исключения"), "исключение");
        // 6 ИНН 11 цифр
        String m6 = validateError("12345678901", "Иван", "a@b.ru");
        check("6 validate: ИНН 11 цифр -> IAE", m6.contains("ИНН должен содержать 10 или 12 цифр"), "получено: " + m6);
        // 7 ИНН с буквами
        String m7 = validateError("12345abc90", "Иван", "a@b.ru");
        check("7 validate: ИНН с буквами -> IAE", m7.contains("ИНН должен содержать только цифры"), "получено: " + m7);
        // 8 email с @
        check("8 validate: email с @", validateError("1234567890", "Иван", "info@r.ru").equals("нет исключения"), "исключение");
        // 9 email без @
        String m9 = validateError("1234567890", "Иван", "info.r.ru");
        check("9 validate: email без @ -> IAE", m9.contains("email должен содержать @"), "получено: " + m9);
        // 10 пустая левая часть
        String m10 = validateError("1234567890", "Иван", "@r.ru");
        check("10 validate: пустая левая часть -> IAE", m10.contains("email: пустая левая часть"), "получено: " + m10);
    }

    private static Path temp(String... lines) throws IOException {
        Path p = Files.createTempFile("pr11-", ".csv");
        Files.write(p, Arrays.asList(lines), StandardCharsets.UTF_8);
        return p;
    }

    /** Импорт временного файла; null, если файл не удалось создать или прочитать. */
    private static ImportResult run(String... lines) {
        Path p = null;
        try {
            p = temp(lines);
            return new ClientImporter().importFromFile(p);
        } catch (IOException e) {
            return null;
        } finally {
            if (p != null) {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ignored) {
                    // временный файл не удалился – на проверку не влияет
                }
            }
        }
    }

    private static void importerChecks() {
        // 11 корректный файл из 3 строк
        ImportResult r11 = run("inn;name;email", "7701234567;Alpha;a@alpha.ru", "781234567890;Beta;b@beta.com",
                "5555555555;Gamma;g@gamma.org");
        check("11 import: 3 корректные строки", r11 != null && r11.accepted() == 3 && r11.rejected() == 0
                && r11.errors().isEmpty(), "result=" + r11);
        // 12 две плохие строки
        ImportResult r12 = run("inn;name;email", "7701234567;Alpha;a@alpha.ru", "123;Bad;b@beta.com",
                "5555555555;NoMail;wrongmail");
        check("12 import: 2 плохие строки, номера в errors", r12 != null && r12.accepted() == 1 && r12.rejected() == 2
                && r12.errors().get(0).startsWith("строка 3:") && r12.errors().get(1).startsWith("строка 4:"),
                "result=" + r12);
        // 13 несуществующий файл
        String m13;
        try {
            new ClientImporter().importFromFile(Paths.get("no-such-dir/no-such-file.csv"));
            m13 = "нет исключения";
        } catch (IOException e) {
            m13 = "IOException";
        }
        check("13 import: несуществующий файл -> IOException", m13.equals("IOException"), "получено: " + m13);
        // 14 заголовок пропускается
        ImportResult r14 = run("inn;name;email", "7701234567;Alpha;a@alpha.ru", "781234567890;Beta;b@beta.com");
        check("14 import: заголовок не считается (accepted=2)", r14 != null && r14.accepted() == 2 && r14.rejected() == 0,
                "result=" + r14);
        // 15 дубликат ИНН (вариант: отклонение)
        ImportResult r15 = run("inn;name;email", "7701234567;Alpha;a@alpha.ru", "7701234567;Alpha2;a2@alpha.ru");
        check("15 import: дубликат ИНН отклоняется (R8)", r15 != null && r15.accepted() == 1 && r15.rejected() == 1
                && r15.errors().get(0).contains("дубликат ИНН"), "result=" + r15);
        // 16 пустые строки и комментарии
        ImportResult r16 = run("inn;name;email", "", "7701234567;Alpha;a@alpha.ru", "", "# комментарий");
        check("16 import: пустые строки и # игнорируются", r16 != null && r16.accepted() == 1 && r16.rejected() == 0,
                "result=" + r16);
    }

    private static void resultChecks() {
        // 17 ImportResult: геттеры
        ImportResult r = new ImportResult(5, 2, List.of("строка 3: x", "строка 7: y"));
        check("17 ImportResult: accepted=5, rejected=2, 2 ошибки", r.accepted() == 5 && r.rejected() == 2
                && r.errors().size() == 2, "result=" + r);
        // 18 формат ошибки «строка N: причина»
        ImportResult r18 = run("inn;name;email", "7701234567;Alpha;a@alpha.ru", "123;Bad;b@beta.com");
        check("18 ImportResult: формат «строка N: причина» (R5)", r18 != null && r18.errors().size() == 1
                && r18.errors().get(0).equals("строка 3: ИНН должен содержать 10 или 12 цифр"), "result=" + r18);
    }

    // --- Вариант 2, часть А: код региона ИНН от 01 до 99 ---
    private static void variantPartA() {
        String a1 = validateError("0012345678", "Иван", "a@b.ru");
        check("A1 validate: регион 00 -> IAE", a1.contains("код региона"), "получено: " + a1);
        check("A2 validate: регионы 01 и 99 допустимы",
                validateError("0112345678", "Иван", "a@b.ru").equals("нет исключения")
                        && validateError("991234567890", "Иван", "a@b.ru").equals("нет исключения"), "исключение");
        String a3 = validateError("001234567890", "Иван", "a@b.ru");
        check("A3 validate: 12-значный ИНН с регионом 00 -> IAE", a3.contains("код региона"), "получено: " + a3);
        ImportResult r = run("inn;name;email", "0012345678;Zero;z@z.ru", "0112345678;One;o@o.ru");
        check("A4 import: регион 00 отклонён, 01 принят", r != null && r.accepted() == 1 && r.rejected() == 1
                && r.errors().get(0).startsWith("строка 2:") && r.errors().get(0).contains("код региона"),
                "result=" + r);
    }

    // --- Вариант 2, часть Б: addInnRegion ---
    private static void variantPartB() {
        check("B1 addInnRegion(\"7701234567\") = 77", ClientValidator.addInnRegion("7701234567") == 77,
                "получено " + ClientValidator.addInnRegion("7701234567"));
        check("B2 addInnRegion(12 цифр) = 78", ClientValidator.addInnRegion("781234567890") == 78,
                "получено " + ClientValidator.addInnRegion("781234567890"));
        check("B3 addInnRegion: некорректный ИНН -> -1",
                ClientValidator.addInnRegion("123") == -1 && ClientValidator.addInnRegion(null) == -1
                        && ClientValidator.addInnRegion("12345abc90") == -1, "не -1");
        check("B4 addInnRegion(\"0012345678\") = 0 (корректный ИНН, регион 00)", ClientValidator.addInnRegion("0012345678") == 0,
                "получено " + ClientValidator.addInnRegion("0012345678"));
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name + ": " + detail);
        }
    }

    // ================= Режим 2: data-driven =================

    /**
     * Формат: inn;name;email;expected. Последний столбец – ожидание: OK или ERROR:<часть сообщения>.
     * Остальное до последней «;» – строка клиента, которую разбирают parse и validate.
     * Дубликаты ИНН ловятся по множеству уже принятых ИНН (как в ClientImporter).
     */
    private static void dataDriven() {
        List<String> lines;
        try {
            lines = Files.readAllLines(Paths.get(CSV_PATH), StandardCharsets.UTF_8);
        } catch (IOException e) {
            failed++;
            System.out.println("FAIL data: не удалось прочитать " + CSV_PATH);
            return;
        }
        Set<String> seen = new HashSet<>();
        int n = 0;
        int ok = 0;
        int accepted = 0;
        int rejected = 0;
        boolean headerSkipped = false;
        int fileLine = 0;
        for (String row : lines) {
            fileLine++;
            if (row.isBlank() || row.startsWith("#")) {
                continue;
            }
            if (!headerSkipped) {
                headerSkipped = true;
                continue;
            }
            n++;
            int cut = row.lastIndexOf(';');
            String data = row.substring(0, cut);
            String expected = row.substring(cut + 1);
            String actual;
            try {
                ClientRecord rec = PARSER.parse(data, fileLine);
                VALIDATOR.validate(rec, fileLine);
                if (!seen.add(rec.inn())) {
                    throw new IllegalArgumentException("строка " + fileLine + ": дубликат ИНН " + rec.inn());
                }
                actual = "OK";
                accepted++;
            } catch (IllegalArgumentException e) {
                actual = "ERROR:" + e.getMessage();
                rejected++;
            }
            boolean match = expected.equals("OK") ? actual.equals("OK")
                    : actual.startsWith("ERROR:") && actual.contains(expected.substring("ERROR:".length()));
            if (match) {
                ok++;
                passed++;
                System.out.println("PASS data/" + n + ": " + row);
            } else {
                failed++;
                System.out.println("FAIL data/" + n + ": ожидалось " + expected + ", получено " + actual + " [" + row + "]");
            }
        }
        System.out.println("Data-driven: " + ok + "/" + n + " passed (принято строк: " + accepted
                + ", отклонено: " + rejected + ")");
    }

    // ================= Режим 3: интерактивный =================

    private static void interactive() {
        System.out.println("Введите клиента: inn;name;email – проверка одной строки.");
        System.out.println("Или: file <путь> – импорт CSV (например, file data/clients_errors.csv).");
        System.out.println("Пустая строка или exit – выход.");
        Scanner in = new Scanner(System.in, "UTF-8");
        Set<String> seen = new HashSet<>();
        int lineNumber = 0;
        while (in.hasNextLine()) {
            String line = in.nextLine();
            if (line.isBlank() || line.strip().equals("exit")) {
                break;
            }
            lineNumber++;
            try {
                if (line.startsWith("file ")) {
                    Path p = Paths.get(line.substring(5).strip());
                    ImportResult r = new ClientImporter().importFromFile(p);
                    System.out.println("accepted=" + r.accepted() + ", rejected=" + r.rejected());
                    for (String err : r.errors()) {
                        System.out.println("  " + err);
                    }
                    continue;
                }
                ClientRecord rec = PARSER.parse(line, lineNumber);
                VALIDATOR.validate(rec, lineNumber);
                if (!seen.add(rec.inn())) {
                    throw new IllegalArgumentException("строка " + lineNumber + ": дубликат ИНН " + rec.inn());
                }
                System.out.println("OK: " + rec + ", регион " + ClientValidator.addInnRegion(rec.inn()));
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("Ошибка файла: " + e.getMessage());
            }
        }
    }
}
