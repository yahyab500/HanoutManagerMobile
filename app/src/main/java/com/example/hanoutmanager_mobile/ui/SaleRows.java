package com.example.hanoutmanager_mobile.ui;

import android.content.Context;

import com.example.hanoutmanager_mobile.R;
import com.example.hanoutmanager_mobile.api.ApiCallback;
import com.example.hanoutmanager_mobile.api.ApiClient;
import com.example.hanoutmanager_mobile.model.PaymentMethod;
import com.example.hanoutmanager_mobile.model.Sale;
import com.example.hanoutmanager_mobile.ui.forms.Dialogs;
import com.example.hanoutmanager_mobile.util.Format;
import com.example.hanoutmanager_mobile.util.UiUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Map;

/** Affichage d'une vente (réutilisé par l'écran Ventes et la fiche client). */
public final class SaleRows {

    private SaleRows() { }

    /** customerNames : id client -> nom (peut être null). */
    public static void bind(Sale s, RowAdapter.Row row, Map<Integer, String> customerNames) {
        row.title.setText("Vente #" + s.getId());
        String client = "Client de passage";
        if (s.getClientId() > 0) {
            String name = customerNames != null ? customerNames.get(s.getClientId()) : null;
            client = name != null ? name : "Client #" + s.getClientId();
        }
        row.subtitle.setText(Format.nonNull(s.getDateVente()) + "  •  "
                + PaymentMethod.label(s.getTypePaiement()) + "\n" + client);
        row.trailing.setText(Format.money(s.getMontantTotal()));
        if (s.isAnnulee()) {
            row.setBadge("Annulée", R.color.badge_red);
        } else if (s.getResteACredit() > 0) {
            row.setBadge("Crédit " + Format.money(s.getResteACredit()), R.color.badge_orange);
        } else {
            row.setBadge("Confirmée", R.color.badge_green);
        }
    }

    /** Détails + possibilité d'annuler (PUT /api/ventes/{id}/annuler). */
    public static void showDetails(Context context, Sale s, Map<Integer, String> customerNames,
                                   Runnable onChanged) {
        String client = s.getClientId() > 0
                ? (customerNames != null && customerNames.get(s.getClientId()) != null
                    ? customerNames.get(s.getClientId()) : "Client #" + s.getClientId())
                : "Client de passage";
        String message = "Date : " + Format.nonNull(s.getDateVente())
                + "\nClient : " + client
                + "\nPaiement : " + PaymentMethod.label(s.getTypePaiement())
                + "\n\nTotal : " + Format.money(s.getMontantTotal())
                + "\nPayé : " + Format.money(s.getMontantPayeCash())
                + "\nReste à crédit : " + Format.money(s.getResteACredit())
                + "\n\nStatut : " + (s.isAnnulee() ? "Annulée" : "Confirmée")
                + "\nVendeur : #" + s.getUtilisateurId();

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(context)
                .setTitle("Vente #" + s.getId())
                .setMessage(message)
                .setPositiveButton("Fermer", null);

        if (!s.isAnnulee()) {
            builder.setNegativeButton("Annuler la vente", (d, w) ->
                    Dialogs.confirm(context, "Annuler la vente #" + s.getId(),
                            "Le stock sera remis et la dette éventuelle du client corrigée. Continuer ?",
                            "Annuler la vente", () ->
                                    ApiClient.get(context).cancelSale(s.getId())
                                            .enqueue(new ApiCallback<Object>() {
                                                @Override
                                                public void onSuccess(Object data, String msg) {
                                                    UiUtils.toast(context, msg);
                                                    onChanged.run();
                                                }

                                                @Override
                                                public void onError(String msg) {
                                                    UiUtils.toast(context, msg);
                                                }
                                            })));
        }
        builder.show();
    }
}
