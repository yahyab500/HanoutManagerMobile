package com.example.hanoutmanager_mobile.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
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
import com.example.hanoutmanager_mobile.ui.forms.CustomerForm;
import com.example.hanoutmanager_mobile.util.Format;
import com.example.hanoutmanager_mobile.util.UiUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Liste des clients et de leurs dettes. */
public class CustomersFragment extends Fragment {

    private SwipeRefreshLayout swipe;
    private TextView tvEmpty, tvSummary;
    private EditText etSearch;
    private RowAdapter<Customer> adapter;
    private final List<Customer> allCustomers = new ArrayList<>();

    public CustomersFragment() {
        super(R.layout.fragment_customers);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        swipe = view.findViewById(R.id.swipe);
        tvEmpty = view.findViewById(R.id.tv_empty);
        tvSummary = view.findViewById(R.id.tv_summary);
        etSearch = view.findViewById(R.id.et_search);

        RecyclerView recycler = view.findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        adapter = new RowAdapter<>((c, row) -> {
            row.title.setText(c.getNomComplet());
            String phone = Format.nonNull(c.getTelephone());
            row.subtitle.setText((phone.isEmpty() ? "Pas de téléphone" : phone)
                    + "  •  Limite : " + Format.money(c.getLimiteCredit()));
            row.trailing.setText(Format.money(c.getDetteTotale()));
            if (c.getDetteTotale() > 0) {
                boolean nearLimit = c.getCreditDisponible() <= c.getLimiteCredit() * 0.1;
                row.setBadge("Dette", nearLimit ? R.color.badge_red : R.color.badge_orange);
            } else {
                row.setBadge("À jour", R.color.badge_green);
            }
        });
        adapter.setOnItemClick(c -> {
            Intent intent = new Intent(requireContext(), CustomerDetailActivity.class);
            intent.putExtra(CustomerDetailActivity.EXTRA_CUSTOMER_ID, c.getId());
            startActivity(intent);
        });
        recycler.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { applyFilter(); }
            @Override public void afterTextChanged(Editable s) { }
        });
        view.findViewById(R.id.fab).setOnClickListener(v ->
                CustomerForm.show(requireContext(), null, this::load));
        swipe.setOnRefreshListener(this::load);
    }

    @Override
    public void onResume() {
        super.onResume();
        load(); // recharge au retour de la fiche client (dette modifiée...)
    }

    private void load() {
        swipe.setRefreshing(true);
        ApiClient.get(requireContext()).getCustomers().enqueue(new ApiCallback<List<Customer>>() {
            @Override
            public void onSuccess(List<Customer> data, String message) {
                if (!isAdded()) return;
                swipe.setRefreshing(false);
                allCustomers.clear();
                if (data != null) allCustomers.addAll(data);
                double totalDebt = 0;
                for (Customer c : allCustomers) totalDebt += c.getDetteTotale();
                tvSummary.setText(allCustomers.size() + " client(s) • Dettes totales : " + Format.money(totalDebt));
                applyFilter();
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                swipe.setRefreshing(false);
                tvEmpty.setText(message);
                tvEmpty.setVisibility(View.VISIBLE);
                UiUtils.toast(requireContext(), message);
            }
        });
    }

    private void applyFilter() {
        String q = UiUtils.text(etSearch).toLowerCase(Locale.ROOT);
        List<Customer> filtered = new ArrayList<>();
        for (Customer c : allCustomers) {
            if (q.isEmpty()
                    || Format.nonNull(c.getNomComplet()).toLowerCase(Locale.ROOT).contains(q)
                    || Format.nonNull(c.getTelephone()).contains(q)) {
                filtered.add(c);
            }
        }
        adapter.submit(filtered);
        tvEmpty.setText(allCustomers.isEmpty() ? "Aucun client.\nAppuyez sur + pour en ajouter."
                : "Aucun client trouvé.");
        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
