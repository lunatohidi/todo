package todo.domain;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public record Details(String title, Priority priority, LocalDate due) {
    public static Details parse(String title, String priority, String due, LocalDate today) {
        return new Details(Rule.text(title, 80, "عنوان"), Priority.parse(priority), date(due, today));
    }

    private static LocalDate date(String input, LocalDate today) {
        if (input == null || input.isBlank()) return null;
        String value = input.strip();
        if (!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) throw new Rule("تاریخ نامعتبر است");
        try {
            LocalDate day = LocalDate.parse(value);
            if (day.isBefore(today)) throw new Rule("مهلت نباید پیش از امروز باشد");
            return day;
        } catch (DateTimeParseException ex) {
            throw new Rule("تاریخ نامعتبر است");
        }
    }
}
