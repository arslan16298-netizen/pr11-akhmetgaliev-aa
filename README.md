# Практическая работа №11. Файлы, исключения и устойчивый пакетный импорт

Студент: Ахметгалиев Арслан Альбертович, группа ЭФБО-17-25. Вариант 2.

Консольное приложение пакетного импорта карточек клиентов из CSV: `ClientRecord`, `ClientParser`, `ClientValidator`, `ClientImporter`, `ImportResult`.

Вариант 2: ИНН должен начинаться с кода региона 01–99 (часть А); добавлен метод `ClientValidator.addInnRegion(String)` (часть Б). Дубликат ИНН отклоняется.

Java SE 21, без Maven и сторонних библиотек.

## Структура

```
src/ru/edu/pr08/
ClientRecord.java      record клиента
ClientParser.java      разбор строки, R2
ClientValidator.java   ИНН, регион, email, R3, R4; addInnRegion
ClientImporter.java    чтение файла, R1, R5–R8
ImportResult.java      accepted, rejected, errors
SelfCheck.java         main, 18 базовых + 8 проверок варианта, data-driven и интерактивный режимы
data/sample.csv       inn;name;email;expected
diagrams/             activity и class (.dot, .png)
DECISIONS.md          вариант, решения, ответы на вопросы, анализ фрагмента
REPORT.docx           отчёт
```

## Компиляция

```
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
```

## Запуск

```
java -Dstdout.encoding=UTF-8 -cp out ru.edu.pr08.SelfCheck               # unit-проверки + data/sample.csv
java -Dstdout.encoding=UTF-8 -cp out ru.edu.pr08.SelfCheck --csv         # только data/sample.csv
java -Dstdout.encoding=UTF-8 -cp out ru.edu.pr08.SelfCheck --interactive # ввод с клавиатуры
```

Интерактивный режим, примеры ввода: `7712345678;ООО Ромашка;info@r.ru / file data/clients_errors.csv`. Пустая строка или `exit` – выход.

Скрипты `run_selfcheck.sh` и `run_selfcheck.bat` собирают проект и запускают проверки одной командой.

Отчёт: [REPORT.docx](REPORT.docx).
