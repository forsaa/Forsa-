package tn.forsa.app.design;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import tn.forsa.app.R;

/**
 * MiniRingView: compact 46dp circular progress ring with centered percentage text,
 * matching the compatibility ring on the Opportunities ticket cards.
 */
public class MiniRingView extends View {

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private int percent = 0;

    public MiniRingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        float d = getResources().getDisplayMetrics().density;

        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(3.5f * d);
        trackPaint.setColor(ContextCompat.getColor(context, R.color.chaux_highest));

        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(3.5f * d);
        ringPaint.setStrokeCap(Paint.Cap.ROUND);
        ringPaint.setColor(ContextCompat.getColor(context, R.color.terracotta));

        textPaint.setColor(ContextCompat.getColor(context, R.color.ink));
        textPaint.setTextSize(12f * getResources().getDisplayMetrics().scaledDensity);
        textPaint.setTextAlign(Paint.Align.CENTER);
        try {
            Typeface tf = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_bold);
            if (tf != null) textPaint.setTypeface(tf);
        } catch (Exception ignored) { }
    }

    public void setPercent(int percent) {
        this.percent = Math.max(0, Math.min(100, percent));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;

        float pad = trackPaint.getStrokeWidth();
        oval.set(pad, pad, w - pad, h - pad);
        canvas.drawArc(oval, 0, 360, false, trackPaint);
        canvas.drawArc(oval, -90, 360f * (percent / 100f), false, ringPaint);

        String label = percent + "%";
        float y = h / 2f - (textPaint.descent() + textPaint.ascent()) / 2f;
        canvas.drawText(label, w / 2f, y, textPaint);
    }
}
