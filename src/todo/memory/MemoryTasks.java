package todo.memory;

import java.util.*;
import todo.domain.Task;
import todo.repository.*;

public class MemoryTasks implements TaskRepository {
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private long next = 1;

    public Optional<Task> find(long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    public List<Task> byBoard(long boardId) {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values())
            if (task.boardId() == boardId) result.add(task);
        return result;
    }

    public long nextId() {
        return next;
    }

    public void add(Task task) {
        if (task.id() != next) throw new DataError("Invalid task ID");
        tasks.put(next++, task);
    }

    public void update(Task task) {
        if (tasks.replace(task.id(), task) == null) throw new DataError("Missing task");
    }

    public void delete(long id) {
        if (tasks.remove(id) == null) throw new DataError("Missing task");
    }
}
