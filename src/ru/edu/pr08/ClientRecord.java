package ru.edu.pr08;

/** Неизменяемая карточка клиента: ИНН, наименование, email. */
public record ClientRecord(String inn, String name, String email) {
}
