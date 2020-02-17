package me.filmemo.filmemopro;

public class ReadOnlyStorageException extends Exception {

    public ReadOnlyStorageException() {
        super();
    }

    public ReadOnlyStorageException(String message) {
        super(message);
    }

    public ReadOnlyStorageException(String message, Throwable cause) {
        super(message, cause);
    }

    public ReadOnlyStorageException(Throwable cause) {
        super(cause);
    }

}
