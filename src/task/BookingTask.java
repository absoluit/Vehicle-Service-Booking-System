package task;

import javafx.application.Platform;
import service.BookingException;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class BookingTask<T> implements Runnable {
    private final Callable<T> work;
    private final Consumer<T> onSuccess;
    private final Consumer<String> onError;

    public BookingTask(Callable<T> work, Consumer<T> onSuccess, Consumer<String> onError) {
        this.work = work;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    public void run() {
        try {
            T result = work.call();
            Platform.runLater(() -> onSuccess.accept(result));
        } catch (Exception e) {
            String message = e instanceof BookingException
                    ? e.getMessage()
                    : "Something went wrong. Please try again.";
            e.printStackTrace();
            Platform.runLater(() -> onError.accept(message));
        }
    }
}
