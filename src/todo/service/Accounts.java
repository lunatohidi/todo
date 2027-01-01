package todo.service;

import java.util.*;
import todo.domain.*;

public class Accounts {
    private final Map<String, User> users = new HashMap<>();
    private User current;

    public void register(String input, String password) {
        String name = Rule.text(input, Integer.MAX_VALUE, "نام کاربری");
        if (users.containsKey(name)) throw new Rule("نام کاربری تکراری است");
        User user = new User(users.size() + 1L, name, Password.hash(password));
        users.put(name, user);
    }

    public void login(String name, String password) {
        if (current != null) throw new Rule("ابتدا از حساب خارج شوید");
        User user = users.get(name.strip());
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
