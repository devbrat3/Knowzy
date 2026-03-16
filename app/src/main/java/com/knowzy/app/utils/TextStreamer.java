package com.knowzy.app.utils;

import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

public class TextStreamer {

    private static final Handler handler = new Handler(Looper.getMainLooper());

    public static void stream(TextView view, String text, int delay) {

        if (view == null || text == null) return;

        view.setText("");

        final int length = text.length();

        for (int i = 0; i < length; i++) {

            final int index = i;

            handler.postDelayed(() ->
                            view.append(String.valueOf(text.charAt(index))),
                    (long) delay * i
            );
        }
    }

    public static void instant(TextView view, String text) {

        if (view == null) return;

        handler.post(() -> view.setText(text));
    }
}