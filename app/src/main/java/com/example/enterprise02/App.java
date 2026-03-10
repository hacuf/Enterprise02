package com.example.enterprise02;

import android.app.Application;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class App extends Application {
    private static ExecutorService executorService;

    @Override
    public void onCreate() {
        super.onCreate();
        executorService = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r);
            t.setName("DB-Worker-Thread");
            return t;
        });
    }

    public static ExecutorService getExecutor() {
        if (executorService == null || executorService.isShutdown()) {
            throw new IllegalStateException("ExecutorService не инициализирован или остановлен");
        }
        return executorService;
    }

    @SuppressWarnings("unused")
    public static void shutdownExecutor() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(2, java.util.concurrent.TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}