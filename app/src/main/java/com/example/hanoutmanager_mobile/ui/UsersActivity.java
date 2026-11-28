package com.example.hanoutmanager_mobile.ui;

import com.example.hanoutmanager_mobile.R;
import com.example.hanoutmanager_mobile.api.ApiCallback;
import com.example.hanoutmanager_mobile.api.ApiClient;
import com.example.hanoutmanager_mobile.model.User;
import com.example.hanoutmanager_mobile.model.UserRole;
import com.example.hanoutmanager_mobile.ui.forms.Dialogs;
import com.example.hanoutmanager_mobile.ui.forms.UserForm;
import com.example.hanoutmanager_mobile.util.SessionManager;
import com.example.hanoutmanager_mobile.util.UiUtils;

import java.util.List;

/** Gestion des comptes vendeurs (réservé au vendeur principal). */
public class UsersActivity extends BaseListActivity<User> {

    @Override
    protected String getScreenTitle() { return "Utilisateurs"; }

    @Override
    protected void bindRow(User u, RowAdapter.Row row) {
        row.title.setText(u.getNomComplet());
        row.subtitle.setText("Login : " + u.getLogin());
        row.setBadge(UserRole.label(u.getFonction()),
                u.isVendeurPrincipal() ? R.color.badge_green : R.color.badge_grey);
    }

    @Override
    protected void load() {
        swipe.setRefreshing(true);
        ApiClient.get(this).getUsers().enqueue(new ApiCallback<List<User>>() {
            @Override
            public void onSuccess(List<User> data, String message) {
                showItems(data, "Aucun utilisateur.");
            }

            @Override
            public void onError(String message) { showError(message); }
        });
    }

    @Override
    protected void onAddClicked() { UserForm.show(this, null, this::load); }

    @Override
    protected void onItemClicked(User item) { UserForm.show(this, item, this::load); }

    @Override
    protected void onItemLongClicked(User item) {
        User me = new SessionManager(this).getUser();
        if (me != null && me.getId() == item.getId()) {
            UiUtils.toast(this, "Vous ne pouvez pas supprimer votre propre compte.");
            return;
        }
        Dialogs.confirm(this, "Supprimer l'utilisateur", "Supprimer « " + item.getNomComplet() + " » ?",
                "Supprimer", () -> ApiClient.get(this).deleteUser(item.getId())
                        .enqueue(new ApiCallback<Object>() {
                            @Override
                            public void onSuccess(Object data, String message) {
                                UiUtils.toast(UsersActivity.this, message);
                                load();
                            }

                            @Override
                            public void onError(String message) {
                                UiUtils.toast(UsersActivity.this, message);
                            }
                        }));
    }
}
