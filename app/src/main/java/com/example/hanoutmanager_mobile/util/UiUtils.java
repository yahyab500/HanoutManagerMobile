package com.example.hanoutmanager_mobile.util;

import android.content.Context;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public final class UiUtils {

    private UiUtils() { }

    /**
     * Android 15+ affiche l'appli "bord à bord" : sans ce padding, le contenu
     * passerait sous la barre d'état et la barre de navigation.
     */
    public static void applySystemBarsPadding(View root, boolean includeBottom) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            // includeBottom = false : la BottomNavigationView gère déjà la barre du bas,
            // on ne garde alors que la hauteur du clavier quand il est ouvert.
            int bottom = includeBottom ? Math.max(bars.bottom, ime.bottom) : ime.bottom;
            v.setPadding(bars.left, bars.top, bars.right, bottom);
            return insets;
        });
    }

    public static String text(EditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    public static void toast(Context context, String message) {
        if (context == null) return;
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }
}
