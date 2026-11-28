package com.example.hanoutmanager_mobile.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.AdapterView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.hanoutmanager_mobile.R;
import com.example.hanoutmanager_mobile.api.ApiCallback;
import com.example.hanoutmanager_mobile.api.ApiClient;
import com.example.hanoutmanager_mobile.model.Customer;
import com.example.hanoutmanager_mobile.model.PaymentMethod;
import com.example.hanoutmanager_mobile.model.Product;
import com.example.hanoutmanager_mobile.model.Sale;
import com.example.hanoutmanager_mobile.model.User;
import com.example.hanoutmanager_mobile.model.request.SaleLineRequest;
import com.example.hanoutmanager_mobile.model.request.SaleRequest;
import com.example.hanoutmanager_mobile.ui.forms.Dialogs;
import com.example.hanoutmanager_mobile.util.Format;
import com.example.hanoutmanager_mobile.util.SessionManager;
import com.example.hanoutmanager_mobile.util.UiUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Caisse : on choisit les produits, on ajuste quantités / remises,
 * puis on encaisse (espèces, carte ou crédit) -> POST /api/ventes
 */
public class CashierFragment extends Fragment {

    private SwipeRefreshLayout swipe;
    private EditText etSearch;
    private TextView tvTotal, tvCartTitle, tvCartEmpty;
    private RowAdapter<Product> productAdapter;
    private RowAdapter<CartLine> cartAdapter;

    private final List<Product> allProducts = new ArrayList<>();
    private final List<Customer> customers = new ArrayList<>();
    private final List<CartLine> cart = new ArrayList<>();

    public CashierFragment() {
        super(R.layout.fragment_cashier);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        swipe = view.findViewById(R.id.swipe);
        etSearch = view.findViewById(R.id.et_search);
        tvTotal = view.findViewById(R.id.tv_total);
        tvCartTitle = view.findViewById(R.id.tv_cart_title);
        tvCartEmpty = view.findViewById(R.id.tv_cart_empty);

        // ── Liste des produits ──
        RecyclerView rvProducts = view.findViewById(R.id.rv_products);
        rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvProducts.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        productAdapter = new RowAdapter<>((p, row) -> {
            row.title.setText(p.getNom());
            row.subtitle.setText(Format.nonNull(p.getCodeBarre()));
            row.trailing.setText(Format.money(p.getPrixVente()));
            int available = p.getStockActuel() - quantityInCart(p);
            row.setBadge("Dispo : " + available,
                    available <= 0 ? R.color.badge_red
                            : p.isEnAlerte() ? R.color.badge_orange : R.color.badge_green);
        });
        productAdapter.setOnItemClick(this::addToCart);
        rvProducts.setAdapter(productAdapter);

        // ── Panier ──
        RecyclerView rvCart = view.findViewById(R.id.rv_cart);
        rvCart.setLayoutManager(new LinearLayoutManager(requireContext()));
        cartAdapter = new RowAdapter<>((line, row) -> {
            row.title.setText(line.product.getNom());
            String sub = line.quantite + " × " + Format.money(line.product.getPrixVente());
            if (line.remise > 0) sub += "  (remise " + Format.money(line.remise) + ")";
            row.subtitle.setText(sub);
            row.trailing.setText(Format.money(line.getSousTotal()));
        });
        cartAdapter.setOnItemClick(this::editCartLine);
        cartAdapter.setOnItemLongClick(line -> {
            cart.remove(line);
            refreshCart();
        });
        rvCart.setAdapter(cartAdapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { filterProducts(); }
            @Override public void afterTextChanged(Editable s) { }
        });

        view.findViewById(R.id.btn_clear).setOnClickListener(v -> {
            cart.clear();
            refreshCart();
        });
        view.findViewById(R.id.btn_checkout).setOnClickListener(v -> showCheckout());

        swipe.setOnRefreshListener(this::load);
        refreshCart();
        load();
    }

    private void load() {
        swipe.setRefreshing(true);
        ApiClient.get(requireContext()).getProducts().enqueue(new ApiCallback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> data, String message) {
                if (!isAdded()) return;
                swipe.setRefreshing(false);
                allProducts.clear();
                if (data != null) allProducts.addAll(data);
                syncCartWithStock();
                filterProducts();
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                swipe.setRefreshing(false);
                UiUtils.toast(requireContext(), message);
            }
        });
        ApiClient.get(requireContext()).getCustomers().enqueue(new ApiCallback<List<Customer>>() {
            @Override
            public void onSuccess(List<Customer> data, String message) {
                customers.clear();
                if (data != null) customers.addAll(data);
            }

            @Override
            public void onError(String message) { /* la caisse marche aussi sans client */ }
        });
    }

    private void filterProducts() {
        String q = UiUtils.text(etSearch).toLowerCase(Locale.ROOT);
        List<Product> filtered = new ArrayList<>();
        for (Product p : allProducts) {
            if (q.isEmpty()
                    || Format.nonNull(p.getNom()).toLowerCase(Locale.ROOT).contains(q)
                    || Format.nonNull(p.getCodeBarre()).toLowerCase(Locale.ROOT).contains(q)) {
                filtered.add(p);
            }
        }
        productAdapter.submit(filtered);
    }

    private int quantityInCart(Product p) {
        for (CartLine line : cart) {
            if (line.product.getId() == p.getId()) return line.quantite;
        }
        return 0;
    }

    private CartLine findLine(Product p) {
        for (CartLine line : cart) {
            if (line.product.getId() == p.getId()) return line;
        }
        return null;
    }

    private void addToCart(Product p) {
        CartLine line = findLine(p);
        int current = line != null ? line.quantite : 0;
        if (current + 1 > p.getStockActuel()) {
            UiUtils.toast(requireContext(), "Stock insuffisant pour « " + p.getNom() + " » ("
                    + p.getStockActuel() + " disponible(s))");
            return;
        }
        if (line == null) {
            cart.add(new CartLine(p, 1));
        } else {
            line.quantite++;
        }
        refreshCart();
    }

    /** Après rechargement, on remplace les produits du panier par leur version à jour. */
    private void syncCartWithStock() {
        List<CartLine> updated = new ArrayList<>();
        for (CartLine line : cart) {
            for (Product p : allProducts) {
                if (p.getId() == line.product.getId()) {
                    CartLine copy = new CartLine(p, Math.min(line.quantite, p.getStockActuel()));
                    copy.remise = line.remise;
                    if (copy.quantite > 0) updated.add(copy);
                }
            }
        }
        cart.clear();
        cart.addAll(updated);
        refreshCart();
    }

    private void editCartLine(CartLine line) {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_cart_line, null);
        TextView info = view.findViewById(R.id.tv_product_info);
        EditText etQty = view.findViewById(R.id.et_quantity);
        EditText etDiscount = view.findViewById(R.id.et_discount);
        info.setText(line.product.getNom() + "\nPrix : " + Format.money(line.product.getPrixVente())
                + "  •  Stock : " + line.product.getStockActuel());
        etQty.setText(String.valueOf(line.quantite));
        etDiscount.setText(Format.plain(line.remise));

        Runnable removeLine = () -> {
            cart.remove(line);
            refreshCart();
        };
        Dialogs.form(requireContext(), "Modifier la ligne", view, "OK", "Retirer", removeLine, d -> {
            int qty = Format.parseInt(UiUtils.text(etQty), -1);
            double discount = Format.parseDouble(UiUtils.text(etDiscount), 0);
            if (qty <= 0) { etQty.setError("Quantité invalide"); return; }
            if (qty > line.product.getStockActuel()) {
                etQty.setError("Stock disponible : " + line.product.getStockActuel());
                return;
            }
            if (discount < 0 || discount > qty * line.product.getPrixVente()) {
                etDiscount.setError("Remise invalide");
                return;
            }
            line.quantite = qty;
            line.remise = discount;
            refreshCart();
            d.dismiss();
        });
    }

    private double cartTotal() {
        double total = 0;
        for (CartLine line : cart) total += line.getSousTotal();
        return total;
    }

    private void refreshCart() {
        cartAdapter.submit(cart);
        int items = 0;
        for (CartLine line : cart) items += line.quantite;
        tvCartTitle.setText("Panier (" + items + " article" + (items > 1 ? "s" : "") + ")");
        tvCartEmpty.setVisibility(cart.isEmpty() ? View.VISIBLE : View.GONE);
        tvTotal.setText("Total : " + Format.money(cartTotal()));
        productAdapter.notifyDataSetChanged(); // met à jour le stock "Dispo"
    }

    // ============================================
    // ENCAISSEMENT
    // ============================================
    private void showCheckout() {
        if (cart.isEmpty()) {
            UiUtils.toast(requireContext(), "Le panier est vide.");
            return;
        }
        double total = cartTotal();

        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_checkout, null);
        TextView tvTotalDialog = view.findViewById(R.id.tv_total);
        RadioGroup rgPayment = view.findViewById(R.id.rg_payment);
        Spinner spCustomer = view.findViewById(R.id.sp_customer);
        TextView tvCreditInfo = view.findViewById(R.id.tv_credit_info);
        TextInputLayout tilPaid = view.findViewById(R.id.til_paid);
        EditText etPaid = view.findViewById(R.id.et_paid);

        tvTotalDialog.setText("Total à payer : " + Format.money(total));

        // Spinner clients : position 0 = aucun client
        List<String> customerLabels = new ArrayList<>();
        customerLabels.add("— Aucun client —");
        for (Customer c : customers) customerLabels.add(c.getNomComplet());
        spCustomer.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, customerLabels));

        Runnable updateCreditInfo = () -> {
            boolean credit = rgPayment.getCheckedRadioButtonId() == R.id.rb_credit;
            tilPaid.setVisibility(credit ? View.VISIBLE : View.GONE);
            Customer c = selectedCustomer(spCustomer);
            if (c != null) {
                tvCreditInfo.setText("Dette actuelle : " + Format.money(c.getDetteTotale())
                        + "  •  Crédit disponible : " + Format.money(c.getCreditDisponible()));
            } else {
                tvCreditInfo.setText(credit ? "Choisissez un client pour vendre à crédit." : "");
            }
        };
        rgPayment.setOnCheckedChangeListener((group, checkedId) -> updateCreditInfo.run());
        spCustomer.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                updateCreditInfo.run();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
        etPaid.setText("0");
        updateCreditInfo.run();

        Dialogs.form(requireContext(), "Encaisser la vente", view, "Valider la vente", dialog -> {
            int checked = rgPayment.getCheckedRadioButtonId();
            String method = checked == R.id.rb_card ? PaymentMethod.PARCARTE
                    : checked == R.id.rb_credit ? PaymentMethod.CREDIT
                    : PaymentMethod.ESPECE;
            Customer customer = selectedCustomer(spCustomer);
            double paid = total;

            if (PaymentMethod.CREDIT.equals(method)) {
                if (customer == null) {
                    UiUtils.toast(requireContext(), "Un client est obligatoire pour un paiement à crédit.");
                    return;
                }
                paid = Format.parseDouble(UiUtils.text(etPaid), -1);
                if (paid < 0 || paid > total) {
                    etPaid.setError("Entre 0 et " + Format.money(total));
                    return;
                }
                double credit = total - paid;
                if (credit > customer.getCreditDisponible()) {
                    UiUtils.toast(requireContext(), "Crédit insuffisant : il manque "
                            + Format.money(credit - customer.getCreditDisponible()));
                    return;
                }
            }

            User user = new SessionManager(requireContext()).getUser();
            List<SaleLineRequest> lines = new ArrayList<>();
            for (CartLine l : cart) {
                lines.add(new SaleLineRequest(l.product.getId(), l.quantite, l.remise));
            }
            SaleRequest request = new SaleRequest(
                    customer != null ? customer.getId() : null,
                    user != null ? user.getId() : 0,
                    paid, method, lines);

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
            ApiClient.get(requireContext()).createSale(request).enqueue(new ApiCallback<Sale>() {
                @Override
                public void onSuccess(Sale sale, String message) {
                    if (!isAdded()) return;
                    dialog.dismiss();
                    String detail = "Total : " + Format.money(total)
                            + "\nPaiement : " + PaymentMethod.label(method);
                    if (sale != null && sale.getResteACredit() > 0) {
                        detail += "\nReste à crédit : " + Format.money(sale.getResteACredit());
                    }
                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle("✓ " + message
                                    + (sale != null && sale.getId() > 0 ? " (#" + sale.getId() + ")" : ""))
                            .setMessage(detail)
                            .setPositiveButton("OK", null)
                            .show();
                    cart.clear();
                    refreshCart();
                    load(); // stock et dettes mis à jour
                }

                @Override
                public void onError(String message) {
                    if (!isAdded()) return;
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                    UiUtils.toast(requireContext(), message);
                }
            });
        });
    }

    private Customer selectedCustomer(Spinner spinner) {
        int pos = spinner.getSelectedItemPosition();
        if (pos <= 0 || pos - 1 >= customers.size()) return null;
        return customers.get(pos - 1);
    }
}
