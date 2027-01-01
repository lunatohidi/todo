package todo.service;

import todo.repository.UserRepository;
import todo.domain.*;

public class Accounts {
    private final UserRepository users;
    private User current;

    public Accounts(UserRepository users) {
        this.users = users;
    }

    public void register(String input, String password) {
        String name = Rule.text(input, Integer.MAX_VALUE, "نام کاربری");
        if (users.find(name).isPresent()) throw new Rule("نام کاربری تکراری است");
        User user = new User(users.nextId(), name, Password.hash(password));
        users.add(user);
    }

    public void login(String name, String password) {
        if (current != null) throw new Rule("ابتدا از حساب خارج شوید");
        User user = users.find(name.strip()).orElse(null);
        if (user == null || !user.password().matches(password))
            throw new Rule("نام کاربری یا رمز عبور اشتباه است");
        current = user;
    }

    public void logout() {
        userId();
        current = null;
    }

    public boolean signedIn() {
        return current != null;
    }

    public long userId() {
        if (!signedIn()) throw new Rule("ابتدا وارد حساب شوید");
        return current.id();
    }
}
