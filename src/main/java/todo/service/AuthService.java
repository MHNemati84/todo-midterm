package todo.service;

import todo.model.*;

public final class AuthService {
    private final Memory db;
    private User current;

    AuthService(Memory db) { this.db = db; }

    public void register(String name, String raw) {
        requireGuest();
        String key = Rule.trim(name);
        if (key.isEmpty()) throw new Rule("نام کاربری الزامی است.");
        if (db.users.containsKey(key)) throw new Rule("نام کاربری تکراری است.");
        PasswordHash hash = PasswordHash.create(raw);
        db.users.put(key, new User(db.nextUser++, key, hash));
    }

    public void login(String name, String raw) {
        requireGuest();
        User user = db.users.get(Rule.trim(name));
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
