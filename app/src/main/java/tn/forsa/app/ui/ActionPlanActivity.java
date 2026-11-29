package tn.forsa.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

import tn.forsa.app.R;
import tn.forsa.app.adapter.ActionPlanAdapter;
import tn.forsa.app.data.DataStore;
import tn.forsa.app.engine.ActionPlanBuilder;
import tn.forsa.app.model.ActionItem;
import tn.forsa.app.util.AnimationHelper;
import tn.forsa.app.util.BottomNavHelper;

/**
 * Role: Displays the personalized 90-day prioritized action plan ("Tes 90 prochains jours").
 * Uses ActionPlanBuilder to compute 3-5 concrete steps from the Student Passport and opportunities.
 */
public class ActionPlanActivity extends AppCompatActivity {

    private TextView tvPlanProgress;
    private ProgressBar pbPlanProgress;
    private Button btnEditPassportFromPlan;
    private Button btnSharePlan;
    private ListView lvActionPlan;
    private TextView tvEmptyPlan;

    private final ArrayList<ActionItem> planItems = new ArrayList<>();
    private ActionPlanAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_action_plan);

        DataStore.initIfNeeded();

        bindViews();
        setupAdapter();
        setupButtons();
        BottomNavHelper.setup(this, BottomNavHelper.TAB_PLAN);

        refreshPlan();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshPlan();
    }

    private void bindViews() {
        tvPlanProgress = findViewById(R.id.tvPlanProgress);
        pbPlanProgress = findViewById(R.id.pbPlanProgress);
        btnEditPassportFromPlan = findViewById(R.id.btnEditPassportFromPlan);
        btnSharePlan = findViewById(R.id.btnSharePlan);
        lvActionPlan = findViewById(R.id.lvActionPlan);
        tvEmptyPlan = findViewById(R.id.tvEmptyPlan);
    }

    private void setupAdapter() {
        adapter = new ActionPlanAdapter(this, planItems, new ActionPlanAdapter.OnActionInteractionListener() {
            @Override
            public void onActionCheckedChanged() {
                updateProgressLabel();
            }

            @Override
            public void onActionRowClicked(ActionItem item) {
                navigateFromAction(item);
            }
        });
        lvActionPlan.setAdapter(adapter);
    }

    private void setupButtons() {
        btnEditPassportFromPlan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AnimationHelper.startActivityAnimated(
                        ActionPlanActivity.this,
                        new Intent(ActionPlanActivity.this, PassportActivity.class)
                );
            }
        });

        btnSharePlan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareActionPlan();
            }
        });
    }

    private void shareActionPlan() {
        StringBuilder sb = new StringBuilder();
        sb.append("Forsa — Mon plan sur 90 jours\n\n");
        for (int i = 0; i < planItems.size(); i++) {
            ActionItem item = planItems.get(i);
            String mark = item.isCompleted() ? "[OK] " : "[ ] ";
            sb.append(mark)
                    .append(i + 1).append(". ")
                    .append(item.getTitle())
                    .append(" (").append(item.getTimeframe()).append(")\n")
                    .append("   ").append(item.getDescription()).append("\n\n");
        }
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.action_plan_title));
        shareIntent.putExtra(Intent.EXTRA_TEXT, sb.toString());
        startActivity(Intent.createChooser(shareIntent, getString(R.string.plan_btn_share)));
    }

    private void refreshPlan() {
        planItems.clear();
        planItems.addAll(ActionPlanBuilder.buildPlan(DataStore.currentStudent, DataStore.opportunities));
        adapter.notifyDataSetChanged();
        updateProgressLabel();

        if (planItems.isEmpty()) {
            lvActionPlan.setVisibility(View.GONE);
            tvEmptyPlan.setVisibility(View.VISIBLE);
        } else {
            lvActionPlan.setVisibility(View.VISIBLE);
            tvEmptyPlan.setVisibility(View.GONE);
        }
    }

    private void updateProgressLabel() {
        int done = 0;
        for (int i = 0; i < planItems.size(); i++) {
            if (planItems.get(i).isCompleted()) {
                done++;
            }
        }
        tvPlanProgress.setText(getString(R.string.plan_progress_format, done, planItems.size()));
        int pct = planItems.isEmpty() ? 0 : Math.round((done * 100f) / planItems.size());
        AnimationHelper.animateProgress(pbPlanProgress, pct);
    }

    private void navigateFromAction(ActionItem item) {
        String type = item.getTargetType();
        if (ActionItem.TARGET_PASSPORT.equals(type)) {
            AnimationHelper.startActivityAnimated(this, new Intent(this, PassportActivity.class));
        } else if (ActionItem.TARGET_OPPORTUNITY.equals(type) && item.getRelatedOpportunityId() != -1) {
            Intent intent = new Intent(this, OpportunityDetailsActivity.class);
            intent.putExtra(OpportunitiesActivity.EXTRA_OPPORTUNITY_ID, item.getRelatedOpportunityId());
            AnimationHelper.startActivityAnimated(this, intent);
        } else if (ActionItem.TARGET_ADVISOR.equals(type)) {
            AnimationHelper.startActivityAnimated(this, new Intent(this, EmployeesActivity.class));
        } else {
            AnimationHelper.startActivityAnimated(this, new Intent(this, OpportunitiesActivity.class));
        }
    }
}
