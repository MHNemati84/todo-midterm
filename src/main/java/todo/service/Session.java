package todo.service;

public interface Session {
    /** Return the current account ID or reject the operation for a guest. */
    long requireUser();
}
