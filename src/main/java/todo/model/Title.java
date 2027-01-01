package todo.model;

public record Title(String value) {
    public Title { value = Rule.bounded(value, 80, "عنوان"); }
}
