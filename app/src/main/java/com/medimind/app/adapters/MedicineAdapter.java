package com.medimind.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.medimind.app.R;
import com.medimind.app.database.AppDatabase;
import com.medimind.app.database.Medicine;

import java.util.List;
import java.util.concurrent.Executors;

public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.ViewHolder> {

    private List<Medicine> medicineList;
    private final OnDeleteListener deleteListener;

    // Callback interface for delete button
    public interface OnDeleteListener {
        void onDelete(Medicine medicine);
    }

    public MedicineAdapter(List<Medicine> list, OnDeleteListener listener) {
        this.medicineList = list;
        this.deleteListener = listener;
    }

    // Called when LiveData updates — replaces whole list and refreshes UI
    public void updateList(List<Medicine> newList) {
        this.medicineList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_medicine, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Medicine medicine = medicineList.get(position);

        // Populate card fields
        holder.tvName.setText(medicine.name);
        holder.tvDosage.setText(medicine.dosage);
        holder.tvFrequency.setText(medicine.frequency);
        holder.tvTime.setText("\u23F0  " + medicine.reminderTime);

        // Avoid triggering listener while setting programmatic value
        holder.switchActive.setOnCheckedChangeListener(null);
        holder.switchActive.setChecked(medicine.isActive);

        // Toggle active/inactive
        holder.switchActive.setOnCheckedChangeListener((buttonView, isChecked) -> {
            medicine.isActive = isChecked;
            AppDatabase db = AppDatabase.getInstance(holder.itemView.getContext());
            Executors.newSingleThreadExecutor().execute(() ->
                    db.medicineDao().updateActiveStatus(medicine.id, isChecked));
        });

        // Delete button
        holder.btnDelete.setOnClickListener(v -> deleteListener.onDelete(medicine));
    }

    @Override
    public int getItemCount() {
        return medicineList.size();
    }

    // ViewHolder holds references to each card's views
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDosage, tvFrequency, tvTime;
        Switch switchActive;
        ImageButton btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvDosage = itemView.findViewById(R.id.tvDosage);
            tvFrequency = itemView.findViewById(R.id.tvFrequency);
            tvTime = itemView.findViewById(R.id.tvTime);
            switchActive = itemView.findViewById(R.id.switchActive);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
