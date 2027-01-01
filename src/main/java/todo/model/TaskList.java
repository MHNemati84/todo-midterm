package todo.model;

public record TaskList(long id, long ownerId, ListName name) {
    public TaskList { java.util.Objects.requireNonNull(name); }

    public boolean belongsTo(long userId) { return ownerId == userId; }
}
