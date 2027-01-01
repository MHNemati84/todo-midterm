package todo.service;

import java.time.*;
import java.util.*;
import todo.model.*;
import todo.repository.TaskRepository;

public final class TaskService {
    public record Overdue(String listName, Task task) {}

    private final TaskRepository tasks;
    private final Session session;
    private final ListService lists;
    private final Clock clock;

    public TaskService(TaskRepository tasks, Session session, ListService lists, Clock clock) {
        this.tasks = tasks;
        this.session = session;
        this.lists = lists;
        this.clock = clock;
    }

    public Task add(long listId, String title, String priority, String due) {
        lists.requireOwned(listId);
        Task task = Task.open(tasks.nextId(), listId, title, priority, due, LocalDate.now(clock));
        tasks.insert(task);
        return task;
    }

    public List<Task> all(long listId) {
        lists.requireOwned(listId);
        return tasks.byList(listId);
    }

    public Task get(long id) {
        session.requireUser();
        Task task = tasks.find(id).orElseThrow(Rule::missing);
        lists.requireOwned(task.listId());
        return task;
    }

    public Task edit(long id, Change change) {
        Task updated = get(id).edit(change, LocalDate.now(clock));
        tasks.update(updated);
        return updated;
    }

    public Task status(long id, boolean done) {
        Task updated = get(id).changeStatus(done);
        tasks.update(updated);
        return updated;
    }

    public boolean delete(long id, boolean confirmed) {
        get(id);
        if (confirmed) tasks.delete(id);
        return confirmed;
    }

    public List<Overdue> overdue() {
        LocalDate today = LocalDate.now(clock);
        return lists.owned().stream()
                .flatMap(list -> tasks.byList(list.id()).stream().filter(t -> t.overdue(today))
                        .map(t -> new Overdue(list.name().value(), t)))
                .sorted(Comparator.comparing((Overdue row) -> row.task().due().orElseThrow())
                        .thenComparingLong(row -> row.task().id())).toList();
    }
}
