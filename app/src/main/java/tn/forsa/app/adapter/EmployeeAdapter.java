package tn.forsa.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import java.util.ArrayList;

import tn.forsa.app.R;
import tn.forsa.app.design.OctagonAvatarView;
import tn.forsa.app.model.Employee;

/**
 * Adapter Personnalisé pour la ListView complexe des conseillers / employés.
 * 
 * CORRESPONDANCE SUJET PDF (Exercice 2) :
 * - Hérite de android.widget.BaseAdapter
 * - Implémente getCount(), getItem(), getItemId(), et getView()
 * - Utilise LayoutInflater pour gonfler le layout item_employee.xml
 * - Implémente le design pattern ViewHolder pour recycler les vues et éliminer les findViewById() répétés
 */
public class EmployeeAdapter extends BaseAdapter {

    public interface OnEmployeeActionListener {
        void onRowClick(Employee employee);
        void onEditClick(Employee employee);
        void onDeleteClick(Employee employee);
    }

    private final Context context;
    private final ArrayList<Employee> displayedEmployees;
    private final OnEmployeeActionListener listener;

    public EmployeeAdapter(Context context, ArrayList<Employee> displayedEmployees,
                           OnEmployeeActionListener listener) {
        this.context = context;
        this.displayedEmployees = displayedEmployees;
        this.listener = listener;
    }

    @Override
    public int getCount() {
        return displayedEmployees.size();
    }

    @Override
    public Object getItem(int position) {
        return displayedEmployees.get(position);
    }

    @Override
    public long getItemId(int position) {
        return displayedEmployees.get(position).getId();
    }

    /**
     * Méthode centrale de l'Adapter : construit ou recycle la vue d'une ligne de la ListView.
     * 
     * @param position    Position de l'élément dans la liste (0 à getCount() - 1)
     * @param convertView Ancienne vue recyclable fournie par Android pour économiser la mémoire
     * @param parent      Le conteneur parent (la ListView)
     * @return La vue configurée pour la ligne demandée
     */
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        // ÉTAPE 1 : Recyclage de vue (Pattern ViewHolder)
        // Si convertView est null, c'est que la vue n'a pas encore été créée (au chargement initial).
        // On doit donc "gonfler" (inflate) le layout XML et mémoriser les vues avec le ViewHolder.
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_employee, parent, false);
            holder = new ViewHolder();
            holder.tvEmpDepartment = convertView.findViewById(R.id.tvEmpDepartment);
            holder.avatarEmployee = convertView.findViewById(R.id.avatarEmployee);
            holder.tvEmpName = convertView.findViewById(R.id.tvEmpName);
            holder.tvEmpPoste = convertView.findViewById(R.id.tvEmpPoste);
            holder.tvEmpPhone = convertView.findViewById(R.id.tvEmpPhone);
            holder.tvEmpEmail = convertView.findViewById(R.id.tvEmpEmail);
            holder.btnEmpEdit = convertView.findViewById(R.id.btnEmpEdit);
            holder.btnEmpDelete = convertView.findViewById(R.id.btnEmpDelete);
            // On attache le ViewHolder à la vue via setTag() pour le retrouver plus tard
            convertView.setTag(holder);
        } else {
            // ÉTAPE 2 : Réutilisation directe de la vue recyclée !
            // La vue sort du bas/haut de l'écran : on récupère son ViewHolder sans ré-appeler findViewById()
            holder = (ViewHolder) convertView.getTag();
        }

        // ÉTAPE 3 : Liaison des données (Data Binding)
        final Employee employee = displayedEmployees.get(position);

        holder.tvEmpDepartment.setText(employee.getDepartement());
        holder.avatarEmployee.setInitials(OctagonAvatarView.initialsOf(employee.getNomComplet()));
        holder.tvEmpName.setText(employee.getNomComplet());
        holder.tvEmpPoste.setText(employee.getPoste());
        holder.tvEmpPhone.setText(employee.getTelephone());
        holder.tvEmpEmail.setText(employee.getEmail());

        // ÉTAPE 4 : Gestion des événements (Clicks sur ligne, Modifier, Supprimer)
        convertView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onRowClick(employee);
                }
            }
        });

        holder.btnEmpEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onEditClick(employee);
                }
            }
        });

        holder.btnEmpDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onDeleteClick(employee);
                }
            }
        });

        return convertView;
    }

    /**
     * Pattern ViewHolder : classe interne statique conservant les références
     * vers les widgets enfants pour éviter les appels coûteux à findViewById().
     */
    static class ViewHolder {
        TextView tvEmpDepartment;
        OctagonAvatarView avatarEmployee;
        TextView tvEmpName;
        TextView tvEmpPoste;
        TextView tvEmpPhone;
        TextView tvEmpEmail;
        ImageButton btnEmpEdit;
        ImageButton btnEmpDelete;
    }
}
