package todo.service;

import java.time.*;
import java.util.*;
import todo.domain.*;

public class Tasks {
    private final Accounts accounts;
    private final Boards boards;
    private final Clock clock;
    private final Map<Long, Task> tasks;
    private long nextId = 1;

    public Tasks(Accounts accounts, Boards boards, Clock clock) {
        this.accounts = accounts;
        this.boards = boards;
        this.clock = clock;
        this.tasks = boards.tasks;
    }

    public record Late(String boardName, Task task) {}

    public Task add(long boardId, String title, String priority, String due) {
        boards.owned(boardId);
        Details details = Details.parse(title, priority, due, LocalDate.now(clock));
        Task task = new Task(nextId++, boardId, details, false);
        tasks.put(task.id(), task);
        return task;
    }

    public List<Task> list(long boardId) {
        boards.owned(boardId);
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values())
            if (task.boardId() == boardId) result.add(task);
        return result;
    }

    public Task get(long id) {
        accounts.userId();
        Task task = tasks.get(id);
        if (task == null) throw Rule.missing();
        boards.owned(task.boardId());
        return task;
    }

    public void edit(long id, String title, String priority, String due) {
        Task task = get(id);
        Details old = task.details();
        Details next = Details.parse(title == null ? old.title() : title,
                priority == null ? old.priority().toString() : priority, due, LocalDate.now(clock));
        if (due == null) next = new Details(next.title(), next.priority(), old.due());
        tasks.put(id, task.edit(next));
    }

    public void change(long id, boolean done) {
        Task task = get(id);
        tasks.put(id, task.change(done));
    }

    public void delete(long id, boolean confirmed) {
        get(id);
        if (confirmed) tasks.remove(id);
    }

    public List<Late> overdue() {
        accounts.userId();
        LocalDate today = LocalDate.now(clock);
        List<Late> result = new ArrayList<>();
        for (Boards.Summary row : boards.all()) {
            Board board = row.board();
            for (Task task : list(board.id()))
                if (task.overdue(today)) result.add(new Late(board.name(), task));
        }
        result.sort(Comparator.comparing((Late row) -> row.task().details().due())
                .thenComparingLong(row -> row.task().id()));
        return result;
    }
}
