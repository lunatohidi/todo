package todo.repository;

import java.util.*;
import todo.domain.Task;

public interface TaskRepository {
    Optional<Task> find(long id);
    List<Task> byBoard(long boardId);
    long nextId();
    void add(Task task);
    void update(Task task);
    void delete(long id);
}
