package com.example.hanoutmanager_mobile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.hanoutmanager_mobile.api.ApiCallback;
import com.example.hanoutmanager_mobile.api.ApiClient;
import com.example.hanoutmanager_mobile.model.Category;
import com.example.hanoutmanager_mobile.model.User;
import com.example.hanoutmanager_mobile.model.request.LoginRequest;
import com.example.hanoutmanager_mobile.util.SessionManager;
import com.example.hanoutmanager_mobile.util.UiUtils;

import java.util.List;

/**
 * Écran de connexion.
 * 1. On enregistre l'adresse du serveur saisie
 * 2. POST /api/auth/login
 * 3. Si OK : on mémorise l'utilisateur et on ouvre MainActivity
 */
public class LoginActivity extends AppCompatActivity {

    private SessionManager session;
    private EditText etServer, etLogin, etPassword;
    private Button btnLogin, btnTest;
    private ProgressBar progress;
    private TextView tvMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);

        // Déjà connecté ? On va directement à l'écran principal
        if (session.isLoggedIn()) {
            openMain();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        UiUtils.applySystemBarsPadding(findViewById(R.id.root), true);

        etServer = findViewById(R.id.et_server);
        etLogin = findViewById(R.id.et_login);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        btnTest = findViewById(R.id.btn_test);
        progress = findViewById(R.id.progress);
        tvMessage = findViewById(R.id.tv_message);

        etServer.setText(session.getBaseUrl());

        btnLogin.setOnClickListener(v -> login());
        btnTest.setOnClickListener(v -> testConnection());
    }

    /** Enregistre l'adresse saisie. Retourne false si elle est invalide. */
    private boolean saveServerUrl() {
        String url = SessionManager.normalizeUrl(UiUtils.text(etServer));
        try {
            okhttp3.HttpUrl.get(url); // lève une exception si l'URL est mal formée
        } catch (IllegalArgumentException e) {
            showMessage("Adresse du serveur invalide : " + url, true);
            return false;
        }
        session.setBaseUrl(url);
        etServer.setText(url);
        return true;
    }

    private void login() {
        String login = UiUtils.text(etLogin);
        String password = etPassword.getText() == null ? "" : etPassword.getText().toString();
        if (login.isEmpty()) { etLogin.setError("Login obligatoire"); return; }
        if (password.isEmpty()) { etPassword.setError("Mot de passe obligatoire"); return; }
        if (!saveServerUrl()) return;

        setLoading(true);
        ApiClient.get(this).login(new LoginRequest(login, password))
                .enqueue(new ApiCallback<User>() {
                    @Override
                    public void onSuccess(User user, String message) {
                        setLoading(false);
                        if (user == null) {
                            showMessage("Réponse inattendue du serveur.", true);
                            return;
                        }
                        session.saveUser(user);
                        openMain();
                    }

                    @Override
                    public void onError(String message) {
                        setLoading(false);
                        showMessage(message, true);
                    }
                });
    }

    /** Appelle GET /api/categories juste pour vérifier que le serveur répond. */
    private void testConnection() {
        if (!saveServerUrl()) return;
        setLoading(true);
        ApiClient.get(this).getCategories().enqueue(new ApiCallback<List<Category>>() {
            @Override
            public void onSuccess(List<Category> data, String message) {
                setLoading(false);
                showMessage("✓ Serveur joignable : " + session.getBaseUrl(), false);
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                showMessage(message, true);
            }
        });
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
        btnTest.setEnabled(!loading);
        if (loading) tvMessage.setVisibility(View.GONE);
    }

    private void showMessage(String message, boolean isError) {
        tvMessage.setText(message);
        tvMessage.setTextColor(ContextCompat.getColor(this,
                isError ? R.color.badge_red : R.color.badge_green));
        tvMessage.setVisibility(View.VISIBLE);
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
