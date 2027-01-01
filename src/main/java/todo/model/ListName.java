package todo.model;

public record ListName(String value) {
    public ListName { value = Rule.bounded(value, 40, "نام فهرست"); }
}
