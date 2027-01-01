package todo.repository;

import java.util.Optional;
import todo.domain.User;

public interface UserRepository {
    Optional<User> find(String name);
    long nextId();
    void add(User user);
}
