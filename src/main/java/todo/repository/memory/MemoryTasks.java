package todo.repository.memory;

import java.util.*;
import todo.model.Task;
import todo.repository.TaskRepository;
import todo.service.DataAccessException;

public final class MemoryTasks implements TaskRepository {
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private long next = 1;

    public long nextId() { return next; }

    public Optional<Task> find(long id) { return Optional.ofNullable(tasks.get(id)); }

    public List<Task> byList(long listId) {
        return tasks.values().stream().filter(t -> t.listId() == listId).toList();
    }

    public void insert(Task task) {
        if (task.id() != next) throw new DataAccessException("Task conflict");
        tasks.put(task.id(), task);
        next++;
    }

    public void update(Task task) {
        Task before = tasks.get(task.id());
        if (before == null || before.listId() != task.listId())
            throw new DataAccessException("Missing task or changed parent");
        tasks.put(task.id(), task);
    }

    public void delete(long id) {
        if (tasks.remove(id) == null) throw new DataAccessException("Missing task");
    }
}
