package com.codequest.app.ui.progress;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.google.android.material.color.MaterialColors;

/** Minimal custom bar chart (no external chart dependency). Data comes from stored daily activity. */
public class BarChartView extends View {
    private float[] values = new float[0];
    private String[] labels = new String[0];
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    public BarChartView(Context c) { super(c); }
    public BarChartView(Context c, @Nullable AttributeSet a) { super(c, a); }
    public BarChartView(Context c, @Nullable AttributeSet a, int s) { super(c, a, s); }

    public void setData(float[] values, String[] labels) {
        this.values = values;
        this.labels = labels;
        invalidate();
    }

    private float dp(float v) { return v * getResources().getDisplayMetrics().density; }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int n = values.length;
        if (n == 0) return;
        int primary = MaterialColors.getColor(this, com.google.android.material.R.attr.colorPrimary);
        int onSurface = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurfaceVariant);
        barPaint.setColor(primary);
        trackPaint.setColor((primary & 0x00FFFFFF) | 0x22000000);
        textPaint.setColor(onSurface);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(dp(11));

        float w = getWidth(), h = getHeight();
        float labelH = dp(20), topPad = dp(18);
        float chartH = h - labelH - topPad;
        float max = 1f;
        for (float v : values) max = Math.max(max, v);
        float slot = w / n;
        float barW = slot * 0.55f;
        float radius = dp(6);

        for (int i = 0; i < n; i++) {
            float left = i * slot + (slot - barW) / 2f;
            rect.set(left, topPad, left + barW, topPad + chartH);
            canvas.drawRoundRect(rect, radius, radius, trackPaint);
            float bh = chartH * (values[i] / max);
            if (values[i] > 0) {
                rect.set(left, topPad + chartH - bh, left + barW, topPad + chartH);
                canvas.drawRoundRect(rect, radius, radius, barPaint);
                canvas.drawText(String.valueOf((int) values[i]), left + barW / 2f, topPad + chartH - bh - dp(4), textPaint);
            }
            if (i < labels.length) canvas.drawText(labels[i], left + barW / 2f, h - dp(5), textPaint);
        }
    }
}
