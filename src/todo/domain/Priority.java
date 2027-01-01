package todo.domain;

public enum Priority {
    LOW("کم"), MEDIUM("متوسط"), HIGH("زیاد");

    private final String label;
    Priority(String label) { this.label = label; }
    @Override public String toString() { return label; }

    static Priority parse(String input) {
        for (Priority level : values())
            if (level.label.equals(input == null ? "" : input.strip())) return level;
        throw new Rule("اولویت نامعتبر است");
    }
}
