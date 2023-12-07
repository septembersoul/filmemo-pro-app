package me.filmemo.filmemopro.async;
/*
 * Created by Taras Kortunov on 30.11.2023.
 */

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskRunner {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    public interface TaskListener<Result> {
        void onTaskPreExecute();
        void onTaskComplete(Result result);
        void onTaskError(Throwable exception);
    }

    public <Result> void executeAsync(@NonNull final Callable<Result> task, @Nullable final TaskListener<Result> listener) {
        executor.execute(() -> {
            if (listener != null)
                handler.post(listener::onTaskPreExecute);
            try {
                final Result result = task.call();
                if (listener != null)
                    handler.post(() -> listener.onTaskComplete(result));
            } catch (Exception ex) {
                if (listener != null)
                    handler.post(() -> listener.onTaskError(ex));
            }
        });
    }

    public void shutdown() {
        if (!executor.isShutdown()) {
            executor.shutdownNow();
        }
    }

}
