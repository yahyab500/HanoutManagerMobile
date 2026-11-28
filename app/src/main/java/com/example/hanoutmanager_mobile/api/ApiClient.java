package com.example.hanoutmanager_mobile.api;

import android.content.Context;

import com.example.hanoutmanager_mobile.util.SessionManager;

import java.util.concurrent.TimeUnit;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Point d'accès unique à l'API.
 * Usage : ApiClient.get(context).getProducts().enqueue(new ApiCallback<...>() {...});
 *
 * L'adresse du serveur est lue dans SessionManager (modifiable sur l'écran de connexion) :
 *  - Émulateur Android Studio : http://10.0.2.2:8081/
 *  - Téléphone sur le même Wi-Fi : http://IP-DU-PC:8081/
 */
public final class ApiClient {

    private static HanoutApi api;
    private static String currentBaseUrl;

    private ApiClient() { }

    public static synchronized HanoutApi get(Context context) {
        String baseUrl = new SessionManager(context).getBaseUrl();

        // On recrée Retrofit seulement si l'adresse du serveur a changé
        if (api == null || !baseUrl.equals(currentBaseUrl)) {
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(20, TimeUnit.SECONDS)
                    .writeTimeout(20, TimeUnit.SECONDS)
                    // Le serveur Java ferme la connexion après chaque réponse
                    .addInterceptor(chain -> chain.proceed(
                            chain.request().newBuilder().header("Connection", "close").build()))
                    .build();

            // disableHtmlEscaping : sinon Gson remplace l'apostrophe de "Huile d'olive" par un code unicode,
            // et le JsonParser maison du backend enregistrerait le texte tel quel.
            Gson gson = new GsonBuilder().disableHtmlEscaping().create();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create(gson))
                    .build();

            api = retrofit.create(HanoutApi.class);
            currentBaseUrl = baseUrl;
        }
        return api;
    }
}
