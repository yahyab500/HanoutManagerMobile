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
import com.example.hanoutmanager_mobile.model.Category;
import com.example.hanoutmanager_mobile.model.Product;
import com.example.hanoutmanager_mobile.util.Format;
import com.example.hanoutmanager_mobile.util.UiUtils;

import java.util.List;

/** Formulaire d'ajout / modification d'un produit. */
public final class ProductForm {

    private ProductForm() { }

    /** existing = null pour un nouveau produit. */
    public static void show(Context context, Product existing, List<Category> categories, Runnable onSaved) {
        if (categories == null || categories.isEmpty()) {
            UiUtils.toast(context, "Créez d'abord une catégorie (menu ⋮ > Catégories).");
            return;
        }

        View view = LayoutInflater.from(context).inflate(R.layout.dialog_product, null);
        EditText etName = view.findViewById(R.id.et_name);
        EditText etBarcode = view.findViewById(R.id.et_barcode);
        EditText etPurchase = view.findViewById(R.id.et_purchase_price);
        EditText etSale = view.findViewById(R.id.et_sale_price);
        EditText etStock = view.findViewById(R.id.et_stock);
        EditText etThreshold = view.findViewById(R.id.et_threshold);
        Spinner spCategory = view.findViewById(R.id.sp_category);

        ArrayAdapter<Category> catAdapter = new ArrayAdapter<>(context,
                android.R.layout.simple_spinner_dropdown_item, categories);
        spCategory.setAdapter(catAdapter);

        if (existing != null) {
            etName.setText(existing.getNom());
            etBarcode.setText(existing.getCodeBarre());
            etPurchase.setText(Format.plain(existing.getPrixAchat()));
            etSale.setText(Format.plain(existing.getPrixVente()));
            etStock.setText(String.valueOf(existing.getStockActuel()));
            etThreshold.setText(String.valueOf(existing.getSeuilAlerte()));
            for (int i = 0; i < categories.size(); i++) {
                if (categories.get(i).getId() == existing.getCategorieId()) {
                    spCategory.setSelection(i);
                    break;
                }
            }
        } else {
            etStock.setText("0");
            etThreshold.setText("10");
        }

        String title = existing == null ? "Nouveau produit" : "Modifier le produit";
        Dialogs.form(context, title, view, "Enregistrer", dialog -> {
            String name = UiUtils.text(etName);
            String barcode = UiUtils.text(etBarcode);
            double purchase = Format.parseDouble(UiUtils.text(etPurchase), -1);
            double sale = Format.parseDouble(UiUtils.text(etSale), -1);

            // Validation côté mobile (le backend revalide de son côté)
            if (name.isEmpty()) { etName.setError("Nom obligatoire"); return; }
            if (barcode.isEmpty()) { etBarcode.setError("Code-barres obligatoire"); return; }
            if (purchase < 0) { etPurchase.setError("Prix invalide"); return; }
            if (sale < 0) { etSale.setError("Prix invalide"); return; }

            Product p = new Product();
            p.setNom(name);
            p.setCodeBarre(barcode);
            p.setPrixAchat(purchase);
            p.setPrixVente(sale);
            p.setStockActuel(Format.parseInt(UiUtils.text(etStock), 0));
            p.setSeuilAlerte(Format.parseInt(UiUtils.text(etThreshold), 10));
            Category cat = (Category) spCategory.getSelectedItem();
            p.setCategorieId(cat != null ? cat.getId() : 0);

            ApiCallback<Product> callback = new ApiCallback<Product>() {
                @Override
                public void onSuccess(Product data, String message) {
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
                ApiClient.get(context).createProduct(p).enqueue(callback);
            } else {
                p.setId(existing.getId());
                ApiClient.get(context).updateProduct(existing.getId(), p).enqueue(callback);
            }
        });
    }
}
