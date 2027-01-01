package todo.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;
import java.util.Optional;

public record Task(long id, long listId, Title title, Priority priority,
                   Optional<LocalDate> due, boolean done) {
    public Task {
        Objects.requireNonNull(title);
        Objects.requireNonNull(priority);
        Objects.requireNonNull(due);
    }

    public static Task open(long id, long listId, String title, String priority,
                            String due, LocalDate today) {
        return new Task(id, listId, new Title(title), Priority.parse(priority),
                parseDue(due, today), false);
    }

    private static Optional<LocalDate> parseDue(String input, LocalDate today) {
        String text = Rule.trim(input);
        if (text.isEmpty()) return Optional.empty();
        try {
            LocalDate date = LocalDate.parse(text);
            if (text.length() != 10 || date.getYear() < 1 || date.isBefore(today))
                throw new Rule("مهلت باید امروز یا پس از آن باشد.");
            return Optional.of(date);
        } catch (DateTimeParseException ex) {
            throw new Rule("تاریخ میلادی معتبر با قالب YYYY-MM-DD وارد کنید.");
        }
    }

    public Task edit(Change change, LocalDate today) {
        if (done) throw new Rule("کار انجام‌شده قابل ویرایش نیست.");
        return new Task(id, listId,
                change.title() == null ? title : new Title(change.title()),
                change.priority() == null ? priority : Priority.parse(change.priority()),
                change.due() == null ? due : parseDue(change.due(), today), false);
    }

    public Task changeStatus(boolean target) {
        if (done == target) throw new Rule("وضعیت فعلی کار همین است.");
        return new Task(id, listId, title, priority, due, target);
    }

    public boolean overdue(LocalDate today) {
        return !done && due.isPresent() && due.get().isBefore(today);
    }
}
