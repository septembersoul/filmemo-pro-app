package me.filmemo.filmemopro.db;
/*
 * Created by Taras Kortunov on 2018-10-03.
 */

/**
 * @author OneDX LLC
 */
public class DbResult {

    public static final int STATUS_SUCCESS = 0;
    public static final int STATUS_ERROR = 1;

    private int status;
    private String message = "";

    public DbResult() {
    }

    public DbResult(int status, String message) {
        this.status = status;
        this.message = message;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
