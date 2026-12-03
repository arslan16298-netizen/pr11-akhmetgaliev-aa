package ru.edu.pr08;

import java.util.List;

/** Результат пакетного импорта: сколько принято, сколько отклонено и список ошибок «строка N: причина» (R5). */
public class ImportResult {

    private final int accepted;
    private final int rejected;
    private final List<String> errors;

    public ImportResult(int accepted, int rejected, List<String> errors) {
        this.accepted = accepted;
        this.rejected = rejected;
        this.errors = List.copyOf(errors);
    }

    public int accepted() {
        return accepted;
    }

    public int rejected() {
        return rejected;
    }

    public List<String> errors() {
        return errors;
    }

    @Override
    public String toString() {
        return "accepted=" + accepted + ", rejected=" + rejected + ", errors=" + errors;
    }
}
