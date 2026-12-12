package com.example.davidalfa.AI;

public interface GeminiCallback {
    public void onSuccess(String result);
    public void onFailure(Throwable error);
}
