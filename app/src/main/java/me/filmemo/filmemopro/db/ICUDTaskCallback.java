package me.filmemo.filmemopro.db;

/**
 * @author Taras Kortunov 2019-03-06
 */
@Deprecated
public interface ICUDTaskCallback<Result> {

    default void onTaskStarted() {

    }

    default void onTaskFinished(Result result) {

    }

}
