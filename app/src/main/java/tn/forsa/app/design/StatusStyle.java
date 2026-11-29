package tn.forsa.app.design;

import android.content.res.ColorStateList;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import tn.forsa.app.R;

/**
 * StatusStyle: turns an eligibility status into a "cachet" (rubber stamp):
 * dashed or solid border + color + icon + text. Color is never the only signal.
 * Call: StatusStyle.apply(tvStamp, result.getStatus().name());
 * It uses the status NAME so this class does not depend on your EligibilityResult package.
 */
public class StatusStyle {

    public static void apply(TextView stamp, String statusName) {
        int bg, color, icon, label;
        switch (statusName) {
            case "ELIGIBLE":
                bg = R.drawable.bg_stamp_eligible;       color = R.color.status_eligible;
                icon = R.drawable.ic_status_check;       label = R.string.status_eligible;
                break;
            case "POTENTIALLY_ELIGIBLE":
                bg = R.drawable.bg_stamp_potential;      color = R.color.status_potential;
                icon = R.drawable.ic_status_warning;     label = R.string.status_potential;
                break;
            case "NOT_ELIGIBLE":
                bg = R.drawable.bg_stamp_not_eligible;   color = R.color.status_not_eligible;
                icon = R.drawable.ic_status_lock;        label = R.string.status_not_eligible;
                break;
            default: // INSUFFICIENT_INFO
                bg = R.drawable.bg_stamp_insufficient;   color = R.color.status_insufficient;
                icon = R.drawable.ic_status_help;        label = R.string.status_insufficient;
                break;
        }
        int c = ContextCompat.getColor(stamp.getContext(), color);
        stamp.setBackgroundResource(bg);
        stamp.setText(label);
        stamp.setTextColor(c);
        stamp.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, 0, 0, 0);
        stamp.setCompoundDrawableTintList(ColorStateList.valueOf(c));
        stamp.setRotation(-3f);   // the slight tilt of a hand-pressed stamp
    }
}

