package todo;

import java.time.Clock;
import todo.cli.Menu;
import todo.service.*;
import todo.memory.*;

public class Main {
    public static void main(String[] args) {
        Accounts accounts = new Accounts(new MemoryUsers());
        MemoryBoards boardStore = new MemoryBoards();
        MemoryTasks taskStore = new MemoryTasks();
        Boards boards = new Boards(accounts, boardStore, taskStore);
        Tasks tasks = new Tasks(accounts, boardStore, taskStore, Clock.systemDefaultZone());
        new Menu(accounts, boards, tasks).run();
    }
}
