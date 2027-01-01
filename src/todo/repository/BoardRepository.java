package todo.repository;

import java.util.*;
import todo.domain.Board;

public interface BoardRepository {
    Optional<Board> find(long id);
    List<Board> byOwner(long ownerId);
    long nextId();
    void add(Board board);
    void delete(long id);
}
