package com.example.hanoutmanager_mobile.ui;

import com.example.hanoutmanager_mobile.api.ApiCallback;
import com.example.hanoutmanager_mobile.api.ApiClient;
import com.example.hanoutmanager_mobile.model.Category;
import com.example.hanoutmanager_mobile.ui.forms.Dialogs;
import com.example.hanoutmanager_mobile.util.UiUtils;

import java.util.List;

/** Gestion des catégories de produits. */
public class CategoriesActivity extends BaseListActivity<Category> {

    @Override
    protected String getScreenTitle() { return "Catégories"; }

    @Override
    protected void bindRow(Category c, RowAdapter.Row row) {
        row.title.setText(c.getLibelle());
        row.subtitle.setText("Catégorie n° " + c.getId());
    }

    @Override
    protected void load() {
        swipe.setRefreshing(true);
        ApiClient.get(this).getCategories().enqueue(new ApiCallback<List<Category>>() {
            @Override
            public void onSuccess(List<Category> data, String message) {
                showItems(data, "Aucune catégorie.\nAppuyez sur + pour en ajouter.");
            }

            @Override
            public void onError(String message) { showError(message); }
        });
    }

    @Override
    protected void onAddClicked() { edit(null); }

    @Override
    protected void onItemClicked(Category item) { edit(item); }

    private void edit(Category existing) {
        Dialogs.askText(this, existing == null ? "Nouvelle catégorie" : "Renommer la catégorie",
                "Libellé", existing != null ? existing.getLibelle() : "", false, (text, dialog) -> {
                    ApiCallback<Category> callback = new ApiCallback<Category>() {
                        @Override
                        public void onSuccess(Category data, String message) {
                            dialog.dismiss();
                            UiUtils.toast(CategoriesActivity.this, message);
                            load();
                        }

                        @Override
                        public void onError(String message) {
                            UiUtils.toast(CategoriesActivity.this, message);
                        }
                    };
                    if (existing == null) {
                        ApiClient.get(this).createCategory(new Category(0, text)).enqueue(callback);
                    } else {
                        ApiClient.get(this).updateCategory(existing.getId(),
                                new Category(existing.getId(), text)).enqueue(callback);
                    }
                });
    }

    @Override
    protected void onItemLongClicked(Category item) {
        Dialogs.confirm(this, "Supprimer la catégorie",
                "Supprimer « " + item.getLibelle() + " » ?\n(Impossible si des produits l'utilisent.)",
                "Supprimer", () -> ApiClient.get(this).deleteCategory(item.getId())
                        .enqueue(new ApiCallback<Object>() {
                            @Override
                            public void onSuccess(Object data, String message) {
                                UiUtils.toast(CategoriesActivity.this, message);
                                load();
                            }

                            @Override
                            public void onError(String message) {
                                UiUtils.toast(CategoriesActivity.this, message);
                            }
                        }));
    }
}
