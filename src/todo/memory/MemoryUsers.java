package todo.memory;

import java.util.*;
import todo.domain.User;
import todo.repository.*;

public class MemoryUsers implements UserRepository {
    private final Map<String, User> users = new HashMap<>();

    public Optional<User> find(String name) {
        return Optional.ofNullable(users.get(name));
    }

    public long nextId() {
        return users.size() + 1L;
    }

    public void add(User user) {
        if (users.putIfAbsent(user.name(), user) != null)
            throw new DataError("Duplicate user");
    }
}
