package todo.service;

import java.util.List;
import todo.model.*;
import todo.repository.*;

public final class ListService {
    public record Summary(long id, String name, long remaining) {}

    private final ListRepository lists;
    private final TaskReader tasks;
    private final Session session;

    public ListService(ListRepository lists, TaskReader tasks, Session session) {
        this.lists = lists;
        this.tasks = tasks;
        this.session = session;
    }

    public TaskList create(String input) {
        long user = session.requireUser();
        ListName name = new ListName(input);
        if (lists.byOwner(user).stream().anyMatch(list -> list.name().equals(name)))
            throw new Rule("نام فهرست تکراری است.");
        TaskList list = new TaskList(lists.nextId(), user, name);
        lists.insert(list);
        return list;
    }

    public List<Summary> all() {
        return lists.byOwner(session.requireUser()).stream().map(list ->
                new Summary(list.id(), list.name().value(),
                        tasks.byList(list.id()).stream().filter(t -> !t.done()).count())).toList();
    }

    public void delete(long id) {
        requireOwned(id);
        if (!tasks.byList(id).isEmpty())
            throw new Rule("فهرست خالی نیست. ابتدا همهٔ کارها، حتی انجام‌شده‌ها، را حذف کنید.");
        lists.delete(id);
    }

    TaskList requireOwned(long id) {
        long user = session.requireUser();
        return lists.find(id).filter(list -> list.belongsTo(user)).orElseThrow(Rule::missing);
    }

    List<TaskList> owned() {
        return lists.byOwner(session.requireUser());
    }
}
