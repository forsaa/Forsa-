package tn.forsa.app.util;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Camera;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

/**
 * Role: Custom ambient header background for Forsa (فرصة).
 *
 * Renders a stylised Tunisian crescent + 5-pointed star in a slow 3D tilt loop
 * using android.graphics.Camera (no OpenGL, pure Canvas). The crescent is not
 * clip-art — it is drawn from two overlapping circle arcs so it scales at any
 * density. A geometric zellige-inspired tile grid sits beneath it at a subtle
 * opacity as the ambient layer.
 *
 * Motion personality: "Calm / Elegant" — slow sine-driven 3D rotation (< 8°),
 * 4-second full cycle, ease-in-out (sine).  Respects Reduced Motion.
 *
 * Three motion layers implemented here:
 *   Primary  — crescent + star slow tilt
 *   Secondary — zellige grid counter-drifts at 30% speed (parallax offset)
 *   Ambient  — gradient bg breathing (alpha 0.08 → 0.14, 2.4s loop)
 */
public class TunisianHeaderView extends View {

    // --- Palette (matches colors.xml tokens) ---
    private static final int COLOR_DEEP_BLUE   = 0xFF11376A;
    private static final int COLOR_MID_BLUE    = 0xFF1A4A8A;
    private static final int COLOR_GOLD        = 0xFFF5A623;
    private static final int COLOR_WHITE       = 0xFFFFFFFF;
    private static final int COLOR_RED         = 0xFFC41E3A;
    private static final int COLOR_ZELLIGE     = 0x1AFFFFFF; // very subtle

    // --- Paint objects (created once, zero allocation in onDraw) ---
    private final Paint bgPaint    = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint moonPaint  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint starPaint  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stripPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF stripOval  = new RectF();

    // --- 3D rotation helper ---
    private final Camera camera = new Camera();
    private final Matrix matrix = new Matrix();

    // --- Crescent geometry paths ---
    private final Path crescentPath = new Path();
    private final Path starPath     = new Path();

    // --- Animation state ---
    private float tiltAngle   = 0f;   // -8° … +8°, drives Camera.rotateY
    private float breathAlpha = 0f;   // 0 … 1 for the ambient gradient pulse
    private float parallaxX   = 0f;   // zellige layer counter-drift
    private ValueAnimator tiltAnimator;
    private ValueAnimator breathAnimator;

    // --- Cached geometry ---
    private int w, h;
    private boolean geometryDirty = true;

    public TunisianHeaderView(Context context) {
        super(context);
        init();
    }
    public TunisianHeaderView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    public TunisianHeaderView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        // Hardware layer for smooth compositing
        setLayerType(LAYER_TYPE_HARDWARE, null);

        bgPaint.setStyle(Paint.Style.FILL);
        moonPaint.setColor(COLOR_WHITE);
        moonPaint.setStyle(Paint.Style.FILL);
        starPaint.setColor(COLOR_WHITE);
        starPaint.setStyle(Paint.Style.FILL);
        gridPaint.setColor(COLOR_ZELLIGE);
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(1f);
        stripPaint.setColor(COLOR_RED);
    }

    // ── Lifecycle ────────────────────────────────────────────────────────────

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!AnimationHelper.isReducedMotionEnabled(getContext())) {
            startAnimators();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (tiltAnimator != null) tiltAnimator.cancel();
        if (breathAnimator != null) breathAnimator.cancel();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        this.w = w;
        this.h = h;
        geometryDirty = true;
        rebuildGradient();
    }

    // ── Animators ────────────────────────────────────────────────────────────

    private void startAnimators() {
        // Primary: slow sine tilt -6° → +6°, 3.8s
        tiltAnimator = ValueAnimator.ofFloat(-6f, 6f);
        tiltAnimator.setDuration(3800);
        tiltAnimator.setRepeatCount(ValueAnimator.INFINITE);
        tiltAnimator.setRepeatMode(ValueAnimator.REVERSE);
        tiltAnimator.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        tiltAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator anim) {
                tiltAngle = (float) anim.getAnimatedValue();
                // Zellige counter-drifts at 30% speed (parallax)
                parallaxX = -tiltAngle * 0.30f * (w / 100f);
                invalidate();
            }
        });
        tiltAnimator.start();

        // Ambient: breathing alpha 0 → 1 at 2.4s
        breathAnimator = ValueAnimator.ofFloat(0f, 1f);
        breathAnimator.setDuration(2400);
        breathAnimator.setRepeatCount(ValueAnimator.INFINITE);
        breathAnimator.setRepeatMode(ValueAnimator.REVERSE);
        breathAnimator.setInterpolator(new android.view.animation.DecelerateInterpolator());
        breathAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator anim) {
                breathAlpha = (float) anim.getAnimatedValue();
                // No extra invalidate needed — tilt already drives it
            }
        });
        breathAnimator.start();
    }

    // ── Rendering ─────────────────────────────────────────────────────────────

    @Override
    protected void onDraw(Canvas canvas) {
        if (w == 0 || h == 0) return;
        if (geometryDirty) {
            buildCrescent();
            buildStar();
            geometryDirty = false;
        }

        // 1. Background gradient
        canvas.drawRect(0, 0, w, h, bgPaint);

        // 2. Ambient accent strip — a thin red arc at the very bottom
        //    alpha breathes between 0.55 and 0.85
        int stripAlpha = (int) (140 + breathAlpha * 60);
        stripPaint.setAlpha(stripAlpha);
        stripOval.set(0, h - 6f, w, h + 40f);
        canvas.drawArc(stripOval, 0, 180, false, stripPaint);

        // 3. Zellige (secondary ambient layer) — geometric square grid counter-drifting
        canvas.save();
        canvas.translate(parallaxX, 0);
        drawZelligeGrid(canvas);
        canvas.restore();

        // 4. Crescent + star — primary layer with 3D camera tilt
        canvas.save();
        applyCamera(canvas, w * 0.72f, h * 0.42f);
        canvas.drawPath(crescentPath, moonPaint);
        canvas.drawPath(starPath, starPaint);
        canvas.restore();
    }

    /**
     * Applies android.graphics.Camera rotation to simulate 3D tilt.
     * Pivot point is (px, py) in view coordinates.
     */
    private void applyCamera(Canvas canvas, float px, float py) {
        camera.save();
        camera.rotateY(tiltAngle);
        camera.rotateX(tiltAngle * 0.3f); // subtle X wobble
        camera.getMatrix(matrix);
        camera.restore();
        matrix.preTranslate(-px, -py);
        matrix.postTranslate(px, py);
        canvas.concat(matrix);
    }

    // ── Geometry builders ─────────────────────────────────────────────────────

    /**
     * Builds the Tunisian crescent path: a large white circle minus an offset
     * inner circle, producing the classic crescent arc shape.
     * Both circles computed relative to the right 30% of the header.
     */
    private void buildCrescent() {
        crescentPath.reset();

        float cx   = w * 0.72f;
        float cy   = h * 0.42f;
        float rOuter = h * 0.32f;
        float rInner = rOuter * 0.80f;
        float offsetX = rOuter * 0.28f; // inner circle is shifted right

        // Use Path.Op to subtract inner from outer
        Path outer = new Path();
        Path inner = new Path();
        outer.addCircle(cx, cy, rOuter, Path.Direction.CW);
        inner.addCircle(cx + offsetX, cy, rInner, Path.Direction.CW);
        crescentPath.op(outer, inner, Path.Op.DIFFERENCE);
    }

    /**
     * Builds a standard 5-pointed star at a fixed position relative to the crescent.
     * Star is drawn by computing 10 vertices (alternating outer/inner radius).
     */
    private void buildStar() {
        starPath.reset();

        float cx   = w * 0.72f + h * 0.07f;   // slightly to the right of crescent
        float cy   = h * 0.42f;
        float rOuter = h * 0.075f;
        float rInner = rOuter * 0.42f;
        int   numPoints = 5;
        double startAngle = -Math.PI / 2.0; // point straight up

        float[] xPts = new float[numPoints * 2];
        float[] yPts = new float[numPoints * 2];
        for (int i = 0; i < numPoints * 2; i++) {
            double angle = startAngle + i * Math.PI / numPoints;
            float r = (i % 2 == 0) ? rOuter : rInner;
            xPts[i] = cx + (float) (r * Math.cos(angle));
            yPts[i] = cy + (float) (r * Math.sin(angle));
        }

        starPath.moveTo(xPts[0], yPts[0]);
        for (int i = 1; i < numPoints * 2; i++) {
            starPath.lineTo(xPts[i], yPts[i]);
        }
        starPath.close();
    }

    /**
     * Draws a zellige-inspired square rotated grid: 45° diagonal lines creating
     * diamond shapes — a Maghrebi geometric tile pattern.
     */
    private void drawZelligeGrid(Canvas canvas) {
        float cellSize = 28f;
        // Diagonal lines (45°) going from top-left to bottom-right
        for (float d = -h; d < w + h; d += cellSize) {
            canvas.drawLine(d, 0, d + h, h, gridPaint);       // NW→SE
            canvas.drawLine(d + h, 0, d, h, gridPaint);       // NE→SW
        }
    }

    private void rebuildGradient() {
        if (w == 0 || h == 0) return;
        LinearGradient grad = new LinearGradient(
                0, 0, w * 0.4f, h,
                new int[]{ COLOR_DEEP_BLUE, COLOR_MID_BLUE },
                new float[]{ 0f, 1f },
                Shader.TileMode.CLAMP
        );
        bgPaint.setShader(grad);
    }
}
