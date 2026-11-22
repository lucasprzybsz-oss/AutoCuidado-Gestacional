package com.example.autocuidado.callback;
public interface Callback<T> {
    void onSuccess(T result);
    void onError(Exception error);
}
