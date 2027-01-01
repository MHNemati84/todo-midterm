package todo.service;

/** A storage failure, distinct from an absent result or a domain rejection. */
public final class DataAccessException extends RuntimeException {
    public DataAccessException(String detail) { super(detail); }
    public DataAccessException(String detail, Throwable cause) { super(detail, cause); }
}
