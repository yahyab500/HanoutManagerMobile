package com.example.hanoutmanager_mobile.ui;

import android.os.Bundle;
import android.view.View;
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
import com.example.hanoutmanager_mobile.model.Customer;
import com.example.hanoutmanager_mobile.model.Sale;
import com.example.hanoutmanager_mobile.util.Format;
import com.example.hanoutmanager_mobile.util.UiUtils;
import com.google.android.material.chip.Chip;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Historique des ventes (toutes ou celles du jour). */
public class SalesFragment extends Fragment {

    private SwipeRefreshLayout swipe;
    private TextView tvEmpty, tvSummary;
    private Chip chipToday;
    private RowAdapter<Sale> adapter;
    private final Map<Integer, String> customerNames = new HashMap<>();

    public SalesFragment() {
        super(R.layout.fragment_sales);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        swipe = view.findViewById(R.id.swipe);
        tvEmpty = view.findViewById(R.id.tv_empty);
        tvSummary = view.findViewById(R.id.tv_summary);
        chipToday = view.findViewById(R.id.chip_today);

        RecyclerView recycler = view.findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        adapter = new RowAdapter<>((s, row) -> SaleRows.bind(s, row, customerNames));
        adapter.setOnItemClick(s -> SaleRows.showDetails(requireContext(), s, customerNames, this::load));
        recycler.setAdapter(adapter);

        chipToday.setOnCheckedChangeListener((b, checked) -> loadSales());
        swipe.setOnRefreshListener(this::load);
        load();
    }

    /** Charge les clients (pour afficher leurs noms) puis les ventes. */
    private void load() {
        swipe.setRefreshing(true);
        ApiClient.get(requireContext()).getCustomers().enqueue(new ApiCallback<List<Customer>>() {
            @Override
            public void onSuccess(List<Customer> data, String message) {
                if (!isAdded()) return;
                customerNames.clear();
                if (data != null) {
                    for (Customer c : data) customerNames.put(c.getId(), c.getNomComplet());
                }
                loadSales();
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                loadSales();
            }
        });
    }

    private void loadSales() {
        swipe.setRefreshing(true);
        ApiCallback<List<Sale>> callback = new ApiCallback<List<Sale>>() {
            @Override
            public void onSuccess(List<Sale> data, String message) {
                if (!isAdded()) return;
                swipe.setRefreshing(false);
                List<Sale> sales = data != null ? new ArrayList<>(data) : new ArrayList<>();
                // Les plus récentes en premier
                Collections.sort(sales, (a, b) -> Integer.compare(b.getId(), a.getId()));
                adapter.submit(sales);

                double total = 0;
                int confirmed = 0;
                for (Sale s : sales) {
                    if (!s.isAnnulee()) {
                        total += s.getMontantTotal();
                        confirmed++;
                    }
                }
                tvSummary.setText(confirmed + " vente(s) • " + Format.money(total));
                tvEmpty.setText("Aucune vente");
                tvEmpty.setVisibility(sales.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                swipe.setRefreshing(false);
                tvEmpty.setText(message);
                tvEmpty.setVisibility(View.VISIBLE);
                UiUtils.toast(requireContext(), message);
            }
        };

        if (chipToday.isChecked()) {
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
            ApiClient.get(requireContext()).getSalesOfDay(today).enqueue(callback);
        } else {
            ApiClient.get(requireContext()).getSales().enqueue(callback);
        }
    }
}
