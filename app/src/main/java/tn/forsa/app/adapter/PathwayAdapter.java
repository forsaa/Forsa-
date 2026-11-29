package tn.forsa.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import java.util.ArrayList;

import tn.forsa.app.R;
import tn.forsa.app.model.PathwayItem;

/**
 * Role: Connects the 4 student pathways to the GridView on MainActivity.
 * Follows the same BaseAdapter + static ViewHolder pattern as EmployeeAdapter.
 */
public class PathwayAdapter extends BaseAdapter {

    private final Context context;
    private final ArrayList<PathwayItem> pathways;

    public PathwayAdapter(Context context, ArrayList<PathwayItem> pathways) {
        this.context = context;
        this.pathways = pathways;
    }

    @Override
    public int getCount() {
        return pathways.size();
    }

    @Override
    public Object getItem(int position) {
        return pathways.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_pathway_card, parent, false);
            holder = new ViewHolder();
            holder.viewAccent = convertView.findViewById(R.id.viewPathwayAccent);
            holder.tvIcon = convertView.findViewById(R.id.tvPathwayIcon);
            holder.tvTitle = convertView.findViewById(R.id.tvPathwayTitle);
            holder.tvSubtitle = convertView.findViewById(R.id.tvPathwaySubtitle);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        PathwayItem item = pathways.get(position);
        holder.viewAccent.setBackgroundColor(ContextCompat.getColor(context, item.getAccentColorRes()));
        holder.tvIcon.setText(getIconForCategory(item.getCategoryKey()));
        holder.tvTitle.setText(item.getTitle());
        holder.tvSubtitle.setText(item.getSubtitle());

        return convertView;
    }

    private String getIconForCategory(String categoryKey) {
        if ("MASTER_TN".equals(categoryKey)) {
            return "\uD83C\uDF93";
        } else if ("SCHOLARSHIP_ABROAD".equals(categoryKey)) {
            return "\u2708\uFE0F";
        } else if ("JOB".equals(categoryKey)) {
            return "\uD83D\uDCBC";
        } else if ("FREELANCE".equals(categoryKey)) {
            return "\uD83D\uDE80";
        }
        return "\u2B50";
    }

    static class ViewHolder {
        View viewAccent;
        TextView tvIcon;
        TextView tvTitle;
        TextView tvSubtitle;
    }
}
