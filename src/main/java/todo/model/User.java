package todo.model;

public record User(long id, String username, PasswordHash password) {
    public User {
        username = Rule.trim(username);
        if (username.isEmpty()) throw new Rule("نام کاربری الزامی است.");
        java.util.Objects.requireNonNull(password);
    }

    public boolean matches(String raw) { return password.matches(raw); }
}
