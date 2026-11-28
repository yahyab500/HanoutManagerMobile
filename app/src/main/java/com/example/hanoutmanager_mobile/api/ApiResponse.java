package com.example.hanoutmanager_mobile.api;

/**
 * Enveloppe commune à TOUTES les réponses du backend :
 *   {"status":200,"message":"Succès","data":...}
 * ⚠ Le backend répond toujours avec le code HTTP 200 :
 * le vrai résultat est dans le champ "status" du JSON.
 */
public class ApiResponse<T> {
    private int status;
    private String message;
    private T data;

    public int getStatus() { return status; }
    public String getMessage() { return message; }
    public T getData() { return data; }

    public boolean isSuccess() {
        return status >= 200 && status < 300;
    }
}
