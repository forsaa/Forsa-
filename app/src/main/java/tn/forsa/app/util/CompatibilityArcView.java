package tn.forsa.app.util;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.PathInterpolator;

import androidx.core.content.ContextCompat;

import tn.forsa.app.R;

/**
 * Role: Lightweight custom Canvas arc gauge displaying an opportunity's
 * published-criteria compatibility percentage with a smooth animated sweep.
 */
public class CompatibilityArcView extends View {

    private Paint trackPaint;
    private Paint arcPaint;
    private Paint textPaint;
    private final RectF arcBounds = new RectF();

    private int targetPercent = 0;
    private float animatedPercent = 0f;
    private int arcColor;

    public CompatibilityArcView(Context context) {
        super(context);
        init(context);
    }

    public CompatibilityArcView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public CompatibilityArcView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        arcColor = ContextCompat.getColor(context, R.color.color_primary);

        trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        trackPaint.setColor(ContextCompat.getColor(context, R.color.color_primary_light));

        arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
        arcPaint.setColor(arcColor);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);
        textPaint.setColor(ContextCompat.getColor(context, R.color.color_text_primary));
    }

    public void setCompatibility(int percent, int colorInt) {
        this.targetPercent = Math.max(0, Math.min(100, percent));
        this.arcColor = colorInt;
        this.arcPaint.setColor(colorInt);

        if (AnimationHelper.isReducedMotionEnabled(getContext())) {
            this.animatedPercent = this.targetPercent;
            invalidate();
            return;
        }

        ValueAnimator animator = ValueAnimator.ofFloat(0f, (float) this.targetPercent);
        animator.setDuration(620);
        animator.setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f));
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                animatedPercent = (Float) animation.getAnimatedValue();
                invalidate();
            }
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth();
        int h = getHeight();
        int size = Math.min(w, h);
        float strokeWidth = Math.max(10f, size * 0.11f);

        trackPaint.setStrokeWidth(strokeWidth);
        arcPaint.setStrokeWidth(strokeWidth);
        textPaint.setTextSize(size * 0.24f);

        float pad = strokeWidth / 2f + 4f;
        arcBounds.set(pad, pad, size - pad, size - pad);

        canvas.drawArc(arcBounds, 0f, 360f, false, trackPaint);

        float sweep = (animatedPercent / 100f) * 360f;
        canvas.drawArc(arcBounds, -90f, sweep, false, arcPaint);

        String label = Math.round(animatedPercent) + "%";
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float textY = (size / 2f) - ((fm.ascent + fm.descent) / 2f);
        canvas.drawText(label, size / 2f, textY, textPaint);
    }
}
