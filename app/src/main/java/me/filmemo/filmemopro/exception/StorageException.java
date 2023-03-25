package me.filmemo.filmemopro.exception;
/*
 * Created by Taras Kortunov on 11.02.2023.
 */

public class StorageException extends Exception {

    public StorageException() {
        super();
    }

    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }

    public StorageException(Throwable cause) {
        super(cause);
    }

}
