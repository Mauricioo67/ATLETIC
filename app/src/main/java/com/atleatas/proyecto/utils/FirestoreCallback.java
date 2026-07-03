package com.atleatas.proyecto.utils;

public interface FirestoreCallback<T> {
    void onSuccess(T result);
    void onError(Exception e);
}
