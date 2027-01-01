package todo.service;

import java.time.Clock;

public record Services(AuthService auth, ListService lists, TaskService tasks) {
    public static Services create(Clock clock) {
        Memory db = new Memory();
        AuthService auth = new AuthService(db);
        ListService lists = new ListService(db, auth);
        return new Services(auth, lists, new TaskService(db, auth, lists, clock));
    }
}
