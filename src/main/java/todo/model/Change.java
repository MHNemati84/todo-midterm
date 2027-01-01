package todo.model;

/** null keeps the current field. An empty due date explicitly clears it. */
public record Change(String title, String priority, String due) {}
