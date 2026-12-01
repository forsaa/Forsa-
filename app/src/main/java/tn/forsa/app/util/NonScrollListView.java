package tn.forsa.app.util;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.ListView;

/**
 * Role: ListView subclass that expands to display all items inside a ScrollView
 * (used for the document checklist inside OpportunityDetailsActivity).
 */
public class NonScrollListView extends ListView {

    public NonScrollListView(Context context) {
        super(context);
    }

    public NonScrollListView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public NonScrollListView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    /**
     * Sur Android, mettre une ListView classique dans un ScrollView provoque un conflit de scroll
     * et la ListView ne s'affiche que sur 1 seule ligne de hauteur.
     * Ici, on force la ListView à calculer la hauteur totale de TOUS ses éléments d'un coup :
     * - Integer.MAX_VALUE >> 2 : taille maximale sur 30 bits (les 2 bits de poids fort d'un MeasureSpec
     *   sont réservés par Android pour encoder le mode AT_MOST / EXACTLY / UNSPECIFIED).
     */
    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int expandSpec = MeasureSpec.makeMeasureSpec(Integer.MAX_VALUE >> 2, MeasureSpec.AT_MOST);
        super.onMeasure(widthMeasureSpec, expandSpec);
    }
}
