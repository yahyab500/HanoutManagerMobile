package com.example.hanoutmanager_mobile.ui.forms;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import com.example.hanoutmanager_mobile.R;
import com.example.hanoutmanager_mobile.api.ApiCallback;
import com.example.hanoutmanager_mobile.api.ApiClient;
import com.example.hanoutmanager_mobile.model.Supplier;
import com.example.hanoutmanager_mobile.util.UiUtils;

/** Formulaire d'ajout / modification d'un fournisseur. */
public final class SupplierForm {

    private SupplierForm() { }

    public static void show(Context context, Supplier existing, Runnable onSaved) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_supplier, null);
        EditText etName = view.findViewById(R.id.et_name);
        EditText etContact = view.findViewById(R.id.et_contact);
        EditText etPhone = view.findViewById(R.id.et_phone);
        EditText etEmail = view.findViewById(R.id.et_email);
        EditText etAddress = view.findViewById(R.id.et_address);

        if (existing != null) {
            etName.setText(existing.getNom());
            etContact.setText(existing.getContact());
            etPhone.setText(existing.getTelephone());
            etEmail.setText(existing.getEmail());
            etAddress.setText(existing.getAdresse());
        }

        String title = existing == null ? "Nouveau fournisseur" : "Modifier le fournisseur";
        Dialogs.form(context, title, view, "Enregistrer", dialog -> {
            String name = UiUtils.text(etName);
            if (name.isEmpty()) { etName.setError("Nom obligatoire"); return; }

            Supplier s = new Supplier();
            s.setNom(name);
            s.setContact(UiUtils.text(etContact));
            s.setTelephone(UiUtils.text(etPhone));
            s.setEmail(UiUtils.text(etEmail));
            s.setAdresse(UiUtils.text(etAddress));

            ApiCallback<Supplier> callback = new ApiCallback<Supplier>() {
                @Override
                public void onSuccess(Supplier data, String message) {
                    dialog.dismiss();
                    UiUtils.toast(context, message);
                    onSaved.run();
                }

                @Override
                public void onError(String message) {
                    UiUtils.toast(context, message);
                }
            };

            if (existing == null) {
                ApiClient.get(context).createSupplier(s).enqueue(callback);
            } else {
                s.setId(existing.getId());
                ApiClient.get(context).updateSupplier(existing.getId(), s).enqueue(callback);
            }
        });
    }
}
