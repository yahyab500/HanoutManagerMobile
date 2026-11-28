package com.example.hanoutmanager_mobile.ui.forms;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

import com.example.hanoutmanager_mobile.R;
import com.example.hanoutmanager_mobile.api.ApiCallback;
import com.example.hanoutmanager_mobile.api.ApiClient;
import com.example.hanoutmanager_mobile.model.User;
import com.example.hanoutmanager_mobile.model.UserRole;
import com.example.hanoutmanager_mobile.model.request.UserRequest;
import com.example.hanoutmanager_mobile.util.UiUtils;
import com.google.android.material.textfield.TextInputLayout;

/** Formulaire d'ajout / modification d'un utilisateur (vendeur). */
public final class UserForm {

    private UserForm() { }

    public static void show(Context context, User existing, Runnable onSaved) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_user, null);
        EditText etLastName = view.findViewById(R.id.et_last_name);
        EditText etFirstName = view.findViewById(R.id.et_first_name);
        EditText etLogin = view.findViewById(R.id.et_login);
        EditText etPassword = view.findViewById(R.id.et_password);
        TextInputLayout tilPassword = view.findViewById(R.id.til_password);
        Spinner spRole = view.findViewById(R.id.sp_role);

        String[] roleLabels = new String[UserRole.VALUES.length];
        for (int i = 0; i < roleLabels.length; i++) roleLabels[i] = UserRole.label(UserRole.VALUES[i]);
        spRole.setAdapter(new ArrayAdapter<>(context,
                android.R.layout.simple_spinner_dropdown_item, roleLabels));

        if (existing != null) {
            etLastName.setText(existing.getNom());
            etFirstName.setText(existing.getPrenom());
            etLogin.setText(existing.getLogin());
            tilPassword.setHelperText("Laisser vide pour garder le mot de passe actuel");
            for (int i = 0; i < UserRole.VALUES.length; i++) {
                if (UserRole.VALUES[i].equals(existing.getFonction())) spRole.setSelection(i);
            }
        } else {
            tilPassword.setHint("Mot de passe *");
        }

        String title = existing == null ? "Nouvel utilisateur" : "Modifier l'utilisateur";
        Dialogs.form(context, title, view, "Enregistrer", dialog -> {
            String nom = UiUtils.text(etLastName);
            String prenom = UiUtils.text(etFirstName);
            String login = UiUtils.text(etLogin);
            String password = etPassword.getText() == null ? "" : etPassword.getText().toString();

            if (nom.isEmpty()) { etLastName.setError("Obligatoire"); return; }
            if (prenom.isEmpty()) { etFirstName.setError("Obligatoire"); return; }
            if (login.isEmpty()) { etLogin.setError("Obligatoire"); return; }
            if (existing == null && password.isEmpty()) { etPassword.setError("Obligatoire"); return; }

            String role = UserRole.VALUES[spRole.getSelectedItemPosition()];
            UserRequest request = new UserRequest(nom, prenom, login, password, role);

            ApiCallback<User> callback = new ApiCallback<User>() {
                @Override
                public void onSuccess(User data, String message) {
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
                ApiClient.get(context).createUser(request).enqueue(callback);
            } else {
                ApiClient.get(context).updateUser(existing.getId(), request).enqueue(callback);
            }
        });
    }
}
