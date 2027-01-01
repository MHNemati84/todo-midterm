package todo;

import java.time.Clock;
import todo.repository.memory.*;
import todo.service.*;

/** The only production class that chooses a persistence implementation. */
public final class Bootstrap {
    private Bootstrap() {}

    public static Services create(Clock clock) {
        var users = new MemoryUsers();
        var lists = new MemoryLists();
        var tasks = new MemoryTasks();
        var auth = new AuthService(users);
        var listService = new ListService(lists, tasks, auth);
        var taskService = new TaskService(tasks, auth, listService, clock);
        return new Services(auth, listService, taskService);
    }
}
