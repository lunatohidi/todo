package todo.cli;

import java.util.*;
import todo.domain.*;
import todo.service.*;
import todo.repository.DataError;

public class Menu {
    private final Accounts accounts;
    private final Boards boards;
    private final Tasks tasks;
    private final Scanner input = new Scanner(System.in, "UTF-8");

    public Menu(Accounts accounts, Boards boards, Tasks tasks) {
        this.accounts = accounts;
        this.boards = boards;
        this.tasks = tasks;
    }

    private String read(String prompt) {
        if (System.console() != null) {
            String line = System.console().readLine("%s > ", prompt);
            if (line == null) throw new NoSuchElementException();
            return line;
        }
        System.out.print(prompt + " > ");
        return input.nextLine();
    }

    private String password() {
        if (System.console() == null) return read("رمز عبور");
        char[] chars = System.console().readPassword("رمز عبور > ");
        if (chars == null) throw new NoSuchElementException();
        String value = new String(chars);
        Arrays.fill(chars, ' ');
        return value;
    }

    private long id(String type) {
        return Long.parseLong(read("شناسه " + type).strip());
    }

    public void run() {
        while (true) {
            System.out.println(accounts.signedIn()
                ? "۳ خروج | ۴ ساخت فهرست | ۵ فهرست‌ها | ۶ حذف فهرست\n"
                + "۷ افزودن کار | ۸ کارها | ۹ ویرایش | ۱۰ وضعیت | ۱۱ حذف کار | ۱۲ عقب‌افتاده‌ها | ۰ پایان"
                : "۱ ثبت‌نام | ۲ ورود | ۰ پایان");
            try {
                int choice = Integer.parseInt(read("انتخاب").strip());
                if (choice == 0) return;
                if (accounts.signedIn()) action(choice);
                else guest(choice);
            } catch (NumberFormatException e) {
                System.out.println("عدد معتبر وارد کنید");
            } catch (DataError e) {
                System.out.println("خطا در دسترسی به داده‌ها");
            } catch (Rule e) {
                System.out.println(e.getMessage());
            } catch (NoSuchElementException e) {
                return;
            }
        }
    }

    private void guest(int choice) {
        if (choice == 1) {
            accounts.register(read("نام کاربری"), password());
            System.out.println("حساب ساخته شد، وارد شوید");
        } else if (choice == 2) {
            accounts.login(read("نام کاربری"), password());
            System.out.println("وارد شدید");
        } else {
            System.out.println("ابتدا وارد حساب شوید");
        }
    }

    private void action(int choice) {
        switch (choice) {
            case 3 -> accounts.logout();
            case 4 -> System.out.println("شناسه فهرست " + boards.create(read("نام فهرست")).id());
            case 5 -> {
                var rows = boards.all();
                if (rows.isEmpty()) System.out.println("فهرستی ندارید");
                for (var row : rows)
                    System.out.println(row.board().id() + " | " + row.board().name() + " | باقی‌مانده " + row.remaining());
            }
            case 6 -> {
                boards.delete(id("فهرست"));
                System.out.println("فهرست حذف شد");
            }
            case 7 -> {
                Task task = tasks.add(id("فهرست"), read("عنوان"), read("اولویت (کم، متوسط، زیاد)"),
                        read("مهلت میلادی با ارقام لاتین، مثل 2032-01-15 یا خالی"));
                System.out.println("شناسه کار " + task.id());
            }
            case 8 -> {
                var items = tasks.list(id("فهرست"));
                if (items.isEmpty()) System.out.println("فهرست خالی است");
                for (Task task : items) show(task);
            }
            case 9 -> {
                long taskId = id("کار");
                show(tasks.get(taskId));
                System.out.println("برای حفظ مقدار قبلی، ورودی را خالی بگذارید");
                String title = read("عنوان");
                String priority = read("اولویت");
                String due = read("مهلت میلادی، مثل 2032-01-15 یا علامت منفی برای حذف");
                tasks.edit(taskId, title.isEmpty() ? null : title, priority.isEmpty() ? null : priority,
                        due.isEmpty() ? null : due.equals("-") ? "" : due);
                System.out.println("ویرایش شد");
            }
            case 10 -> {
                long taskId = id("کار");
                show(tasks.get(taskId));
                int state = Integer.parseInt(read("۱ انجام‌شده، ۰ انجام‌نشده").strip());
                if (state != 0 && state != 1) throw new Rule("وضعیت نامعتبر است");
                tasks.change(taskId, state == 1);
                System.out.println("وضعیت تغییر کرد");
            }
            case 11 -> {
                long taskId = id("کار");
                show(tasks.get(taskId));
                String answer = read("حذف شود؟ (بله/خیر)").strip();
                boolean yes = answer.equals("بله") || answer.equalsIgnoreCase("y");
                tasks.delete(taskId, yes);
                System.out.println(yes ? "کار حذف شد" : "حذف لغو شد");
            }
            case 12 -> {
                var rows = tasks.overdue();
                if (rows.isEmpty()) System.out.println("کار عقب‌افتاده‌ای ندارید");
                for (var row : rows) {
                    System.out.print(row.boardName() + " | ");
                    show(row.task());
                }
            }
            default -> System.out.println("گزینه نامعتبر است");
        }
    }

    private void show(Task task) {
        Details d = task.details();
        System.out.println(task.id() + " | " + d.title() + " | " + d.priority() + " | "
                + (d.due() == null ? "بدون مهلت" : d.due()) + " | "
                + (task.done() ? "انجام‌شده" : "انجام‌نشده"));
    }
}
