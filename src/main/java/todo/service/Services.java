package todo.service;

/** Application services exposed to the UI. */
public record Services(AuthService auth, ListService lists, TaskService tasks) {}
