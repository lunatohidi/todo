import java.time.*;
import java.util.*;
import todo.domain.*;
import todo.service.*;
import todo.memory.*;

public class Stories {
    static int checks;

    static void check(boolean ok) {
        if (!ok) throw new AssertionError("Check " + (checks + 1));
        checks++;
    }

    static void reject(Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError("Expected " + message);
        } catch (Rule e) {
            check(e.getMessage().contains(message));
        }
    }

    static Clock day(int number) {
        return Clock.fixed(LocalDate.of(2028, 2, number).atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
    }

    public static void main(String[] args) {
        Accounts a = new Accounts(new MemoryUsers());
        MemoryBoards boardStore = new MemoryBoards();
        MemoryTasks taskStore = new MemoryTasks();
        Boards b = new Boards(a, boardStore, taskStore);
        Tasks t = new Tasks(a, boardStore, taskStore, day(24));
        String pass = "aBcd1234";
        reject(() -> a.register("  ", pass), "نام کاربری");
        reject(() -> a.register("s", "1234567"), "۸");
        a.register("  s ", pass);
        reject(() -> a.register("s ", pass), "تکراری");
        Password p = Password.hash(pass);
        check(!p.digest().equals(pass) && p.matches(pass) && !p.equals(Password.hash(pass)));
        System.out.println("01 register OK");
        reject(() -> a.login("s", "12345678"), "اشتباه");
        reject(() -> a.login("other", pass), "اشتباه");
        check(!a.signedIn());
        a.login("s", pass);
        check(a.signedIn());
        System.out.println("02 login OK");
        a.logout();
        List<Runnable> protectedActions = List.of(
            () -> b.create("new"), b::all, () -> b.delete(1),
            () -> t.add(1, "x", "کم", ""), () -> t.list(1),
            () -> t.edit(1, "x", null, null), () -> t.change(1, true),
            () -> t.delete(1, true), t::overdue);
        for (Runnable action : protectedActions) reject(action, "وارد");
        a.login("s", pass);
        check(b.all().isEmpty());
        System.out.println("03 logout OK");
        reject(() -> b.create("  "), "نام فهرست");
        reject(() -> b.create("a".repeat(41)), "نام فهرست");
        long one = b.create(" A ").id();
        long two = b.create("ب".repeat(40)).id();
        reject(() -> b.create("A"), "تکراری");
        System.out.println("04 create board OK");
        check(b.all().size() == 2 && b.all().get(0).remaining() == 0);
        check(b.all().get(0).board().name().equals("A") && t.list(one).isEmpty());
        System.out.println("05 list boards OK");
        b.delete(two);
        reject(() -> b.delete(two), "مورد یافت نشد");
        long other = b.create("B").id();
        check(two != other);
        Task first = t.add(one, " study ", "کم", "2028-02-26");
        reject(() -> b.delete(one), "خالی نیست");
        t.change(first.id(), true);
        reject(() -> b.delete(one), "خالی نیست");
        t.change(first.id(), false);
        System.out.println("06 delete board OK");
        reject(() -> t.add(one, " ", "کم", ""), "عنوان");
        reject(() -> t.add(one, "z".repeat(81), "کم", ""), "عنوان");
        reject(() -> t.add(one, "x", "فوری", ""), "اولویت");
        for (String date : List.of("2028-02-23", "2028-02-30", "28-2-26", "2027-02-29"))
            reject(() -> t.add(one, "x", "زیاد", date), date.endsWith("23") ? "مهلت" : "تاریخ");
        Task second = t.add(other, "x".repeat(80), "زیاد", "2028-02-24");
        Task third = t.add(one, "study", "متوسط", "");
        check(first.id() != third.id() && !first.done() && first.details().title().equals("study"));
        check(b.all().get(0).remaining() == 2);
        System.out.println("07 add task OK");
        check(t.list(one).equals(List.of(first, third)) && third.details().due() == null);
        check(t.list(other).equals(List.of(second)));
        System.out.println("08 list tasks OK");
        long id = third.id();
        reject(() -> t.edit(id, "changed", "کم", "2028-02-30"), "تاریخ");
        reject(() -> t.edit(id, "changed", "bad", ""), "اولویت");
        reject(() -> t.edit(id, " ", "کم", ""), "عنوان");
        check(t.get(id).equals(third));
        t.edit(id, "new", "زیاد", "2028-02-29");
        check(t.get(id).details().due().equals(LocalDate.of(2028, 2, 29)));
        t.edit(id, null, null, "");
        check(t.get(id).details().due() == null && t.get(id).details().title().equals("new"));
        t.change(id, true);
        reject(() -> t.edit(id, "bad", null, null), "ویرایش");
        System.out.println("09 edit task OK");
        reject(() -> t.change(id, true), "یکسان");
        check(b.all().get(0).remaining() == 1);
        t.change(id, false);
        check(b.all().get(0).remaining() == 2);
        reject(() -> t.change(id, false), "یکسان");
        System.out.println("10 change status OK");
        t.delete(id, false);
        check(t.get(id).details().title().equals("new"));
        t.delete(id, true);
        reject(() -> t.get(id), "مورد یافت نشد");
        Task closed = t.add(one, "closed", "کم", "2028-02-24");
        t.change(closed.id(), true);
        t.delete(closed.id(), true);
        reject(() -> t.get(closed.id()), "مورد یافت نشد");
        System.out.println("11 delete task OK");
        Task tied = t.add(other, "tie", "زیاد", "2028-02-26");
        t.add(one, "today", "کم", "2028-02-28");
        t.add(one, "future", "کم", "2028-02-29");
        t.add(one, "none", "کم", "");
        Task done = t.add(one, "done", "کم", "2028-02-24");
        t.change(done.id(), true);
        check(t.overdue().isEmpty());
        Tasks later = new Tasks(a, boardStore, taskStore, day(28));
        var expected = List.of(new Tasks.Late("B", second), new Tasks.Late("A", first), new Tasks.Late("B", tied));
        check(later.overdue().equals(expected));
        a.logout();
        a.register("u", pass);
        a.login("u", pass);
        check(b.all().isEmpty() && later.overdue().isEmpty());
        b.create("A");
        for (long key : new long[]{one, 999}) {
            reject(() -> b.delete(key), "مورد یافت نشد");
            reject(() -> t.list(key), "مورد یافت نشد");
            reject(() -> t.add(key, "x", "کم", ""), "مورد یافت نشد");
            reject(() -> t.edit(key, "x", null, null), "مورد یافت نشد");
            reject(() -> t.change(key, true), "مورد یافت نشد");
            reject(() -> t.delete(key, true), "مورد یافت نشد");
        }
        a.logout();
        a.login("s", pass);
        check(later.overdue().equals(expected));
        System.out.println("12 overdue and ownership OK");
        System.out.println(checks + " checks passed");
    }
}
