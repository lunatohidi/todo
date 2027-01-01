package todo.service;

import java.util.*;
import todo.domain.*;

public class Boards {
    private final Accounts accounts;
    private final Map<Long, Board> boards = new LinkedHashMap<>();
    final Map<Long, Task> tasks = new LinkedHashMap<>();
    private long nextId = 1;

    public Boards(Accounts accounts) {
        this.accounts = accounts;
    }

    public record Summary(Board board, long remaining) {}

    public Board create(String input) {
        long owner = accounts.userId();
        Board board = Board.named(nextId, owner, input);
        for (Board other : boards.values())
            if (other.ownerId() == owner && other.name().equals(board.name()))
                throw new Rule("نام فهرست تکراری است");
        boards.put(nextId++, board);
        return board;
    }

    Board owned(long id) {
        long owner = accounts.userId();
        Board board = boards.get(id);
        if (board == null || board.ownerId() != owner) throw Rule.missing();
        return board;
    }

    public List<Summary> all() {
        long owner = accounts.userId();
        List<Summary> result = new ArrayList<>();
        for (Board board : boards.values()) {
            if (board.ownerId() != owner) continue;
            long count = 0;
            for (Task task : tasks.values())
                if (task.boardId() == board.id() && !task.done()) count++;
            result.add(new Summary(board, count));
        }
        return result;
    }

    public void delete(long id) {
        owned(id);
        for (Task task : tasks.values())
            if (task.boardId() == id) throw new Rule("فهرست خالی نیست");
        boards.remove(id);
    }
}
