package todo.repository.memory;

import java.util.*;
import todo.model.TaskList;
import todo.repository.ListRepository;
import todo.service.DataAccessException;

public final class MemoryLists implements ListRepository {
    private final Map<Long, TaskList> lists = new LinkedHashMap<>();
    private long next = 1;

    public long nextId() { return next; }

    public Optional<TaskList> find(long id) { return Optional.ofNullable(lists.get(id)); }

    public List<TaskList> byOwner(long user) {
        return lists.values().stream().filter(l -> l.belongsTo(user)).toList();
    }

    public void insert(TaskList list) {
        if (list.id() != next || byOwner(list.ownerId()).stream()
                .anyMatch(existing -> existing.name().equals(list.name())))
            throw new DataAccessException("List conflict");
        lists.put(list.id(), list);
        next++;
    }

    public void delete(long id) {
        if (lists.remove(id) == null) throw new DataAccessException("Missing list");
    }
}
