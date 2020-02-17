package me.filmemo.filmemopro.model;

/**
 * @author Taras Kortunov 2019-03-06
 */
public interface IViewModelListener<T> {

    void onWorkStarted();

    void onWorkFinished(T result);

}
