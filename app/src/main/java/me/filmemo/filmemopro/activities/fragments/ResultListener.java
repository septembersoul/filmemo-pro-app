package me.filmemo.filmemopro.activities.fragments;
/*
 * Created by Taras Kortunov on 30.11.2023.
 */

@FunctionalInterface
public interface ResultListener<T> {

    void onResult(T data);

}
