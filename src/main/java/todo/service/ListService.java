package todo.service;

import java.util.List;
import todo.model.*;

public final class ListService {
    public record Summary(long id, String name, long remaining) {}

    private final Memory db;
    private final AuthService session;

    ListService(Memory db, AuthService session) {
        this.db = db;
        this.session = session;
    }

    public TaskList create(String input) {
        long user = session.requireUser();
        ListName name = new ListName(input);
        if (owned(user).stream().anyMatch(list -> list.name().equals(name)))
            throw new Rule("نام فهرست تکراری است.");
        TaskList list = new TaskList(db.nextList++, user, name);
        db.lists.put(list.id(), list);
        return list;
    }

    public List<Summary> all() {
        return owned(session.requireUser()).stream().map(list ->
                new Summary(list.id(), list.name().value(),
                        tasks(list.id()).stream().filter(t -> !t.done()).count())).toList();
    }

    public void delete(long id) {
        requireOwned(id);
        if (!tasks(id).isEmpty())
            throw new Rule("فهرست خالی نیست. ابتدا همهٔ کارها، حتی انجام‌شده‌ها، را حذف کنید.");
        db.lists.remove(id);
    }

    TaskList requireOwned(long id) {
        long user = session.requireUser();
        TaskList list = db.lists.get(id);
        if (list == null || !list.belongsTo(user)) throw Rule.missing();
        return list;
    }

    List<TaskList> owned(long user) {
        return db.lists.values().stream().filter(l -> l.belongsTo(user)).toList();
    }

    private List<Task> tasks(long id) {
        return db.tasks.values().stream().filter(t -> t.listId() == id).toList();
    }
}
