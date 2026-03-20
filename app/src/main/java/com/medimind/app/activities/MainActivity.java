package com.medimind.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.medimind.app.R;
import com.medimind.app.database.AppDatabase;

import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private TextView tvWelcome, tvMedicineCount, tvStatusMessage;
    private CardView cardAddMedicine, cardViewMedicines;
    private FirebaseAuth mAuth;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        db = AppDatabase.getInstance(this);

        // Link views
        tvWelcome = findViewById(R.id.tvWelcome);
        tvMedicineCount = findViewById(R.id.tvMedicineCount);
        tvStatusMessage = findViewById(R.id.tvStatusMessage);
        cardAddMedicine = findViewById(R.id.cardAddMedicine);
        cardViewMedicines = findViewById(R.id.cardViewMedicines);

        // Show user's name
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String name = user.getDisplayName() != null ? user.getDisplayName() : "User";
            tvWelcome.setText("Hello, " + name + " \uD83D\uDC4B");
            loadMedicineStats(user.getUid());
        }

        // Card click listeners
        cardAddMedicine.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddMedicineActivity.class)));

        cardViewMedicines.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MedicineListActivity.class)));

        // Logout
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh count every time user comes back to dashboard
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) loadMedicineStats(user.getUid());
    }

    private void loadMedicineStats(String userId) {
        // Room DB operations must run on a background thread
        Executors.newSingleThreadExecutor().execute(() -> {
            int count = db.medicineDao().getActiveMedicineCount(userId);
            runOnUiThread(() -> {
                tvMedicineCount.setText(String.valueOf(count));
                if (count == 0) {
                    tvStatusMessage.setText("No active medicines. Add one!");
                } else {
                    tvStatusMessage.setText(count == 1 ? "1 active reminder set" :
                            count + " active reminders set");
                }
            });
        });
    }
}
