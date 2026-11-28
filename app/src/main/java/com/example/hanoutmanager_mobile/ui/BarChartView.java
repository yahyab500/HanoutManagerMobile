package com.example.hanoutmanager_mobile.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.hanoutmanager_mobile.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Petit graphique en barres dessiné à la main (pas de bibliothèque externe). */
public class BarChartView extends View {

    private final List<String> labels = new ArrayList<>();
    private final List<Double> values = new ArrayList<>();

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    public BarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        barPaint.setColor(ContextCompat.getColor(context, R.color.chart_bar));
        textPaint.setColor(ContextCompat.getColor(context, R.color.chart_text));
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(dp(11));
    }

    public void setData(List<String> newLabels, List<Double> newValues) {
        labels.clear();
        values.clear();
        labels.addAll(newLabels);
        values.addAll(newValues);
        invalidate(); // redessine la vue
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int n = values.size();
        if (n == 0) {
            canvas.drawText("Aucune donnée", getWidth() / 2f, getHeight() / 2f, textPaint);
            return;
        }

        double max = 0;
        for (double v : values) max = Math.max(max, v);
        if (max <= 0) max = 1;

        float labelZone = dp(18);   // en bas : dates
        float valueZone = dp(16);   // en haut : montants
        float chartHeight = getHeight() - labelZone - valueZone;
        float slot = getWidth() / (float) n;
        float barWidth = slot * 0.55f;

        for (int i = 0; i < n; i++) {
            float cx = slot * i + slot / 2f;
            float barHeight = (float) (values.get(i) / max * chartHeight);
            float top = valueZone + chartHeight - barHeight;
            rect.set(cx - barWidth / 2f, top, cx + barWidth / 2f, valueZone + chartHeight);
            canvas.drawRoundRect(rect, dp(4), dp(4), barPaint);

            canvas.drawText(String.format(Locale.FRANCE, "%.0f", values.get(i)),
                    cx, top - dp(4), textPaint);
            canvas.drawText(labels.get(i), cx, getHeight() - dp(4), textPaint);
        }
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
