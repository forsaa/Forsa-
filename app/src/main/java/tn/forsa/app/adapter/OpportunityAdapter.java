package tn.forsa.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;

import tn.forsa.app.R;
import tn.forsa.app.data.DataStore;
import tn.forsa.app.design.MiniRingView;
import tn.forsa.app.design.StatusStyle;
import tn.forsa.app.engine.EligibilityEngine;
import tn.forsa.app.model.EligibilityResult;
import tn.forsa.app.model.Opportunity;

/**
 * Role: Connects the filtered list of opportunities to the ListView in OpportunitiesActivity.
 * Uses BaseAdapter + ViewHolder with the Indigo ticket-card layout.
 */
public class OpportunityAdapter extends BaseAdapter {

    private final Context context;
    private final ArrayList<Opportunity> displayedOpportunities;

    public OpportunityAdapter(Context context, ArrayList<Opportunity> displayedOpportunities) {
        this.context = context;
        this.displayedOpportunities = displayedOpportunities;
    }

    @Override
    public int getCount() {
        return displayedOpportunities.size();
    }

    @Override
    public Object getItem(int position) {
        return displayedOpportunities.get(position);
    }

    @Override
    public long getItemId(int position) {
        return displayedOpportunities.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_opportunity, parent, false);
            holder = new ViewHolder();
            holder.tvOppCategory = convertView.findViewById(R.id.tvOppCategory);
            holder.tvOppTitle = convertView.findViewById(R.id.tvOppTitle);
            holder.tvOppInstitution = convertView.findViewById(R.id.tvOppInstitution);
            holder.tvOppStamp = convertView.findViewById(R.id.tvOppStamp);
            holder.viewPerforation = convertView.findViewById(R.id.viewPerforation);
            holder.ringOppCompat = convertView.findViewById(R.id.ringOppCompat);
            holder.tvOppReason = convertView.findViewById(R.id.tvOppReason);
            holder.tvOppDeadline = convertView.findViewById(R.id.tvOppDeadline);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Opportunity opportunity = displayedOpportunities.get(position);
        EligibilityResult result = EligibilityEngine.evaluate(DataStore.currentStudent, opportunity);

        holder.tvOppCategory.setText(opportunity.getCategoryLabel());
        holder.tvOppTitle.setText(opportunity.getTitle());
        holder.tvOppInstitution.setText(opportunity.getInstitution());
        // Applique dynamiquement la couleur, le texte et la rotation du tampon (ELIGIBLE, NON ELIGIBLE, etc.)
        StatusStyle.apply(holder.tvOppStamp, result.getStatus().name());
        // OBLIGATOIRE sur Android pour afficher une ligne pointillée (dashGap) en XML :
        // l'accélération matérielle (GPU) ignore les pointillés sur un <shape android:shape="line">.
        holder.viewPerforation.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        holder.ringOppCompat.setPercent(result.getCompatibilityPercent());

        if (result.getReasons() != null && !result.getReasons().isEmpty()) {
            holder.tvOppReason.setText(result.getReasons().get(0));
        } else {
            holder.tvOppReason.setText(opportunity.getNotes());
        }

        // Long.MAX_VALUE est retourné par getDaysLeft() quand l'opportunité n'a pas de date limite ("En continu")
        long daysLeft = EligibilityEngine.getDaysLeft(opportunity.getDeadline());
        if (daysLeft == Long.MAX_VALUE) {
            holder.tvOppDeadline.setText(R.string.deadline_continuous);
        } else if (daysLeft < 0) {
            holder.tvOppDeadline.setText(R.string.deadline_closed);
        } else {
            holder.tvOppDeadline.setText("J-" + daysLeft + " (" + opportunity.getDeadline() + ")");
        }

        return convertView;
    }

    static class ViewHolder {
        TextView tvOppCategory;
        TextView tvOppTitle;
        TextView tvOppInstitution;
        TextView tvOppStamp;
        View viewPerforation;
        MiniRingView ringOppCompat;
        TextView tvOppReason;
        TextView tvOppDeadline;
    }
}
