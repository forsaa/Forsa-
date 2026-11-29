package tn.forsa.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

import tn.forsa.app.R;
import tn.forsa.app.data.DataStore;
import tn.forsa.app.design.BottomNav;
import tn.forsa.app.design.OctagonAvatarView;
import tn.forsa.app.design.StatusStyle;
import tn.forsa.app.model.Opportunity;
import tn.forsa.app.model.Student;
import tn.forsa.app.util.AnimationHelper;

/**
 * =========================================================================================
 * CLASSE : MainActivity (Tableau de Bord Principal de l'Application Forsa)
 * =========================================================================================
 * Rôle dans l'application :
 * 1. Affiche l'état d'avancement de l'étudiant (Score MSD calculé selon la formule officielle).
 * 2. Compteurs dynamiques synchronisés avec DataStore (Nombre de conseillers, pôles, opportunités).
 * 3. Barres de raccourcis et BottomNav pour naviguer vers :
 *      - EmployeesActivity (Gestion des Conseillers / Employés - TP)
 *      - OpportunitiesActivity (Catalogue des opportunités et simulation)
 *      - PassportActivity (Saisie des notes et calcul du barème)
 * 4. Cycle de vie : refreshDashboard() dans onResume() pour garantir la mise à jour des compteurs
 *    lorsqu'un employé est ajouté/supprimé dans une autre activité.
 * =========================================================================================
 */
public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY_FILTER = "extra_category_filter";

    private OctagonAvatarView avatarProfile;
    private TextView tvWelcome;
    private TextView tvHomeInstitution;
    private TextView tvPassportBadge;
    private TextView tvPassportStamp;
    private TextView tvMsdCurrent;
    private TextView tvMsdHint;
    private TextView tvCountAdvisors;
    private TextView tvCountDepartments;
    private TextView tvCountOpen;
    private Button btnOpenPassport;
    private Button btnQuickPassport;
    private Button btnQuickAdvisors;
    private Button btnQuickPlan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        DataStore.initIfNeeded();

        bindViews();
        setupPathways();
        setupShortcuts();
        BottomNav.setup(this, BottomNav.HOME);
        refreshDashboard();

        final View scrollHome = findViewById(R.id.scrollHome);
        if (scrollHome instanceof android.widget.ScrollView) {
            scrollHome.post(new Runnable() {
                @Override
                public void run() {
                    ((android.widget.ScrollView) scrollHome).scrollTo(0, 0);
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void bindViews() {
        avatarProfile = findViewById(R.id.avatarProfile);
        tvWelcome = findViewById(R.id.tvWelcome);
        tvHomeInstitution = findViewById(R.id.tvHomeInstitution);
        tvPassportBadge = findViewById(R.id.tvPassportBadge);
        tvPassportStamp = findViewById(R.id.tvPassportStamp);
        tvMsdCurrent = findViewById(R.id.tvMsdCurrent);
        tvMsdHint = findViewById(R.id.tvMsdHint);
        tvCountAdvisors = findViewById(R.id.tvCountAdvisors);
        tvCountDepartments = findViewById(R.id.tvCountDepartments);
        tvCountOpen = findViewById(R.id.tvCountOpen);
        btnOpenPassport = findViewById(R.id.btnOpenPassport);
        btnQuickPassport = findViewById(R.id.btnQuickPassport);
        btnQuickAdvisors = findViewById(R.id.btnQuickAdvisors);
        btnQuickPlan = findViewById(R.id.btnQuickPlan);

        AnimationHelper.attachTouchScale(btnOpenPassport, btnQuickPassport, btnQuickAdvisors, btnQuickPlan);
    }

    private void refreshDashboard() {
        int empCount = DataStore.employees.size();
        int deptCount = DataStore.DEPARTMENTS.length;
        int oppCount = DataStore.getOpenOpportunitiesCount();

        tvCountAdvisors.setText(String.format(Locale.US, "%02d", empCount));
        tvCountDepartments.setText(String.format(Locale.US, "%02d", deptCount));
        tvCountOpen.setText(String.format(Locale.US, "%02d", oppCount));

        Student student = DataStore.currentStudent;
        String name = (student != null && student.getName() != null) ? student.getName().trim() : "";
        if (!name.isEmpty()) {
            tvWelcome.setText(getString(R.string.hero_welcome, name));
            avatarProfile.setInitials(OctagonAvatarView.initialsOf(name));
        } else {
            tvWelcome.setText(R.string.home_welcome);
            avatarProfile.setInitials("FS");
        }

        if (student != null && student.getInstitution() != null && !student.getInstitution().trim().isEmpty()) {
            tvHomeInstitution.setText(student.getInstitution().trim());
        } else {
            tvHomeInstitution.setText(R.string.app_subtitle);
        }

        if (student != null && student.getMsd() >= 0 && student.getAgeOnSept2027() > 0) {
            double msd = student.getMsd();
            tvPassportBadge.setText(getString(R.string.home_passport_ready_format, msd));
            tvMsdCurrent.setText(getString(R.string.passport_msd_value_format, msd));

            if (msd >= 12.5) {
                StatusStyle.apply(tvPassportStamp, "ELIGIBLE");
                tvMsdHint.setText(R.string.passport_msd_ok);
            } else {
                StatusStyle.apply(tvPassportStamp, "POTENTIALLY_ELIGIBLE");
                tvMsdHint.setText(getString(R.string.passport_msd_gap_format, 12.5 - msd));
            }
        } else {
            tvPassportBadge.setText(R.string.home_passport_incomplete);
            tvMsdCurrent.setText(R.string.msd_not_computed);
            tvMsdHint.setText(R.string.msd_hint);
            StatusStyle.apply(tvPassportStamp, "INSUFFICIENT_INFO");
        }
    }

    private void setupPathways() {
        bindPathway(R.id.rowMaster, "01",
                getString(R.string.pathway_master_title),
                getString(R.string.pathway_master_sub),
                Opportunity.CAT_MASTER_TN);
        bindPathway(R.id.rowAbroad, "02",
                getString(R.string.pathway_abroad_title),
                getString(R.string.pathway_abroad_sub),
                Opportunity.CAT_SCHOLARSHIP_ABROAD);
        bindPathway(R.id.rowJob, "03",
                getString(R.string.pathway_job_title),
                getString(R.string.pathway_job_sub),
                Opportunity.CAT_JOB);
        bindPathway(R.id.rowFreelance, "04",
                getString(R.string.pathway_freelance_title),
                getString(R.string.pathway_freelance_sub),
                Opportunity.CAT_FREELANCE);
    }

    private void bindPathway(int rowId, String number, String title, String sub, final String categoryKey) {
        View row = findViewById(rowId);
        ((TextView) row.findViewById(R.id.tvPathNumber)).setText(number);
        ((TextView) row.findViewById(R.id.tvPathTitle)).setText(title);
        ((TextView) row.findViewById(R.id.tvPathSub)).setText(sub);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AnimationHelper.pulseTap(v);
                openActivityWithOptionalCategory("tn.forsa.app.ui.OpportunitiesActivity", categoryKey);
            }
        });
    }

    private void setupShortcuts() {
        View.OnClickListener openPassport = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AnimationHelper.pulseTap(v);
                openActivityWithOptionalCategory("tn.forsa.app.ui.PassportActivity", null);
            }
        };

        btnOpenPassport.setOnClickListener(openPassport);
        btnQuickPassport.setOnClickListener(openPassport);
        avatarProfile.setOnClickListener(openPassport);

        btnQuickAdvisors.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AnimationHelper.pulseTap(v);
                Intent intent = new Intent(MainActivity.this, EmployeesActivity.class);
                AnimationHelper.startActivityAnimated(MainActivity.this, intent);
            }
        });

        btnQuickPlan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AnimationHelper.pulseTap(v);
                openActivityWithOptionalCategory("tn.forsa.app.ui.ActionPlanActivity", null);
            }
        });
    }

    private void openActivityWithOptionalCategory(String className, String categoryKey) {
        try {
            Class<?> targetClass = Class.forName(className);
            Intent intent = new Intent(MainActivity.this, targetClass);
            if (categoryKey != null) {
                intent.putExtra(EXTRA_CATEGORY_FILTER, categoryKey);
            }
            AnimationHelper.startActivityAnimated(MainActivity.this, intent);
        } catch (ClassNotFoundException e) {
            Toast.makeText(MainActivity.this, R.string.nav_coming_soon, Toast.LENGTH_SHORT).show();
        }
    }
}
