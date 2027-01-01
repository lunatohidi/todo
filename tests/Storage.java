import todo.domain.*;
import todo.memory.*;
import todo.service.*;
import todo.repository.*;
import java.util.Optional;

public class Storage {
    public static void main(String[] args) {
        MemoryUsers users = new MemoryUsers();
        MemoryBoards boards = new MemoryBoards();
        MemoryTasks tasks = new MemoryTasks();
        if (users.find("x").isPresent() || boards.find(99).isPresent() || tasks.find(99).isPresent())
            throw new AssertionError();
        if (!boards.byOwner(1).isEmpty() || !tasks.byBoard(1).isEmpty()) throw new AssertionError();

        Accounts a = new Accounts(new MemoryUsers() {
            @Override
            public Optional<User> find(String name) {
                throw new DataError("Unavailable");
            }
        });
        try {
            a.login("x", "12345678");
            throw new AssertionError();
        } catch (DataError e) {
            if (a.signedIn()) throw new AssertionError();
        }
        try {
            tasks.delete(42);
            throw new AssertionError();
        } catch (DataError e) {
            if (tasks.nextId() != 1) throw new AssertionError();
        }
        System.out.println("Storage contracts OK");
    }
}
