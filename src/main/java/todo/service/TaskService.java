package todo.service;

import java.time.*;
import java.util.*;
import todo.model.*;

public final class TaskService {
    public record Overdue(String listName, Task task) {}

    private final Memory db;
    private final AuthService session;
    private final ListService lists;
    private final Clock clock;

    TaskService(Memory db, AuthService session, ListService lists, Clock clock) {
        this.db = db;
        this.session = session;
        this.lists = lists;
        this.clock = clock;
    }

    public Task add(long listId, String title, String priority, String due) {
        lists.requireOwned(listId);
        Task task = Task.open(db.nextTask, listId, title, priority, due, LocalDate.now(clock));
        db.tasks.put(db.nextTask++, task);
        return task;
    }

    public List<Task> all(long listId) {
        lists.requireOwned(listId);
        return db.tasks.values().stream().filter(t -> t.listId() == listId).toList();
    }

    public Task get(long id) {
        session.requireUser();
        Task task = db.tasks.get(id);
        if (task == null) throw Rule.missing();
        lists.requireOwned(task.listId());
        return task;
    }

    public Task edit(long id, Change change) {
        Task updated = get(id).edit(change, LocalDate.now(clock));
        db.tasks.put(id, updated);
        return updated;
    }

    public Task status(long id, boolean done) {
        Task updated = get(id).changeStatus(done);
        db.tasks.put(id, updated);
        return updated;
    }

    public boolean delete(long id, boolean confirmed) {
        get(id);
        if (confirmed) db.tasks.remove(id);
        return confirmed;
    }

    public List<Overdue> overdue() {
        long user = session.requireUser();
        LocalDate today = LocalDate.now(clock);
        return lists.owned(user).stream()
                .flatMap(list -> all(list.id()).stream().filter(t -> t.overdue(today))
                        .map(t -> new Overdue(list.name().value(), t)))
                .sorted(Comparator.comparing((Overdue row) -> row.task().due().orElseThrow())
                        .thenComparingLong(row -> row.task().id())).toList();
    }
}
