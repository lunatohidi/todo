package todo.service;

import java.util.*;
import todo.domain.*;
import todo.repository.*;

public class Boards {
    private final Accounts accounts;
    private final BoardRepository boards;
    private final TaskRepository tasks;

    public Boards(Accounts accounts, BoardRepository boards, TaskRepository tasks) {
        this.accounts = accounts;
        this.boards = boards;
        this.tasks = tasks;
    }

    public record Summary(Board board, long remaining) {}

    public Board create(String input) {
        long owner = accounts.userId();
        Board board = Board.named(boards.nextId(), owner, input);
        for (Board other : boards.byOwner(owner))
            if (other.name().equals(board.name()))
                throw new Rule("نام فهرست تکراری است");
        boards.add(board);
        return board;
    }

    Board owned(long id) {
        long owner = accounts.userId();
        Board board = boards.find(id).orElseThrow(Rule::missing);
        if (board.ownerId() != owner) throw Rule.missing();
        return board;
    }

    public List<Summary> all() {
        long owner = accounts.userId();
        List<Summary> result = new ArrayList<>();
        for (Board board : boards.byOwner(owner)) {
            long count = 0;
            for (Task task : tasks.byBoard(board.id()))
                if (!task.done()) count++;
            result.add(new Summary(board, count));
        }
        return result;
    }

    public void delete(long id) {
        owned(id);
        if (!tasks.byBoard(id).isEmpty()) throw new Rule("فهرست خالی نیست");
        boards.delete(id);
    }
}
