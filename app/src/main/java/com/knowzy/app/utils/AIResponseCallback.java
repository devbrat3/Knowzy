package com.knowzy.app.utils;

public interface AIResponseCallback {

    void onSuccess(String result);

    void onError(String error);
}