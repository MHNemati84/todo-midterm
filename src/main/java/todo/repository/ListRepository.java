package todo.repository;

import java.util.*;
import todo.model.TaskList;
import todo.service.DataAccessException;

/** Single-threaded store. Failed writes leave the store unchanged. */
public interface ListRepository {
    /** Return the next unused ID without changing state.
     * @throws DataAccessException if the sequence cannot be read */
    long nextId();

    /** Return the list or empty if absent. Ownership is checked by the service.
     * @throws DataAccessException if lookup fails */
    Optional<TaskList> find(long id);

    /** Return an immutable insertion-ordered snapshot, empty if the owner has no lists.
     * @throws DataAccessException if lookup fails */
    List<TaskList> byOwner(long ownerId);

    /** Insert a validated list with the next ID and an unused name for this owner.
     * @throws DataAccessException on conflict or write failure */
    void insert(TaskList list);

    /** Remove an existing list after the service has verified ownership and emptiness.
     * @throws DataAccessException on missing ID or write failure */
    void delete(long id);
}
