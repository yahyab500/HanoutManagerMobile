package com.example.hanoutmanager_mobile.api;

import androidx.annotation.NonNull;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Callback Retrofit simplifié : transforme toutes les réponses en
 * onSuccess(data, message) ou onError(message lisible).
 * Retrofit appelle ces méthodes sur le thread principal (UI) : on peut
 * donc modifier les vues directement dedans.
 */
public abstract class ApiCallback<T> implements Callback<ApiResponse<T>> {

    public abstract void onSuccess(T data, String message);

    public abstract void onError(String message);

    @Override
    public void onResponse(@NonNull Call<ApiResponse<T>> call,
                           @NonNull Response<ApiResponse<T>> response) {
        ApiResponse<T> body = response.body();
        if (!response.isSuccessful() || body == null) {
            onError("Réponse invalide du serveur (HTTP " + response.code() + ")");
            return;
        }
        if (!body.isSuccess()) {
            String msg = body.getMessage();
            onError(msg != null && !msg.isEmpty() ? msg : "Erreur " + body.getStatus());
            return;
        }
        onSuccess(body.getData(), body.getMessage());
    }

    @Override
    public void onFailure(@NonNull Call<ApiResponse<T>> call, @NonNull Throwable t) {
        onError("Impossible de joindre le serveur.\n"
                + "Vérifiez que le backend est lancé et que l'adresse est correcte.\n("
                + t.getClass().getSimpleName() + " : " + t.getMessage() + ")");
    }
}
