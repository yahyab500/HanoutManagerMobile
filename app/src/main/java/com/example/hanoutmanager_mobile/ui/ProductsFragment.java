package com.example.hanoutmanager_mobile.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.hanoutmanager_mobile.R;
import com.example.hanoutmanager_mobile.api.ApiCallback;
import com.example.hanoutmanager_mobile.api.ApiClient;
import com.example.hanoutmanager_mobile.model.Category;
import com.example.hanoutmanager_mobile.model.Product;
import com.example.hanoutmanager_mobile.ui.forms.Dialogs;
import com.example.hanoutmanager_mobile.ui.forms.ProductForm;
import com.example.hanoutmanager_mobile.util.Format;
import com.example.hanoutmanager_mobile.util.UiUtils;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Liste des produits avec recherche, filtre par catégorie et filtre "stock bas". */
public class ProductsFragment extends Fragment {

    private SwipeRefreshLayout swipe;
    private TextView tvEmpty;
    private EditText etSearch;
    private Spinner spCategory;
    private Chip chipAlerts;
    private RowAdapter<Product> adapter;

    private final List<Product> allProducts = new ArrayList<>();
    private final List<Category> categories = new ArrayList<>();
    private final Map<Integer, String> categoryNames = new HashMap<>();

    public ProductsFragment() {
        super(R.layout.fragment_products);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        swipe = view.findViewById(R.id.swipe);
        tvEmpty = view.findViewById(R.id.tv_empty);
        etSearch = view.findViewById(R.id.et_search);
        spCategory = view.findViewById(R.id.sp_category);
        chipAlerts = view.findViewById(R.id.chip_alerts);

        RecyclerView recycler = view.findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        adapter = new RowAdapter<>((p, row) -> {
            row.title.setText(p.getNom());
            String cat = categoryNames.get(p.getCategorieId());
            row.subtitle.setText("Code : " + Format.nonNull(p.getCodeBarre())
                    + (cat != null ? "  •  " + cat : "")
                    + "\nAchat : " + Format.money(p.getPrixAchat()));
            row.trailing.setText(Format.money(p.getPrixVente()));
            row.setBadge("Stock : " + p.getStockActuel(),
                    p.isEnAlerte() ? R.color.badge_red : R.color.badge_green);
        });
        adapter.setOnItemClick(p -> ProductForm.show(requireContext(), p, categories, this::load));
        adapter.setOnItemLongClick(this::confirmDelete);
        recycler.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { applyFilters(); }
            @Override public void afterTextChanged(Editable s) { }
        });
        chipAlerts.setOnCheckedChangeListener((button, checked) -> applyFilters());
        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                applyFilters();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        view.findViewById(R.id.fab).setOnClickListener(v ->
                ProductForm.show(requireContext(), null, categories, this::load));

        swipe.setOnRefreshListener(this::load);
        load();
    }

    /** Charge d'abord les catégories, puis les produits. */
    private void load() {
        swipe.setRefreshing(true);
        ApiClient.get(requireContext()).getCategories().enqueue(new ApiCallback<List<Category>>() {
            @Override
            public void onSuccess(List<Category> data, String message) {
                if (!isAdded()) return;
                categories.clear();
                categoryNames.clear();
                if (data != null) categories.addAll(data);
                for (Category c : categories) categoryNames.put(c.getId(), c.getLibelle());
                setupCategorySpinner();
                loadProducts();
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                // On affiche quand même les produits, sans noms de catégories
                loadProducts();
            }
        });
    }

    private void loadProducts() {
        ApiClient.get(requireContext()).getProducts().enqueue(new ApiCallback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> data, String message) {
                if (!isAdded()) return;
                swipe.setRefreshing(false);
                allProducts.clear();
                if (data != null) allProducts.addAll(data);
                applyFilters();
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                swipe.setRefreshing(false);
                showEmpty(message);
                UiUtils.toast(requireContext(), message);
            }
        });
    }

    private void setupCategorySpinner() {
        int previous = spCategory.getSelectedItemPosition();
        List<String> labels = new ArrayList<>();
        labels.add("Toutes les catégories");
        for (Category c : categories) labels.add(c.getLibelle());
        spCategory.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, labels));
        if (previous > 0 && previous < labels.size()) spCategory.setSelection(previous);
    }

    private void applyFilters() {
        if (adapter == null) return;
        String query = UiUtils.text(etSearch).toLowerCase(Locale.ROOT);
        int catPos = spCategory.getSelectedItemPosition();
        Integer categoryId = (catPos > 0 && catPos - 1 < categories.size())
                ? categories.get(catPos - 1).getId() : null;
        boolean onlyAlerts = chipAlerts.isChecked();

        List<Product> filtered = new ArrayList<>();
        for (Product p : allProducts) {
            String name = Format.nonNull(p.getNom()).toLowerCase(Locale.ROOT);
            String code = Format.nonNull(p.getCodeBarre()).toLowerCase(Locale.ROOT);
            if (!query.isEmpty() && !name.contains(query) && !code.contains(query)) continue;
            if (categoryId != null && p.getCategorieId() != categoryId) continue;
            if (onlyAlerts && !p.isEnAlerte()) continue;
            filtered.add(p);
        }
        adapter.submit(filtered);
        if (filtered.isEmpty()) {
            showEmpty(allProducts.isEmpty() ? "Aucun produit.\nAppuyez sur + pour en ajouter."
                    : "Aucun produit ne correspond aux filtres.");
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    private void showEmpty(String message) {
        tvEmpty.setText(message);
        tvEmpty.setVisibility(View.VISIBLE);
    }

    private void confirmDelete(Product p) {
        Dialogs.confirm(requireContext(), "Supprimer le produit",
                "Supprimer « " + p.getNom() + " » ?", "Supprimer", () ->
                        ApiClient.get(requireContext()).deleteProduct(p.getId())
                                .enqueue(new ApiCallback<Object>() {
                                    @Override
                                    public void onSuccess(Object data, String message) {
                                        if (!isAdded()) return;
                                        UiUtils.toast(requireContext(), message);
                                        load();
                                    }

                                    @Override
                                    public void onError(String message) {
                                        if (!isAdded()) return;
                                        UiUtils.toast(requireContext(), message);
                                    }
                                }));
    }
}
