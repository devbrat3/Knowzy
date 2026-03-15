package com.knowzy.app.utils;

import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

public class TextStreamer {

    public static void stream(TextView view, String text, int delay){

        Handler handler = new Handler(Looper.getMainLooper());

        view.setText("");

        for(int i = 0; i < text.length(); i++){

            int index = i;

            handler.postDelayed(() -> {

                view.append(String.valueOf(text.charAt(index)));

            }, delay * i);
        }
    }
}