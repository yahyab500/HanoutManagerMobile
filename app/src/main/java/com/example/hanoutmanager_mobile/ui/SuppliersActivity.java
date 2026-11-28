package com.example.hanoutmanager_mobile.ui;

import com.example.hanoutmanager_mobile.api.ApiCallback;
import com.example.hanoutmanager_mobile.api.ApiClient;
import com.example.hanoutmanager_mobile.model.Supplier;
import com.example.hanoutmanager_mobile.ui.forms.Dialogs;
import com.example.hanoutmanager_mobile.ui.forms.SupplierForm;
import com.example.hanoutmanager_mobile.util.Format;
import com.example.hanoutmanager_mobile.util.UiUtils;

import java.util.List;

/** Gestion des fournisseurs. */
public class SuppliersActivity extends BaseListActivity<Supplier> {

    @Override
    protected String getScreenTitle() { return "Fournisseurs"; }

    @Override
    protected void bindRow(Supplier s, RowAdapter.Row row) {
        row.title.setText(s.getNom());
        String contact = Format.nonNull(s.getContact());
        String phone = Format.nonNull(s.getTelephone());
        row.subtitle.setText((contact.isEmpty() ? "—" : contact) + (phone.isEmpty() ? "" : "  •  " + phone));
        row.trailing.setText(Format.nonNull(s.getEmail()));
    }

    @Override
    protected void load() {
        swipe.setRefreshing(true);
        ApiClient.get(this).getSuppliers().enqueue(new ApiCallback<List<Supplier>>() {
            @Override
            public void onSuccess(List<Supplier> data, String message) {
                showItems(data, "Aucun fournisseur.\nAppuyez sur + pour en ajouter.");
            }

            @Override
            public void onError(String message) { showError(message); }
        });
    }

    @Override
    protected void onAddClicked() { SupplierForm.show(this, null, this::load); }

    @Override
    protected void onItemClicked(Supplier item) { SupplierForm.show(this, item, this::load); }

    @Override
    protected void onItemLongClicked(Supplier item) {
        Dialogs.confirm(this, "Supprimer le fournisseur", "Supprimer « " + item.getNom() + " » ?",
                "Supprimer", () -> ApiClient.get(this).deleteSupplier(item.getId())
                        .enqueue(new ApiCallback<Object>() {
                            @Override
                            public void onSuccess(Object data, String message) {
                                UiUtils.toast(SuppliersActivity.this, message);
                                load();
                            }

                            @Override
                            public void onError(String message) {
                                UiUtils.toast(SuppliersActivity.this, message);
                            }
                        }));
    }
}
