package tn.forsa.app.ui;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import tn.forsa.app.R;
import tn.forsa.app.data.DataStore;
import tn.forsa.app.model.Employee;
import tn.forsa.app.util.AnimationHelper;

/**
 * =========================================================================================
 * CLASSE : EmployeeDetailsActivity (Affichage des Détails d'un Conseiller/Employé)
 * =========================================================================================
 * CONTEXTE EXAMEN / SOUTENANCE (Exercice 5 du sujet de TP "EmployeeManager") :
 * -----------------------------------------------------------------------------------------
 * Rôle : Affiche la fiche complète de l'employé sélectionné avec actions contextuelles :
 *   1. Récupération de l'ID via Intent.getIntExtra() et chargement depuis DataStore.
 *   2. Bouton "Modifier" qui lance EditEmployeeActivity avec retour de résultat (ActivityResultLauncher).
 *   3. Bouton "Supprimer" qui affiche une boîte de dialogue de confirmation (AlertDialog.Builder).
 *   4. Intent implicite pour Appel Téléphonique (Intent.ACTION_DIAL) et Email (Intent.ACTION_SENDTO).
 * =========================================================================================
 */
public class EmployeeDetailsActivity extends AppCompatActivity {

    private TextView tvDetailsAvatar;
    private TextView tvDetailsFullName;
    private TextView tvDetailsRole;
    private TextView tvDetailsDepartment;
    private TextView tvDetailsEmail;
    private TextView tvDetailsPhone;
    private TextView tvDetailsHireDate;
    private Button btnDetailsEdit;
    private Button btnDetailsDelete;
    private ImageButton btnBackDetails;

    private int employeeId = -1;
    private Employee currentEmployee;

    // Launcher moderne pour recevoir le résultat après retour d'EditEmployeeActivity
    // Remplace avantageusement l'ancien startActivityForResult() / onActivityResult()
    private final ActivityResultLauncher<Intent> editLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    new ActivityResultCallback<ActivityResult>() {
                        @Override
                        public void onActivityResult(ActivityResult result) {
                            if (result.getResultCode() == RESULT_OK) {
                                loadEmployeeData(); // Recharge les champs avec les nouvelles données
                                setResult(RESULT_OK); // Signale à EmployeesActivity de rafraîchir sa ListView
                            }
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        DataStore.initIfNeeded();
        employeeId = getIntent().getIntExtra(EmployeesActivity.EXTRA_EMPLOYEE_ID, -1);

        bindViews();
        loadEmployeeData();
        setupButtons();
    }

    private void bindViews() {
        tvDetailsAvatar = findViewById(R.id.tvDetailsAvatar);
        tvDetailsFullName = findViewById(R.id.tvDetailsFullName);
        tvDetailsRole = findViewById(R.id.tvDetailsRole);
        tvDetailsDepartment = findViewById(R.id.tvDetailsDepartment);
        tvDetailsEmail = findViewById(R.id.tvDetailsEmail);
        tvDetailsPhone = findViewById(R.id.tvDetailsPhone);
        tvDetailsHireDate = findViewById(R.id.tvDetailsHireDate);
        btnDetailsEdit = findViewById(R.id.btnDetailsEdit);
        btnDetailsDelete = findViewById(R.id.btnDetailsDelete);
        btnBackDetails = findViewById(R.id.btnBackDetails);
    }

    private void loadEmployeeData() {
        currentEmployee = DataStore.findEmployeeById(employeeId);
        if (currentEmployee == null) {
            Toast.makeText(this, R.string.msg_employee_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvDetailsAvatar.setText(currentEmployee.getInitiales());
        tvDetailsFullName.setText(currentEmployee.getNomComplet());
        tvDetailsRole.setText(currentEmployee.getPoste());
        tvDetailsDepartment.setText(currentEmployee.getDepartement());
        tvDetailsEmail.setText(currentEmployee.getEmail());
        tvDetailsPhone.setText(currentEmployee.getTelephone());
        tvDetailsHireDate.setText(currentEmployee.getDateRecrutement());
    }

    private void setupButtons() {
        btnBackDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AnimationHelper.finishAnimated(EmployeeDetailsActivity.this);
            }
        });

        btnDetailsEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentEmployee != null) {
                    Intent intent = new Intent(EmployeeDetailsActivity.this, EditEmployeeActivity.class);
                    intent.putExtra(EmployeesActivity.EXTRA_EMPLOYEE_ID, currentEmployee.getId());
                    editLauncher.launch(intent);
                }
            }
        });

        btnDetailsDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentEmployee != null) {
                    confirmDelete();
                }
            }
        });

        // Intent Implicite : Lancement de l'application Téléphone système
        tvDetailsPhone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentEmployee == null || currentEmployee.getTelephone() == null) {
                    return;
                }
                try {
                    Intent dialIntent = new Intent(Intent.ACTION_DIAL,
                            Uri.parse("tel:" + currentEmployee.getTelephone().trim()));
                    startActivity(dialIntent);
                } catch (Exception e) {
                    Toast.makeText(EmployeeDetailsActivity.this,
                            R.string.details_no_app_error, Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Intent Implicite : Lancement de l'application de messagerie/email système
        tvDetailsEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentEmployee == null || currentEmployee.getEmail() == null) {
                    return;
                }
                try {
                    Intent emailIntent = new Intent(Intent.ACTION_SENDTO,
                            Uri.parse("mailto:" + currentEmployee.getEmail().trim()));
                    startActivity(emailIntent);
                } catch (Exception e) {
                    Toast.makeText(EmployeeDetailsActivity.this,
                            R.string.details_no_app_error, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    /**
     * Boîte de dialogue de confirmation (AlertDialog.Builder) exigée par le TP.
     * Évite les suppressions accidentelles et déclenche le rafraîchissement de la liste.
     */
    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, currentEmployee.getNomComplet()))
                .setPositiveButton(R.string.btn_delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // 1. Suppression dans le DataStore en mémoire
                        DataStore.deleteEmployeeById(currentEmployee.getId());

                        // 2. Message utilisateur
                        Toast.makeText(EmployeeDetailsActivity.this,
                                R.string.msg_employee_deleted, Toast.LENGTH_SHORT).show();

                        // 3. Renvoi de RESULT_OK pour que EmployeesActivity recharge sa ListView
                        setResult(RESULT_OK);
                        finish();
                    }
                })
                .setNegativeButton(R.string.btn_cancel, null) // Ferme la boîte sans action
                .show();
    }
}
