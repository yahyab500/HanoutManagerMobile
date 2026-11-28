package com.example.hanoutmanager_mobile.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.hanoutmanager_mobile.R;
import com.example.hanoutmanager_mobile.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

/**
 * Base commune aux écrans "liste simple" (Catégories, Fournisseurs, Utilisateurs) :
 * barre d'outils avec retour, liste, tirer pour rafraîchir, bouton +.
 * Chaque sous-classe n'écrit que ce qui lui est propre.
 */
public abstract class BaseListActivity<T> extends AppCompatActivity {

    protected SwipeRefreshLayout swipe;
    protected TextView tvEmpty;
    protected RowAdapter<T> adapter;

    protected abstract String getScreenTitle();

    protected abstract void bindRow(T item, RowAdapter.Row row);

    protected abstract void load();

    protected abstract void onAddClicked();

    protected abstract void onItemClicked(T item);

    protected abstract void onItemLongClicked(T item);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_list);
        UiUtils.applySystemBarsPadding(findViewById(R.id.root), true);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getScreenTitle());
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        swipe = findViewById(R.id.swipe);
        tvEmpty = findViewById(R.id.tv_empty);

        RecyclerView recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        adapter = new RowAdapter<>(this::bindRow);
        adapter.setOnItemClick(this::onItemClicked);
        adapter.setOnItemLongClick(this::onItemLongClicked);
        recycler.setAdapter(adapter);

        findViewById(R.id.fab).setOnClickListener(v -> onAddClicked());
        swipe.setOnRefreshListener(this::load);
        load();
    }

    /** À appeler quand les données sont arrivées. */
    protected void showItems(List<T> items, String emptyMessage) {
        swipe.setRefreshing(false);
        adapter.submit(items);
        tvEmpty.setText(emptyMessage);
        tvEmpty.setVisibility(items == null || items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    protected void showError(String message) {
        swipe.setRefreshing(false);
        tvEmpty.setText(message);
        tvEmpty.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
        UiUtils.toast(this, message);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
