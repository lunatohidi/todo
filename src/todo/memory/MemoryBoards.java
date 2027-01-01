package todo.memory;

import java.util.*;
import todo.domain.Board;
import todo.repository.*;

public class MemoryBoards implements BoardRepository {
    private final Map<Long, Board> boards = new LinkedHashMap<>();
    private long next = 1;

    public Optional<Board> find(long id) {
        return Optional.ofNullable(boards.get(id));
    }

    public List<Board> byOwner(long ownerId) {
        List<Board> result = new ArrayList<>();
        for (Board board : boards.values())
            if (board.ownerId() == ownerId) result.add(board);
        return result;
    }

    public long nextId() {
        return next;
    }

    public void add(Board board) {
        if (board.id() != next) throw new DataError("Invalid board ID");
        boards.put(next++, board);
    }

    public void delete(long id) {
        if (boards.remove(id) == null) throw new DataError("Missing board");
    }
}
