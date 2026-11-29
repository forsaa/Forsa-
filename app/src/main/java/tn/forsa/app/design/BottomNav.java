package tn.forsa.app.design;

import android.app.Activity;
import android.content.Intent;
import android.view.View;

import tn.forsa.app.ui.EmployeesActivity;
import tn.forsa.app.ui.MainActivity;
import tn.forsa.app.ui.OpportunitiesActivity;
import tn.forsa.app.ui.PassportActivity;
import tn.forsa.app.R;

/**
 * BottomNav: wires the <include layout="@layout/nav_bottom"/> bar on any screen.
 * Call BottomNav.setup(this, BottomNav.OPPS) in onCreate(). It marks the active tab
 * (android:selected -> terracotta color + indicator) and opens the other screens with an Intent.
 */
public class BottomNav {
    public static final int HOME = 0, OPPS = 1, ADVISORS = 2, PASSPORT = 3;

    public static void setup(final Activity activity, final int active) {
        int[] ids = {R.id.navHome, R.id.navOpps, R.id.navAdvisors, R.id.navPassport};
        final Class<?>[] targets = {MainActivity.class, OpportunitiesActivity.class,
                EmployeesActivity.class, PassportActivity.class};

        for (int i = 0; i < ids.length; i++) {
            View tab = activity.findViewById(ids[i]);
            tab.setSelected(i == active);          // selected state propagates to icon + label + indicator
            final int index = i;
            tab.setOnClickListener(v -> {
                if (index == active) return;
                activity.startActivity(new Intent(activity, targets[index]));
                activity.overridePendingTransition(0, 0);
                if (active != HOME) activity.finish();   // keep Home at the bottom of the back stack
            });
        }
    }
}

