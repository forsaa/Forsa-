package tn.forsa.app.design;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

import tn.forsa.app.R;

/**
 * OctagonAvatarView: an 8-sided avatar with the initials inside (replaces photos).
 * Same outline as the Stitch design (clip-path polygon 30%/70%).
 * Usage: avatar.setInitials(OctagonAvatarView.initialsOf("Sarra Trabelsi")); avatar.setFillColor(color);
 */
public class OctagonAvatarView extends View {

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path octagon = new Path();
    private String initials = "";

    public OctagonAvatarView(Context context, AttributeSet attrs) {
        super(context, attrs);
        int fill = ContextCompat.getColor(context, R.color.ink);
        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.OctagonAvatarView);
            fill = a.getColor(R.styleable.OctagonAvatarView_fillColor, fill);
            String txt = a.getString(R.styleable.OctagonAvatarView_initials);
            if (txt != null) initials = txt;
            a.recycle();
        }
        fillPaint.setColor(fill);
        textPaint.setColor(ContextCompat.getColor(context, R.color.chaux));
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
    }

    /** "Sarra Trabelsi" -> "ST" (first letter of the first two words). */
    public static String initialsOf(String fullName) {
        if (fullName == null) return "";
        String[] parts = fullName.trim().split("\\s+");
        String result = "";
        for (int i = 0; i < parts.length && result.length() < 2; i++) {
            if (!parts[i].isEmpty()) result += parts[i].substring(0, 1).toUpperCase();
        }
        return result;
    }

    public void setInitials(String value) { initials = value; invalidate(); }
    public void setFillColor(int color) { fillPaint.setColor(color); invalidate(); }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        float a = w * 0.3f, b = w * 0.7f, c = h * 0.3f, d = h * 0.7f;
        octagon.reset();
        octagon.moveTo(a, 0);  octagon.lineTo(b, 0);
        octagon.lineTo(w, c);  octagon.lineTo(w, d);
        octagon.lineTo(b, h);  octagon.lineTo(a, h);
        octagon.lineTo(0, d);  octagon.lineTo(0, c);
        octagon.close();
        textPaint.setTextSize(h * 0.36f);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawPath(octagon, fillPaint);
        float baseline = getHeight() / 2f - (textPaint.descent() + textPaint.ascent()) / 2f;
        canvas.drawText(initials, getWidth() / 2f, baseline, textPaint);
    }
}

