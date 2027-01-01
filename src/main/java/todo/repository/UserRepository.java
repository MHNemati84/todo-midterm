package todo.repository;

import java.util.Optional;
import todo.model.User;
import todo.service.DataAccessException;

/** Single-threaded store. Failed writes leave the store unchanged. */
public interface UserRepository {
    /** Return the next unused ID without reserving it.
     * @throws DataAccessException if the sequence cannot be read */
    long nextId();

    /** Search by exact, trimmed username. Empty means absent.
     * @throws DataAccessException if lookup fails */
    Optional<User> findByName(String username);

    /** Insert a validated user with the next ID and a unique name, advancing the sequence.
     * @throws DataAccessException on conflict or write failure */
    void insert(User user);
}
