package todo.repository;

public class DataError extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DataError(String message) {
        super(message);
    }
}
