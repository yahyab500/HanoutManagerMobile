package com.example.hanoutmanager_mobile.ui.forms;

import android.content.Context;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;

import com.example.hanoutmanager_mobile.R;
import com.example.hanoutmanager_mobile.util.UiUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

/** Petites fonctions utilitaires pour les boîtes de dialogue. */
public final class Dialogs {

    private Dialogs() { }

    /** Appelé quand l'utilisateur appuie sur le bouton principal d'un formulaire. */
    public interface FormHandler {
        void onSubmit(AlertDialog dialog);
    }

    public interface TextHandler {
        void onText(String text, AlertDialog dialog);
    }

    /**
     * Affiche un formulaire. La boîte NE SE FERME PAS automatiquement :
     * c'est au FormHandler d'appeler dialog.dismiss() quand l'enregistrement a réussi.
     * (Ainsi, en cas d'erreur, l'utilisateur ne perd pas sa saisie.)
     */
    public static AlertDialog form(Context context, String title, View content,
                                   String positiveLabel, FormHandler handler) {
        return form(context, title, content, positiveLabel, null, null, handler);
    }

    /** Variante avec un 3e bouton (ex. "Retirer"), qui ferme la boîte. */
    public static AlertDialog form(Context context, String title, View content,
                                   String positiveLabel, String neutralLabel,
                                   Runnable onNeutral, FormHandler handler) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setView(content)
                .setPositiveButton(positiveLabel, null)
                .setNegativeButton("Annuler", null);
        if (neutralLabel != null && onNeutral != null) {
            builder.setNeutralButton(neutralLabel, (d, w) -> onNeutral.run());
        }
        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> handler.onSubmit(dialog)));
        dialog.show();
        return dialog;
    }

    public static void confirm(Context context, String title, String message,
                               String confirmLabel, Runnable onConfirm) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(confirmLabel, (d, w) -> onConfirm.run())
                .setNegativeButton("Annuler", null)
                .show();
    }

    public static void info(Context context, String title, String message) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    /** Demande une seule valeur (texte ou nombre). */
    public static void askText(Context context, String title, String hint, String initial,
                               boolean decimal, TextHandler handler) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_input, null);
        TextInputLayout til = view.findViewById(R.id.til_input);
        EditText input = view.findViewById(R.id.et_input);
        til.setHint(hint);
        if (decimal) {
            input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        } else {
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        }
        if (initial != null) input.setText(initial);
        form(context, title, view, "Valider", dialog -> {
            String value = UiUtils.text(input);
            if (value.isEmpty()) {
                til.setError("Champ obligatoire");
                return;
            }
            handler.onText(value, dialog);
        });
    }
}
