package todo.repository;

import java.util.List;
import todo.model.Task;
import todo.service.DataAccessException;

public interface TaskReader {
    /** Return an immutable snapshot in insertion order, empty if no tasks match.
     * @throws DataAccessException if lookup fails */
    List<Task> byList(long listId);
}
