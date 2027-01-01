package todo.model;

/** A rejected operation, safe to describe to the CLI user. */
public final class Rule extends RuntimeException {
    public Rule(String message) { super(message); }

    public static Rule missing() { return new Rule("مورد یافت نشد"); }

    public static String trim(String input) {
        return input == null ? "" : input.replaceAll("(?U)^\\s+|\\s+$", "");
    }

    static String bounded(String input, int max, String field) {
        String value = trim(input);
        if (value.isEmpty() || value.codePointCount(0, value.length()) > max)
            throw new Rule(field + " باید بین ۱ و " + max + " نویسه باشد.");
        return value;
    }
}
