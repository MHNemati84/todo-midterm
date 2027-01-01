package todo.repository.memory;

import java.util.*;
import todo.model.User;
import todo.repository.UserRepository;
import todo.service.DataAccessException;

public final class MemoryUsers implements UserRepository {
    private final Map<String, User> users = new LinkedHashMap<>();
    private long next = 1;

    public long nextId() { return next; }

    public Optional<User> findByName(String name) {
        return Optional.ofNullable(users.get(name));
    }

    public void insert(User user) {
        if (user.id() != next || users.containsKey(user.username()))
            throw new DataAccessException("User conflict");
        users.put(user.username(), user);
        next++;
    }
}
