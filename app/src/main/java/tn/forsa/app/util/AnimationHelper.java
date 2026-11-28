package tn.forsa.app.util;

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

    private static final PathInterpolator SNAPPY_EASE = new PathInterpolator(0.2f, 0f, 0f, 1f);

    /**
     * Checks Android's "Remove animations" / Animator duration scale accessibility setting.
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
     * Animates a ProgressBar smoothly from its current progress to targetProgress.
     */
    public static void animateProgress(ProgressBar bar, int targetProgress) {
        if (bar == null) {
            return;
        }
        int clamped = Math.max(0, Math.min(bar.getMax(), targetProgress));
        if (isReducedMotionEnabled(bar.getContext())) {
            bar.setProgress(clamped);
            return;
        }
        ObjectAnimator anim = ObjectAnimator.ofInt(bar, "progress", bar.getProgress(), clamped);
        anim.setDuration(380);
        anim.setInterpolator(SNAPPY_EASE);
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
}
