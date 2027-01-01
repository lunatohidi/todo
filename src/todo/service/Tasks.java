package todo.service;

import java.time.*;
import java.util.*;
import todo.domain.*;
import todo.repository.*;

public class Tasks {
    private final Accounts accounts;
    private final BoardRepository boards;
    private final Clock clock;
    private final TaskRepository tasks;

    public Tasks(Accounts accounts, BoardRepository boards, TaskRepository tasks, Clock clock) {
        this.accounts = accounts;
        this.boards = boards;
        this.clock = clock;
        this.tasks = tasks;
    }

    public record Late(String boardName, Task task) {}

    private void checkOwner(long boardId) {
        long owner = accounts.userId();
        Board board = boards.find(boardId).orElseThrow(Rule::missing);
        if (board.ownerId() != owner) throw Rule.missing();
    }

    public Task add(long boardId, String title, String priority, String due) {
        checkOwner(boardId);
        Details details = Details.parse(title, priority, due, LocalDate.now(clock));
        Task task = new Task(tasks.nextId(), boardId, details, false);
        tasks.add(task);
        return task;
    }

    public List<Task> list(long boardId) {
        checkOwner(boardId);
        return tasks.byBoard(boardId);
    }

    public Task get(long id) {
        accounts.userId();
        Task task = tasks.find(id).orElseThrow(Rule::missing);
        checkOwner(task.boardId());
        return task;
    }

    public void edit(long id, String title, String priority, String due) {
        Task task = get(id);
        Details old = task.details();
        Details next = Details.parse(title == null ? old.title() : title,
                priority == null ? old.priority().toString() : priority, due, LocalDate.now(clock));
        if (due == null) next = new Details(next.title(), next.priority(), old.due());
        tasks.update(task.edit(next));
    }

    public void change(long id, boolean done) {
        Task task = get(id);
        tasks.update(task.change(done));
    }

    public void delete(long id, boolean confirmed) {
        get(id);
        if (confirmed) tasks.delete(id);
    }

    public List<Late> overdue() {
        long owner = accounts.userId();
        LocalDate today = LocalDate.now(clock);
        List<Late> result = new ArrayList<>();
        for (Board board : boards.byOwner(owner)) {
            for (Task task : tasks.byBoard(board.id()))
                if (task.overdue(today)) result.add(new Late(board.name(), task));
        }
        result.sort(Comparator.comparing((Late row) -> row.task().details().due())
                .thenComparingLong(row -> row.task().id()));
        return result;
    }
}
