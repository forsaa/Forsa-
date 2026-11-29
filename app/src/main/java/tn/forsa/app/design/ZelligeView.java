package tn.forsa.app.design;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

import tn.forsa.app.R;

/**
 * ZelligeView: a faint repeating geometric pattern (diamond + circle + inner diamond),
 * inspired by Tunisian zellige tiles. It is only a texture: put it behind a hero.
 * How it works: we build ONE tile as a Path, then onDraw() repeats it in two loops.
 */
public class ZelligeView extends View {

    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path diamond = new Path();
    private final Path innerDiamond = new Path();
    private float cell;

    public ZelligeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        float density = getResources().getDisplayMetrics().density;
        cell = 48 * density;
        int line = ContextCompat.getColor(context, R.color.ink_pale);
        int accent = ContextCompat.getColor(context, R.color.terracotta_soft);

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.ZelligeView);
            cell = a.getDimension(R.styleable.ZelligeView_cellSize, cell);
            line = a.getColor(R.styleable.ZelligeView_lineColor, line);
            accent = a.getColor(R.styleable.ZelligeView_accentColor, accent);
            a.recycle();
        }

        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(density);
        linePaint.setColor(line);
        linePaint.setAlpha(45);          // very faint: 18% opacity

        accentPaint.setStyle(Paint.Style.STROKE);
        accentPaint.setStrokeWidth(density * 0.7f);
        accentPaint.setColor(accent);
        accentPaint.setAlpha(60);

        buildTile();
    }

    /** Builds the two diamonds of one tile, between (0,0) and (cell,cell). */
    private void buildTile() {
        float h = cell / 2f;
        diamond.reset();
        diamond.moveTo(h, 0);
        diamond.lineTo(cell, h);
        diamond.lineTo(h, cell);
        diamond.lineTo(0, h);
        diamond.close();

        float q = cell / 6f;             // inner diamond is smaller
        innerDiamond.reset();
        innerDiamond.moveTo(h, q);
        innerDiamond.lineTo(cell - q, h);
        innerDiamond.lineTo(h, cell - q);
        innerDiamond.lineTo(q, h);
        innerDiamond.close();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        for (float y = 0; y < getHeight(); y += cell) {
            for (float x = 0; x < getWidth(); x += cell) {
                canvas.save();
                canvas.translate(x, y);
                canvas.drawPath(diamond, linePaint);
                canvas.drawCircle(cell / 2f, cell / 2f, cell / 6f, linePaint);
                canvas.drawPath(innerDiamond, accentPaint);
                canvas.restore();
            }
        }
    }
}

