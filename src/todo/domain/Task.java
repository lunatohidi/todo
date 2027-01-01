package todo.domain;

import java.time.LocalDate;

public record Task(long id, long boardId, Details details, boolean done) {
    public Task edit(Details next) {
        if (done) throw new Rule("کار انجام‌شده قابل ویرایش نیست");
        return new Task(id, boardId, next, false);
    }

    public Task change(boolean target) {
        if (target == done) throw new Rule("وضعیت فعلی با درخواست یکسان است");
        return new Task(id, boardId, details, target);
    }

    public boolean overdue(LocalDate today) {
        return !done && details.due() != null && details.due().isBefore(today);
    }
}
