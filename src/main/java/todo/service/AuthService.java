package todo.service;

import todo.model.*;
import todo.repository.UserRepository;

public final class AuthService implements Session {
    private final UserRepository users;
    private User current;

    public AuthService(UserRepository users) { this.users = users; }

    public void register(String name, String raw) {
        requireGuest();
        String key = Rule.trim(name);
        if (key.isEmpty()) throw new Rule("نام کاربری الزامی است.");
        if (users.findByName(key).isPresent()) throw new Rule("نام کاربری تکراری است.");
        PasswordHash hash = PasswordHash.create(raw);
        users.insert(new User(users.nextId(), key, hash));
    }

    public void login(String name, String raw) {
        requireGuest();
        User user = users.findByName(Rule.trim(name)).orElse(null);
        if (user == null || !user.matches(raw))
            throw new Rule("نام کاربری یا رمز عبور نادرست است.");
        current = user;
    }

    public void logout() {
        requireUser();
        current = null;
    }

    public boolean signedIn() { return current != null; }

    public long requireUser() {
        if (current == null) throw new Rule("ابتدا وارد حساب شوید.");
        return current.id();
    }

    private void requireGuest() {
        if (signedIn()) throw new Rule("ابتدا از حساب خارج شوید.");
    }
}
