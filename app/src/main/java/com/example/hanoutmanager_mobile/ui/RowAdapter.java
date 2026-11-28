package com.example.hanoutmanager_mobile.ui;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hanoutmanager_mobile.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter RecyclerView générique, réutilisé par toutes les listes de l'appli.
 * Chaque écran fournit seulement un "Binder" qui remplit la ligne (item_row.xml).
 *
 *   RowAdapter<Product> adapter = new RowAdapter<>((p, row) -> {
 *       row.title.setText(p.getNom());
 *   });
 */
public class RowAdapter<T> extends RecyclerView.Adapter<RowAdapter.Row> {

    public interface Binder<T> {
        void bind(T item, Row row);
    }

    public interface OnItemClick<T> {
        void onClick(T item);
    }

    private final List<T> items = new ArrayList<>();
    private final Binder<T> binder;
    private OnItemClick<T> onClick;
    private OnItemClick<T> onLongClick;

    public RowAdapter(Binder<T> binder) {
        this.binder = binder;
    }

    public void setOnItemClick(OnItemClick<T> listener) { this.onClick = listener; }

    public void setOnItemLongClick(OnItemClick<T> listener) { this.onLongClick = listener; }

    public void submit(List<T> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    public List<T> getItems() { return items; }

    @NonNull
    @Override
    public Row onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_row, parent, false);
        return new Row(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Row row, int position) {
        T item = items.get(position);
        row.reset();
        binder.bind(item, row);
        row.itemView.setOnClickListener(v -> {
            if (onClick != null) onClick.onClick(item);
        });
        row.itemView.setOnLongClickListener(v -> {
            if (onLongClick == null) return false;
            onLongClick.onClick(item);
            return true;
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    /** Une ligne de liste : titre, sous-titre, valeur à droite, badge coloré. */
    public static class Row extends RecyclerView.ViewHolder {
        public final TextView title;
        public final TextView subtitle;
        public final TextView trailing;
        public final TextView badge;

        Row(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.row_title);
            subtitle = itemView.findViewById(R.id.row_subtitle);
            trailing = itemView.findViewById(R.id.row_trailing);
            badge = itemView.findViewById(R.id.row_badge);
        }

        void reset() {
            title.setText("");
            subtitle.setText("");
            subtitle.setVisibility(View.VISIBLE);
            trailing.setText("");
            badge.setVisibility(View.GONE);
        }

        /** Affiche un badge ; colorRes = R.color.badge_green, badge_red... */
        public void setBadge(String text, int colorRes) {
            badge.setText(text);
            badge.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(itemView.getContext(), colorRes)));
            badge.setVisibility(View.VISIBLE);
        }
    }
}
