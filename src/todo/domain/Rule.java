package todo.domain;

public final class Rule extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public Rule(String message) { super(message); }

    public static Rule missing() { return new Rule("مورد یافت نشد"); }

    public static String text(String input, int max, String label) {
        String value = input == null ? "" : input.strip();
        if (value.isEmpty() || value.codePointCount(0, value.length()) > max)
            throw new Rule(label + " نامعتبر است");
        return value;
    }
}
