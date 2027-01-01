package todo.repository;

import java.util.Optional;
import todo.model.Task;
import todo.service.DataAccessException;

/** Single-threaded store. Failed writes leave the store unchanged. */
public interface TaskRepository extends TaskReader {
    /** Return the next unused ID without changing state.
     * @throws DataAccessException if the sequence cannot be read */
    long nextId();

    /** Return a task or empty for an absent ID. The service checks its parent.
     * @throws DataAccessException if lookup fails */
    Optional<Task> find(long id);

    /** Insert a new task with the next ID into a service-validated parent list.
     * @throws DataAccessException on conflict or write failure */
    void insert(Task task);

    /** Replace one existing task, preserving ID and parent.
     * @throws DataAccessException on absence, changed parent or write failure */
    void update(Task task);

    /** Remove one existing task, after service authorization and confirmation.
     * @throws DataAccessException on absence or write failure */
    void delete(long id);
}
