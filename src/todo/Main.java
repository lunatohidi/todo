package todo;

import java.time.Clock;
import todo.cli.Menu;
import todo.service.*;

public class Main {
    public static void main(String[] args) {
        Accounts accounts = new Accounts();
        Boards boards = new Boards(accounts);
        Tasks tasks = new Tasks(accounts, boards, Clock.systemDefaultZone());
        new Menu(accounts, boards, tasks).run();
    }
}
