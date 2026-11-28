package com.example.hanoutmanager_mobile.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.hanoutmanager_mobile.R;
import com.example.hanoutmanager_mobile.api.ApiCallback;
import com.example.hanoutmanager_mobile.api.ApiClient;
import com.example.hanoutmanager_mobile.model.DashboardData;
import com.example.hanoutmanager_mobile.model.MonthRevenue;
import com.example.hanoutmanager_mobile.model.Product;
import com.example.hanoutmanager_mobile.model.User;
import com.example.hanoutmanager_mobile.util.Format;
import com.example.hanoutmanager_mobile.util.SessionManager;
import com.example.hanoutmanager_mobile.util.UiUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

/** Tableau de bord : chiffres du jour, du mois, graphique 7 jours, top produits. */
public class DashboardFragment extends Fragment {

    private SwipeRefreshLayout swipe;
    private View statRevenue, statSales, statAlerts, statDebts, statMonth;
    private BarChartView chart;
    private RowAdapter<Product> topAdapter;
    private int pendingCalls = 0;

    public DashboardFragment() {
        super(R.layout.fragment_dashboard);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        swipe = view.findViewById(R.id.swipe);
        statRevenue = view.findViewById(R.id.stat_revenue);
        statSales = view.findViewById(R.id.stat_sales);
        statAlerts = view.findViewById(R.id.stat_alerts);
        statDebts = view.findViewById(R.id.stat_debts);
        statMonth = view.findViewById(R.id.stat_month);
        chart = view.findViewById(R.id.chart);

        User user = new SessionManager(requireContext()).getUser();
        TextView greeting = view.findViewById(R.id.tv_greeting);
        greeting.setText("Bonjour " + (user != null ? user.getPrenom() : "") + " 👋");

        setStat(statRevenue, "CA du jour", "—");
        setStat(statSales, "Ventes du jour", "—");
        setStat(statAlerts, "Produits en alerte", "—");
        setStat(statDebts, "Dettes clients", "—");
        setStat(statMonth, "Chiffre d'affaires du mois", "—");

        RecyclerView rvTop = view.findViewById(R.id.rv_top);
        rvTop.setLayoutManager(new LinearLayoutManager(requireContext()));
        topAdapter = new RowAdapter<>((p, row) -> {
            row.title.setText(p.getNom());
            row.subtitle.setText("Stock : " + p.getStockActuel());
            row.trailing.setText(Format.money(p.getPrixVente()));
        });
        rvTop.setAdapter(topAdapter);

        swipe.setOnRefreshListener(this::load);
        load();
    }

    private void setStat(View card, String label, String value) {
        ((TextView) card.findViewById(R.id.stat_label)).setText(label);
        ((TextView) card.findViewById(R.id.stat_value)).setText(value);
    }

    private void load() {
        swipe.setRefreshing(true);
        pendingCalls = 3;

        ApiClient.get(requireContext()).getDashboard().enqueue(new ApiCallback<DashboardData>() {
            @Override
            public void onSuccess(DashboardData d, String message) {
                if (!isAdded() || d == null) { done(); return; }
                setStat(statRevenue, "CA du jour", Format.money(d.getCaJour()));
                setStat(statSales, "Ventes du jour", String.valueOf(d.getNbVentesJour()));
                setStat(statAlerts, "Produits en alerte", String.valueOf(d.getNbProduitsEnAlerte()));
                setStat(statDebts, "Dettes clients", Format.money(d.getTotalDettesClients()));
                topAdapter.submit(d.getTopProduits());
                done();
            }

            @Override
            public void onError(String message) {
                showError(message);
            }
        });

        Calendar now = Calendar.getInstance();
        int month = now.get(Calendar.MONTH) + 1; // Calendar.MONTH commence à 0
        int year = now.get(Calendar.YEAR);
        ApiClient.get(requireContext()).getMonthRevenue(month, year).enqueue(new ApiCallback<MonthRevenue>() {
            @Override
            public void onSuccess(MonthRevenue data, String message) {
                if (!isAdded() || data == null) { done(); return; }
                setStat(statMonth, "Chiffre d'affaires du mois (" + month + "/" + year + ")",
                        Format.money(data.getCaMois()));
                done();
            }

            @Override
            public void onError(String message) {
                showError(message);
            }
        });

        ApiClient.get(requireContext()).getSalesChart().enqueue(new ApiCallback<Map<String, Double>>() {
            @Override
            public void onSuccess(Map<String, Double> data, String message) {
                if (!isAdded() || data == null) { done(); return; }
                List<String> labels = new ArrayList<>();
                List<Double> values = new ArrayList<>();
                for (Map.Entry<String, Double> e : data.entrySet()) {
                    String date = e.getKey(); // "2026-11-15" -> "15/11"
                    labels.add(date.length() >= 10 ? date.substring(8, 10) + "/" + date.substring(5, 7) : date);
                    values.add(e.getValue() != null ? e.getValue() : 0.0);
                }
                chart.setData(labels, values);
                done();
            }

            @Override
            public void onError(String message) {
                showError(message);
            }
        });
    }

    private void done() {
        pendingCalls--;
        if (pendingCalls <= 0 && swipe != null) swipe.setRefreshing(false);
    }

    private void showError(String message) {
        if (!isAdded()) return;
        done();
        UiUtils.toast(requireContext(), message);
    }
}
