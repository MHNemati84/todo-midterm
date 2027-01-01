package todo.model;

public enum Priority {
    LOW("کم"), MEDIUM("متوسط"), HIGH("زیاد");

    public final String label;
    Priority(String label) { this.label = label; }

    public static Priority parse(String input) {
        return switch (Rule.trim(input)) {
            case "1", "۱", "کم" -> LOW;
            case "2", "۲", "متوسط" -> MEDIUM;
            case "3", "۳", "زیاد" -> HIGH;
            default -> throw new Rule("اولویت نامعتبر است.");
        };
    }
}
