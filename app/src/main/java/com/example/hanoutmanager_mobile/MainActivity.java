package com.example.hanoutmanager_mobile;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.hanoutmanager_mobile.model.User;
import com.example.hanoutmanager_mobile.ui.CashierFragment;
import com.example.hanoutmanager_mobile.ui.CategoriesActivity;
import com.example.hanoutmanager_mobile.ui.CustomersFragment;
import com.example.hanoutmanager_mobile.ui.DashboardFragment;
import com.example.hanoutmanager_mobile.ui.ProductsFragment;
import com.example.hanoutmanager_mobile.ui.SalesFragment;
import com.example.hanoutmanager_mobile.ui.SuppliersActivity;
import com.example.hanoutmanager_mobile.ui.UsersActivity;
import com.example.hanoutmanager_mobile.ui.forms.Dialogs;
import com.example.hanoutmanager_mobile.util.SessionManager;
import com.example.hanoutmanager_mobile.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Écran principal : barre d'outils en haut, navigation en bas,
 * et un fragment (Accueil, Produits, Caisse, Ventes, Clients) au milieu.
 */
public class MainActivity extends AppCompatActivity {

    private SessionManager session;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
        User user = session.getUser();
        if (user == null) {
            goToLogin();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        UiUtils.applySystemBarsPadding(findViewById(R.id.root), false);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setSubtitle(user.getNomComplet() + " • " + session.getBaseUrl());

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            showFragment(item.getItemId());
            return true;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_dashboard);
        }
    }

    private void showFragment(int itemId) {
        Fragment fragment;
        String title;
        if (itemId == R.id.nav_products) {
            fragment = new ProductsFragment();
            title = "Produits";
        } else if (itemId == R.id.nav_cashier) {
            fragment = new CashierFragment();
            title = "Caisse";
        } else if (itemId == R.id.nav_sales) {
            fragment = new SalesFragment();
            title = "Ventes";
        } else if (itemId == R.id.nav_customers) {
            fragment = new CustomersFragment();
            title = "Clients";
        } else {
            fragment = new DashboardFragment();
            title = "Tableau de bord";
        }
        if (getSupportActionBar() != null) getSupportActionBar().setTitle(title);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    // ── Menu ⋮ en haut à droite ──
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        User user = session.getUser();
        // Seul le vendeur principal gère les comptes utilisateurs
        menu.findItem(R.id.action_users).setVisible(user != null && user.isVendeurPrincipal());
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_categories) {
            startActivity(new Intent(this, CategoriesActivity.class));
            return true;
        } else if (id == R.id.action_suppliers) {
            startActivity(new Intent(this, SuppliersActivity.class));
            return true;
        } else if (id == R.id.action_users) {
            startActivity(new Intent(this, UsersActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            Dialogs.confirm(this, "Déconnexion", "Voulez-vous vous déconnecter ?",
                    "Se déconnecter", () -> {
                        session.logout();
                        goToLogin();
                    });
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void goToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
