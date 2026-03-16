package com.knowzy.app.utils;

import androidx.annotation.NonNull;

public interface AIResponseCallback {

    void onSuccess(@NonNull String result);

    void onError(@NonNull String error);
}