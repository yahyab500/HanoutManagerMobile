package com.example.hanoutmanager_mobile.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.hanoutmanager_mobile.R;
import com.example.hanoutmanager_mobile.api.ApiCallback;
import com.example.hanoutmanager_mobile.api.ApiClient;
import com.example.hanoutmanager_mobile.model.Customer;
import com.example.hanoutmanager_mobile.model.DebtSettlement;
import com.example.hanoutmanager_mobile.model.Sale;
import com.example.hanoutmanager_mobile.model.request.DebtPaymentRequest;
import com.example.hanoutmanager_mobile.ui.forms.CustomerForm;
import com.example.hanoutmanager_mobile.ui.forms.Dialogs;
import com.example.hanoutmanager_mobile.util.Format;
import com.example.hanoutmanager_mobile.util.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Fiche d'un client : infos, dette, règlements et historique d'achats. */
public class CustomerDetailActivity extends AppCompatActivity {

    public static final String EXTRA_CUSTOMER_ID = "customer_id";

    private int customerId;
    private Customer customer;

    private SwipeRefreshLayout swipe;
    private TextView tvName, tvContact, tvNoSettlements, tvNoSales;
    private View statDebt, statAvailable, statLimit, statTransactions;
    private RowAdapter<DebtSettlement> settlementAdapter;
    private RowAdapter<Sale> salesAdapter;
    private final Map<Integer, String> customerNames = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_customer_detail);
        UiUtils.applySystemBarsPadding(findViewById(R.id.root), true);

        customerId = getIntent().getIntExtra(EXTRA_CUSTOMER_ID, -1);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Fiche client");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        swipe = findViewById(R.id.swipe);
        tvName = findViewById(R.id.tv_name);
        tvContact = findViewById(R.id.tv_contact);
        tvNoSettlements = findViewById(R.id.tv_no_settlements);
        tvNoSales = findViewById(R.id.tv_no_sales);
        statDebt = findViewById(R.id.stat_debt);
        statAvailable = findViewById(R.id.stat_available);
        statLimit = findViewById(R.id.stat_limit);
        statTransactions = findViewById(R.id.stat_transactions);

        RecyclerView rvSettlements = findViewById(R.id.rv_settlements);
        rvSettlements.setLayoutManager(new LinearLayoutManager(this));
        settlementAdapter = new RowAdapter<>((s, row) -> {
            row.title.setText("Versement : " + Format.money(s.getMontantVerse()));
            row.subtitle.setText(Format.nonNull(s.getDateReglement()));
            row.trailing.setText("Reste " + Format.money(s.getReste()));
        });
        rvSettlements.setAdapter(settlementAdapter);

        RecyclerView rvSales = findViewById(R.id.rv_sales);
        rvSales.setLayoutManager(new LinearLayoutManager(this));
        salesAdapter = new RowAdapter<>((s, row) -> SaleRows.bind(s, row, customerNames));
        salesAdapter.setOnItemClick(s -> SaleRows.showDetails(this, s, customerNames, this::load));
        rvSales.setAdapter(salesAdapter);

        findViewById(R.id.btn_pay).setOnClickListener(v -> payDebt());
        findViewById(R.id.btn_edit).setOnClickListener(v -> {
            if (customer != null) CustomerForm.show(this, customer, this::load);
        });
        findViewById(R.id.btn_delete).setOnClickListener(v -> deleteCustomer());

        swipe.setOnRefreshListener(this::load);
        load();
    }

    private void setStat(View card, String label, String value) {
        ((TextView) card.findViewById(R.id.stat_label)).setText(label);
        ((TextView) card.findViewById(R.id.stat_value)).setText(value);
    }

    private void load() {
        swipe.setRefreshing(true);
        ApiClient.get(this).getCustomer(customerId).enqueue(new ApiCallback<Customer>() {
            @Override
            public void onSuccess(Customer c, String message) {
                swipe.setRefreshing(false);
                if (c == null) return;
                customer = c;
                customerNames.put(c.getId(), c.getNomComplet());
                showCustomer(c);
            }

            @Override
            public void onError(String message) {
                swipe.setRefreshing(false);
                UiUtils.toast(CustomerDetailActivity.this, message);
            }
        });

        ApiClient.get(this).getSettlements(customerId).enqueue(new ApiCallback<List<DebtSettlement>>() {
            @Override
            public void onSuccess(List<DebtSettlement> data, String message) {
                List<DebtSettlement> list = data != null ? new ArrayList<>(data) : new ArrayList<>();
                Collections.sort(list, (a, b) -> Integer.compare(b.getId(), a.getId()));
                settlementAdapter.submit(list);
                tvNoSettlements.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                tvNoSettlements.setText(message);
                tvNoSettlements.setVisibility(View.VISIBLE);
            }
        });

        ApiClient.get(this).getSalesOfCustomer(customerId).enqueue(new ApiCallback<List<Sale>>() {
            @Override
            public void onSuccess(List<Sale> data, String message) {
                List<Sale> list = data != null ? data : new ArrayList<>();
                salesAdapter.submit(list);
                tvNoSales.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                tvNoSales.setText(message);
                tvNoSales.setVisibility(View.VISIBLE);
            }
        });
    }

    private void showCustomer(Customer c) {
        tvName.setText(c.getNomComplet());
        StringBuilder contact = new StringBuilder();
        appendLine(contact, "📞 ", c.getTelephone());
        appendLine(contact, "✉ ", c.getEmail());
        appendLine(contact, "📍 ", c.getAdresse());
        tvContact.setText(contact.length() > 0 ? contact.toString() : "Aucune coordonnée");

        setStat(statDebt, "Dette actuelle", Format.money(c.getDetteTotale()));
        setStat(statAvailable, "Crédit disponible", Format.money(c.getCreditDisponible()));
        setStat(statLimit, "Limite de crédit", Format.money(c.getLimiteCredit()));
        setStat(statTransactions, "Transactions", String.valueOf(c.getNombreTransactions()));
    }

    private void appendLine(StringBuilder sb, String prefix, String value) {
        if (value == null || value.trim().isEmpty()) return;
        if (sb.length() > 0) sb.append('\n');
        sb.append(prefix).append(value);
    }

    private void payDebt() {
        if (customer == null) return;
        if (customer.getDetteTotale() <= 0) {
            UiUtils.toast(this, "Ce client n'a aucune dette.");
            return;
        }
        Dialogs.askText(this, "Régler une dette",
                "Montant versé (max " + Format.money(customer.getDetteTotale()) + ")",
                Format.plain(customer.getDetteTotale()), true, (text, dialog) -> {
                    double amount = Format.parseDouble(text, -1);
                    if (amount <= 0 || amount > customer.getDetteTotale()) {
                        UiUtils.toast(this, "Montant invalide (entre 0 et "
                                + Format.money(customer.getDetteTotale()) + ")");
                        return;
                    }
                    ApiClient.get(this).payDebt(customerId, new DebtPaymentRequest(amount))
                            .enqueue(new ApiCallback<Object>() {
                                @Override
                                public void onSuccess(Object data, String message) {
                                    dialog.dismiss();
                                    UiUtils.toast(CustomerDetailActivity.this, message);
                                    load();
                                }

                                @Override
                                public void onError(String message) {
                                    UiUtils.toast(CustomerDetailActivity.this, message);
                                }
                            });
                });
    }

    private void deleteCustomer() {
        if (customer == null) return;
        Dialogs.confirm(this, "Supprimer le client",
                "Supprimer « " + customer.getNomComplet() + " » ?", "Supprimer", () ->
                        ApiClient.get(this).deleteCustomer(customerId).enqueue(new ApiCallback<Object>() {
                            @Override
                            public void onSuccess(Object data, String message) {
                                UiUtils.toast(CustomerDetailActivity.this, message);
                                finish();
                            }

                            @Override
                            public void onError(String message) {
                                UiUtils.toast(CustomerDetailActivity.this, message);
                            }
                        }));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
