package todo.domain;

public record Board(long id, long ownerId, String name) {
    public static Board named(long id, long ownerId, String name) {
        return new Board(id, ownerId, Rule.text(name, 40, "نام فهرست"));
    }
}
