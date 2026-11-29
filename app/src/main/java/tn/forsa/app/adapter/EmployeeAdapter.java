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
 * Role: Connects the filtered list of advisors (Employees) to the ListView
 * using the Indigo arch-top advisor card and OctagonAvatarView.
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

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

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
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        final Employee employee = displayedEmployees.get(position);

        holder.tvEmpDepartment.setText(employee.getDepartement());
        holder.avatarEmployee.setInitials(OctagonAvatarView.initialsOf(employee.getNomComplet()));
        holder.tvEmpName.setText(employee.getNomComplet());
        holder.tvEmpPoste.setText(employee.getPoste());
        holder.tvEmpPhone.setText(employee.getTelephone());
        holder.tvEmpEmail.setText(employee.getEmail());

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
