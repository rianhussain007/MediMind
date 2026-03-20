package com.medimind.app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.medimind.app.R;
import com.medimind.app.adapters.MedicineAdapter;
import com.medimind.app.database.AppDatabase;
import com.medimind.app.database.Medicine;

import java.util.ArrayList;
import java.util.concurrent.Executors;

public class MedicineListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MedicineAdapter adapter;
    private TextView tvEmpty;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medicine_list);

        db = AppDatabase.getInstance(this);

        recyclerView = findViewById(R.id.recyclerView);
        tvEmpty = findViewById(R.id.tvEmpty);

        // Setup RecyclerView
        adapter = new MedicineAdapter(new ArrayList<>(), this::confirmDelete);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Medicines");
        }

        loadMedicines();
    }

    private void loadMedicines() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // LiveData automatically updates the list when DB changes — no manual refresh needed!
        db.medicineDao().getMedicinesByUser(userId).observe(this, medicines -> {
            adapter.updateList(medicines);
            // Show/hide empty state message
            tvEmpty.setVisibility(medicines.isEmpty() ? View.VISIBLE : View.GONE);
            recyclerView.setVisibility(medicines.isEmpty() ? View.GONE : View.VISIBLE);
        });
    }

    private void confirmDelete(Medicine medicine) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Medicine")
                .setMessage("Remove " + medicine.name + " from your list?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    Executors.newSingleThreadExecutor().execute(() ->
                            db.medicineDao().delete(medicine));
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
