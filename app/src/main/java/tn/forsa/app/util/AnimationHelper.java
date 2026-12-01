package tn.forsa.app.util;

import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.ProgressBar;
import android.widget.TextView;

import tn.forsa.app.R;

/**
 * Role: Pure-Android motion helper implementing Motion Design & Mobile Principles:
 * - Respects system Reduced Motion accessibility settings
 * - Uses composite-only properties (translation, scale, alpha)
 * - Uses snappy PathInterpolator(0.2, 0, 0, 1) and subtle press physics
 */
public class AnimationHelper {

    private static final PathInterpolator SNAPPY_EASE   = new PathInterpolator(0.2f, 0f, 0f, 1f);
    // MD3 Emphasized entrance — fast deceleration with a subtle overshoot feel
    private static final PathInterpolator ENTRANCE_EASE = new PathInterpolator(0.05f, 0.7f, 0.1f, 1f);
    // Gentle ambient ease-in-out for looping elements
    private static final PathInterpolator FLOAT_EASE    = new PathInterpolator(0.4f, 0f, 0.2f, 1f);

    /**
     * Vérifie si l'utilisateur a désactivé les animations dans les paramètres d'accessibilité Android.
     * Si oui, nos méthodes appliquent directement la valeur finale sans animer.
     */
    public static boolean isReducedMotionEnabled(Context context) {
        if (context == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!ValueAnimator.areAnimatorsEnabled()) {
                return true;
            }
        }
        float scale = Settings.Global.getFloat(
                context.getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f
        );
        return scale == 0f;
    }

    /**
     * Smoothly animates an integer counter from 0 to targetValue (e.g. dashboard stats).
     */
    public static void animateCount(final TextView textView, int targetValue) {
        if (textView == null) {
            return;
        }
        if (targetValue <= 0 || isReducedMotionEnabled(textView.getContext())) {
            textView.setText(String.valueOf(Math.max(0, targetValue)));
            return;
        }
        ValueAnimator animator = ValueAnimator.ofInt(0, targetValue);
        animator.setDuration(520);
        animator.setInterpolator(SNAPPY_EASE);
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                textView.setText(String.valueOf(animation.getAnimatedValue()));
            }
        });
        animator.start();
    }

    /**
     * Anime une ProgressBar de sa valeur actuelle jusqu'à targetProgress.
     * Astuce clé : on stocke l'animateur en cours dans le Tag de la vue (bar.setTag) afin de pouvoir
     * l'annuler proprement si une nouvelle valeur arrive avant la fin (évite les tremblements).
     */
    public static void animateProgress(final ProgressBar bar, int targetProgress) {
        if (bar == null) {
            return;
        }
        int clamped = Math.max(0, Math.min(bar.getMax(), targetProgress));
        if (isReducedMotionEnabled(bar.getContext())) {
            bar.setProgress(clamped);
            return;
        }
        // Récupère et annule l'ancien ObjectAnimator s'il tourne encore sur cette barre
        Object running = bar.getTag(R.id.tag_progress_animator);
        if (running instanceof ObjectAnimator) {
            ((ObjectAnimator) running).cancel();
        }
        ObjectAnimator anim = ObjectAnimator.ofInt(bar, "progress", bar.getProgress(), clamped);
        anim.setDuration(520);
        anim.setInterpolator(SNAPPY_EASE);
        bar.setTag(R.id.tag_progress_animator, anim);
        anim.start();
    }

    /**
     * Smoothly animates a decimal MSD grade counter (e.g. 0.00 / 20 -> 13.56 / 20).
     */
    public static void animateDecimalScore(final TextView textView, double startVal, double endVal, final String suffix) {
        if (textView == null) {
            return;
        }
        if (isReducedMotionEnabled(textView.getContext())) {
            textView.setText(String.format(java.util.Locale.US, "%.2f%s", endVal, suffix));
            return;
        }
        ValueAnimator anim = ValueAnimator.ofFloat((float) startVal, (float) endVal);
        anim.setDuration(520);
        anim.setInterpolator(SNAPPY_EASE);
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator a) {
                float val = (float) a.getAnimatedValue();
                textView.setText(String.format(java.util.Locale.US, "%.2f%s", val, suffix));
            }
        });
        anim.start();
    }

    /**
     * Staggers a snappy fade-in and upward slide across dashboard cards.
     */
    public static void staggerFadeSlideUp(View... views) {
        for (int i = 0; i < views.length; i++) {
            View v = views[i];
            if (v == null) {
                continue;
            }
            if (isReducedMotionEnabled(v.getContext())) {
                v.setAlpha(1f);
                v.setTranslationY(0f);
                continue;
            }
            v.setAlpha(0f);
            v.setTranslationY(24f);
            v.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(i * 65L)
                    .setDuration(320L)
                    .setInterpolator(SNAPPY_EASE)
                    .start();
        }
    }

    /**
     * Gives a subtle tactile spring-back pulse when tapping a card or tab.
     */
    public static void pulseTap(final View view) {
        if (view == null || isReducedMotionEnabled(view.getContext())) {
            return;
        }
        view.animate()
                .scaleX(0.96f)
                .scaleY(0.96f)
                .setDuration(80)
                .setInterpolator(new AccelerateInterpolator())
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        view.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(140)
                                .setInterpolator(new OvershootInterpolator(1.5f))
                                .start();
                    }
                })
                .start();
    }

    /**
     * Attaches subtle touch-down / touch-up scale feedback without stealing click events.
     */
    public static void attachTouchScale(View... views) {
        for (int i = 0; i < views.length; i++) {
            View v = views[i];
            if (v == null) {
                continue;
            }
            v.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View target, MotionEvent event) {
                    if (isReducedMotionEnabled(target.getContext())) {
                        return false;
                    }
                    int action = event.getActionMasked();
                    if (action == MotionEvent.ACTION_DOWN) {
                        target.animate().scaleX(0.97f).scaleY(0.97f).setDuration(90).start();
                    } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                        target.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(150)
                                .setInterpolator(new OvershootInterpolator(1.4f))
                                .start();
                    }
                    return false;
                }
            });
        }
    }

    /**
     * Starts an Activity with a smooth slide-in-right transition (respecting Reduced Motion).
     */
    public static void startActivityAnimated(Context context, Intent intent) {
        if (isReducedMotionEnabled(context)) {
            context.startActivity(intent);
            return;
        }
        Bundle options = ActivityOptions.makeCustomAnimation(
                context,
                R.anim.slide_in_right,
                R.anim.slide_out_left
        ).toBundle();
        context.startActivity(intent, options);
    }

    /**
     * Finishes an Activity with a smooth slide-out-right transition.
     */
    @SuppressWarnings("deprecation")
    public static void finishAnimated(Activity activity) {
        activity.finish();
        if (!isReducedMotionEnabled(activity)) {
            activity.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        }
    }

    /**
     * Staggered entrance with the MD3 Emphasized easing — each element falls from
     * 36dp above, with per-element delay (standard 65ms budget).
     * Better than staggerFadeSlideUp because the emphasized curve has a subtle
     * "settle" that makes cards feel like physical paper landing.
     */
    public static void staggerDropSettle(View... views) {
        for (int i = 0; i < views.length; i++) {
            View v = views[i];
            if (v == null) continue;
            if (isReducedMotionEnabled(v.getContext())) {
                v.setAlpha(1f);
                v.setTranslationY(0f);
                continue;
            }
            v.setAlpha(0f);
            v.setTranslationY(36f);
            v.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(i * 65L)
                    .setDuration(400L)
                    .setInterpolator(ENTRANCE_EASE)
                    .start();
        }
    }

    /**
     * Card entrance from each of the four corners — first card from bottom-left,
     * second from bottom-right, third from top-left, fourth from top-right.
     * Gives grid cards a "spreading" feel instead of all coming from one direction.
     */
    public static void cornerEntrance(View... views) {
        float[][] offsets = {
                { -24f,  24f },  // bottom-left  → slide right + up
                {  24f,  24f },  // bottom-right → slide left + up
                { -24f, -24f },  // top-left     → slide right + down
                {  24f, -24f },  // top-right    → slide left + down
        };
        for (int i = 0; i < views.length; i++) {
            View v = views[i];
            if (v == null) continue;
            if (isReducedMotionEnabled(v.getContext())) {
                v.setAlpha(1f);
                v.setTranslationX(0f);
                v.setTranslationY(0f);
                continue;
            }
            float[] off = offsets[i % offsets.length];
            v.setAlpha(0f);
            v.setTranslationX(off[0]);
            v.setTranslationY(off[1]);
            v.animate()
                    .alpha(1f)
                    .translationX(0f)
                    .translationY(0f)
                    .setStartDelay(80L + i * 55L)
                    .setDuration(360L)
                    .setInterpolator(ENTRANCE_EASE)
                    .start();
        }
    }

    /**
     * Morphs a view's background color from one color to another.
     * Uses ArgbEvaluator so intermediate colors pass through hue space correctly.
     */
    public static void morphBackgroundColor(View view, int fromColor, int toColor) {
        if (view == null) return;
        if (isReducedMotionEnabled(view.getContext())) {
            view.setBackgroundColor(toColor);
            return;
        }
        ValueAnimator anim = ValueAnimator.ofObject(new ArgbEvaluator(), fromColor, toColor);
        anim.setDuration(300);
        anim.setInterpolator(SNAPPY_EASE);
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                view.setBackgroundColor((int) animation.getAnimatedValue());
            }
        });
        anim.start();
    }

    /**
     * Reveals a view with a scale-from-center + fade (like a dialog pop).
     * Good for eligibility badge / status chip updates.
     */
    public static void revealPop(View view) {
        if (view == null) return;
        if (isReducedMotionEnabled(view.getContext())) {
            view.setAlpha(1f);
            view.setScaleX(1f);
            view.setScaleY(1f);
            return;
        }
        view.setAlpha(0f);
        view.setScaleX(0.72f);
        view.setScaleY(0.72f);
        view.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(280)
                .setInterpolator(new OvershootInterpolator(1.6f))
                .start();
    }

    /**
     * Error shake — 3 horizontal oscillations. Used when eligibility check fails.
     */
    public static void shakeError(View view) {
        if (view == null || isReducedMotionEnabled(view.getContext())) return;
        ObjectAnimator shake = ObjectAnimator.ofFloat(view, "translationX",
                0f, -14f, 14f, -10f, 10f, -6f, 6f, 0f);
        shake.setDuration(380);
        shake.setInterpolator(new DecelerateInterpolator());
        shake.start();
    }

    /**
     * Starts an Activity with a shared-element transition on the given pair.
     * Falls back to slide transition if Build < L or reduced motion.
     */
    public static void startActivityShared(Activity activity, Intent intent,
                                            View sharedElement, String transitionName) {
        if (isReducedMotionEnabled(activity)
                || Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            startActivityAnimated(activity, intent);
            return;
        }
        if (sharedElement != null) {
            sharedElement.setTransitionName(transitionName);
        }
        Bundle options = ActivityOptions.makeSceneTransitionAnimation(
                activity, sharedElement, transitionName).toBundle();
        activity.startActivity(intent, options);
    }
}
