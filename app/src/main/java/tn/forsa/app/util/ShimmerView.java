package tn.forsa.app.util;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

/**
 * Role: Ambient shimmer sweep — the "secondary motion layer" on stat cards.
 *
 * A transparent overlay that draws a moving translucent highlight gradient
 * sweeping left-to-right on a 2.2s loop. Place this as a foreground overlay
 * via FrameLayout over any card.  Uses View's own width — no dependency on
 * the wrapped view's internals.
 *
 * Respects Reduced Motion: does not start animator when animations are disabled.
 *
 * Usage in XML (wrap a card):
 *   <FrameLayout>
 *     <LinearLayout ... /> <!-- the real card content -->
 *     <tn.forsa.app.util.ShimmerView
 *         android:layout_width="match_parent"
 *         android:layout_height="match_parent"
 *         android:clickable="false"
 *         android:focusable="false" />
 *   </FrameLayout>
 */
public class ShimmerView extends View {

    private static final int   SHIMMER_COLOR_MID  = 0x26FFFFFF; // ~15% white
    private static final int   SHIMMER_COLOR_EDGE = 0x00FFFFFF; // transparent

    private final Paint shimmerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix shaderMatrix = new Matrix();
    private LinearGradient shimmerGradient;
    private float progress = 0f;  // 0 → 1 across view width
    private ValueAnimator shimmerAnimator;

    public ShimmerView(Context context) {
        super(context);
        init();
    }
    public ShimmerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    public ShimmerView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setLayerType(LAYER_TYPE_HARDWARE, null);
        setWillNotDraw(false);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!AnimationHelper.isReducedMotionEnabled(getContext())) {
            startShimmer();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (shimmerAnimator != null) shimmerAnimator.cancel();
    }

    private void startShimmer() {
        shimmerAnimator = ValueAnimator.ofFloat(-0.4f, 1.4f);
        shimmerAnimator.setDuration(2200);
        shimmerAnimator.setStartDelay(600); // slight offset so cards feel staggered
        shimmerAnimator.setRepeatCount(ValueAnimator.INFINITE);
        shimmerAnimator.setRepeatMode(ValueAnimator.RESTART);
        shimmerAnimator.setInterpolator(new android.view.animation.LinearInterpolator());
        shimmerAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator anim) {
                progress = (float) anim.getAnimatedValue();
                invalidate();
            }
        });
        shimmerAnimator.start();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        if (w <= 0) return;
        float bandW = w * 0.6f;
        shimmerGradient = new LinearGradient(
                -bandW / 2f, 0, bandW / 2f, 0,
                new int[]{ SHIMMER_COLOR_EDGE, SHIMMER_COLOR_MID, SHIMMER_COLOR_EDGE },
                new float[]{ 0f, 0.5f, 1f },
                Shader.TileMode.CLAMP
        );
        shimmerPaint.setShader(shimmerGradient);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0 || shimmerGradient == null) return;

        shaderMatrix.setTranslate(progress * w, 0f);
        shimmerGradient.setLocalMatrix(shaderMatrix);
        canvas.drawRect(0, 0, w, h, shimmerPaint);
    }
}
