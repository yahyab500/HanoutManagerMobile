package com.example.hanoutmanager_mobile.ui.forms;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import com.example.hanoutmanager_mobile.R;
import com.example.hanoutmanager_mobile.api.ApiCallback;
import com.example.hanoutmanager_mobile.api.ApiClient;
import com.example.hanoutmanager_mobile.model.Customer;
import com.example.hanoutmanager_mobile.util.Format;
import com.example.hanoutmanager_mobile.util.UiUtils;

/** Formulaire d'ajout / modification d'un client. */
public final class CustomerForm {

    private CustomerForm() { }

    public static void show(Context context, Customer existing, Runnable onSaved) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_customer, null);
        EditText etName = view.findViewById(R.id.et_name);
        EditText etPhone = view.findViewById(R.id.et_phone);
        EditText etEmail = view.findViewById(R.id.et_email);
        EditText etAddress = view.findViewById(R.id.et_address);
        EditText etLimit = view.findViewById(R.id.et_credit_limit);

        if (existing != null) {
            etName.setText(existing.getNomComplet());
            etPhone.setText(existing.getTelephone());
            etEmail.setText(existing.getEmail());
            etAddress.setText(existing.getAdresse());
            etLimit.setText(Format.plain(existing.getLimiteCredit()));
        } else {
            etLimit.setText("0");
        }

        String title = existing == null ? "Nouveau client" : "Modifier le client";
        Dialogs.form(context, title, view, "Enregistrer", dialog -> {
            String name = UiUtils.text(etName);
            double limit = Format.parseDouble(UiUtils.text(etLimit), -1);
            if (name.isEmpty()) { etName.setError("Nom obligatoire"); return; }
            if (limit < 0) { etLimit.setError("Montant invalide"); return; }

            Customer c = new Customer();
            c.setNomComplet(name);
            c.setTelephone(UiUtils.text(etPhone));
            c.setEmail(UiUtils.text(etEmail));
            c.setAdresse(UiUtils.text(etAddress));
            c.setLimiteCredit(limit);

            ApiCallback<Customer> callback = new ApiCallback<Customer>() {
                @Override
                public void onSuccess(Customer data, String message) {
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
                ApiClient.get(context).createCustomer(c).enqueue(callback);
            } else {
                c.setId(existing.getId());
                ApiClient.get(context).updateCustomer(existing.getId(), c).enqueue(callback);
            }
        });
    }
}
