package com.knowzy.app.utils;

import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

public class TextStreamer {

    private static final Handler handler = new Handler(Looper.getMainLooper());

    // Used to cancel previous streaming when new one starts
    private static Runnable currentRunnable;

    public static void stream(TextView view, String text, int delay) {

        if (view == null || text == null || text.isEmpty()) return;

        // Cancel any previous streaming
        stop();

        StringBuilder builder = new StringBuilder();
        view.setText("");

        final int length = text.length();

        currentRunnable = new Runnable() {

            int index = 0;

            @Override
            public void run() {

                if (index < length) {

                    builder.append(text.charAt(index));
                    view.setText(builder.toString());

                    index++;

                    handler.postDelayed(this, delay);

                }
            }
        };

        handler.post(currentRunnable);
    }

    public static void instant(TextView view, String text) {

        stop();

        if (view == null) return;

        handler.post(() -> view.setText(text));
    }

    public static void stop() {

        if (currentRunnable != null) {
            handler.removeCallbacks(currentRunnable);
            currentRunnable = null;
        }
    }
}