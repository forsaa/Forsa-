package tn.forsa.app.design;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Build;
import android.provider.Settings;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.PathInterpolator;

import androidx.core.content.ContextCompat;

import tn.forsa.app.R;

/**
 * ArchGaugeView: a half-circle (arch) gauge.
 *  - setProgress(0..1)  fills the arch from left to right.
 *  - setPin(0..1)       draws a threshold marker (example: MSD 12.5/20 -> 0.625). Use -1 to hide it.
 * Texts (the number in the middle) are normal TextViews placed on top in the layout.
 * Used for: MSD on the Passport, compatibility on the opportunity details.
 */
public class ArchGaugeView extends View {

    private static final PathInterpolator EASING = new PathInterpolator(0.2f, 0f, 0f, 1f);

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private float stroke;
    private float progress = 0f;   // value currently drawn
    private float pin = -1f;       // threshold position, -1 = none
    private float pendingTarget = -1f;
    private boolean pendingAnimate = false;
    private ValueAnimator animator;

    public ArchGaugeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        float density = getResources().getDisplayMetrics().density;
        stroke = 14 * density;

        int track = ContextCompat.getColor(context, R.color.chaux_highest);
        int prog = ContextCompat.getColor(context, R.color.ink);
        int pinColor = ContextCompat.getColor(context, R.color.terracotta);
        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.ArchGaugeView);
            track = a.getColor(R.styleable.ArchGaugeView_trackColor, track);
            prog = a.getColor(R.styleable.ArchGaugeView_progressColor, prog);
            pinColor = a.getColor(R.styleable.ArchGaugeView_pinColor, pinColor);
            a.recycle();
        }
        for (Paint p : new Paint[]{trackPaint, progressPaint}) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(stroke);
            p.setStrokeCap(Paint.Cap.ROUND);
        }
        trackPaint.setColor(track);
        progressPaint.setColor(prog);
        pinPaint.setStyle(Paint.Style.STROKE);
        pinPaint.setStrokeWidth(3 * density);
        pinPaint.setStrokeCap(Paint.Cap.ROUND);
        pinPaint.setColor(pinColor);
    }

    /** Sets the filled part (0..1). animate=true makes it grow smoothly. */
    public void setProgress(float target, boolean animate) {
        target = Math.max(0f, Math.min(1f, target));
        if (getWidth() == 0) {
            pendingTarget = target;
            pendingAnimate = animate;
            return;
        }
        if (animator != null) {
            animator.cancel();
        }
        if (!animate || isReducedMotionEnabled()) {
            progress = target;
            invalidate();
            return;
        }
        animator = ValueAnimator.ofFloat(progress, target);
        animator.setDuration(520);
        animator.setInterpolator(EASING);
        animator.addUpdateListener(a -> {
            progress = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    public float getProgress() {
        return progress;
    }

    /** Position of the threshold marker (0..1), or -1 to hide it. */
    public void setPin(float fraction) {
        pin = fraction;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        int h = (int) (w / 2f + stroke);          // an arch is half as tall as it is wide
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float r = (w - stroke) / 2f;
        float cx = w / 2f;
        float cy = r + stroke / 2f;
        oval.set(cx - r, cy - r, cx + r, cy + r);

        if (pendingTarget >= 0f) {
            float target = pendingTarget;
            boolean anim = pendingAnimate;
            pendingTarget = -1f;
            setProgress(target, anim);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawArc(oval, 180, 180, false, trackPaint);
        if (progress > 0f) {
            canvas.drawArc(oval, 180, 180 * progress, false, progressPaint);
        }

        if (pin >= 0f) {
            double angle = Math.PI + Math.PI * pin;   // 180 degrees (left) to 360 degrees (right)
            float cx = oval.centerX(), cy = oval.centerY(), r = oval.width() / 2f;
            float inner = r - stroke * 0.9f, outer = r + stroke * 0.9f;
            canvas.drawLine(cx + (float) Math.cos(angle) * inner, cy + (float) Math.sin(angle) * inner,
                    cx + (float) Math.cos(angle) * outer, cy + (float) Math.sin(angle) * outer, pinPaint);
        }
    }

    private boolean isReducedMotionEnabled() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!ValueAnimator.areAnimatorsEnabled()) {
                return true;
            }
        }
        try {
            float scale = Settings.Global.getFloat(
                    getContext().getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1.0f
            );
            return scale == 0f;
        } catch (Exception e) {
            return false;
        }
    }
}
