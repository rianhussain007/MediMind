package com.medimind.app.activities;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.medimind.app.R;
import com.medimind.app.database.AppDatabase;
import com.medimind.app.database.Medicine;
import com.medimind.app.receivers.AlarmReceiver;

import java.util.Calendar;
import java.util.concurrent.Executors;

public class AddMedicineActivity extends AppCompatActivity {

    private TextInputEditText etMedicineName, etDosage, etNotes;
    private Spinner spinnerFrequency;
    private TextView tvSelectedTime;
    private Button btnPickTime, btnSaveMedicine;
    private ProgressBar progressBar;

    private String selectedTime = ""; // stores "HH:mm"
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_medicine);

        db = AppDatabase.getInstance(this);

        // Link views
        etMedicineName = findViewById(R.id.etMedicineName);
        etDosage = findViewById(R.id.etDosage);
        etNotes = findViewById(R.id.etNotes);
        spinnerFrequency = findViewById(R.id.spinnerFrequency);
        tvSelectedTime = findViewById(R.id.tvSelectedTime);
        btnPickTime = findViewById(R.id.btnPickTime);
        btnSaveMedicine = findViewById(R.id.btnSaveMedicine);
        progressBar = findViewById(R.id.progressBar);

        // Populate frequency spinner
        String[] frequencyOptions = {
                "Once Daily", "Twice Daily", "Three Times Daily", "Every 8 Hours", "As Needed"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, frequencyOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFrequency.setAdapter(adapter);

        // Time picker
        btnPickTime.setOnClickListener(v -> openTimePicker());

        // Save
        btnSaveMedicine.setOnClickListener(v -> saveMedicine());

        // Back arrow in action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Add Medicine");
        }
    }

    private void openTimePicker() {
        Calendar now = Calendar.getInstance();
        TimePickerDialog timePicker = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    // Format as "HH:mm"
                    selectedTime = String.format("%02d:%02d", hourOfDay, minute);
                    tvSelectedTime.setText("\u23F0  Reminder at: " + selectedTime);
                    tvSelectedTime.setVisibility(View.VISIBLE);
                },
                now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE),
                true // 24-hour format
        );
        timePicker.show();
    }

    private void saveMedicine() {
        String name = etMedicineName.getText().toString().trim();
        String dosage = etDosage.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();
        String frequency = spinnerFrequency.getSelectedItem().toString();

        // Validation
        if (TextUtils.isEmpty(name)) {
            etMedicineName.setError("Medicine name is required");
            etMedicineName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(dosage)) {
            etDosage.setError("Dosage is required (e.g., 500mg)");
            etDosage.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(selectedTime)) {
            Toast.makeText(this, "Please select a reminder time", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSaveMedicine.setEnabled(false);

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        Medicine medicine = new Medicine(name, dosage, frequency, selectedTime, notes, userId);

        // Insert into Room on background thread
        Executors.newSingleThreadExecutor().execute(() -> {
            long generatedId = db.medicineDao().insert(medicine);
            medicine.id = (int) generatedId;

            // Schedule daily alarm for this medicine
            scheduleAlarm(medicine);

            runOnUiThread(() -> {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AddMedicineActivity.this,
                        "\u2705 " + name + " added with daily reminder!",
                        Toast.LENGTH_SHORT).show();
                finish(); // Go back to previous screen
            });
        });
    }

    /**
     * Schedules a repeating daily alarm using AlarmManager.
     * AlarmReceiver will fire a notification when the alarm triggers.
     */
    private void scheduleAlarm(Medicine medicine) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        Intent alarmIntent = new Intent(this, AlarmReceiver.class);
        alarmIntent.putExtra("medicine_name", medicine.name);
        alarmIntent.putExtra("medicine_dosage", medicine.dosage);
        alarmIntent.putExtra("medicine_id", medicine.id);

        // Each medicine gets a unique PendingIntent using its database ID
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                medicine.id,
                alarmIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Parse "HH:mm" into Calendar object
        String[] parts = medicine.reminderTime.split(":");
        Calendar alarmTime = Calendar.getInstance();
        alarmTime.set(Calendar.HOUR_OF_DAY, Integer.parseInt(parts[0]));
        alarmTime.set(Calendar.MINUTE, Integer.parseInt(parts[1]));
        alarmTime.set(Calendar.SECOND, 0);
        alarmTime.set(Calendar.MILLISECOND, 0);

        // If time has already passed today, schedule for tomorrow
        if (alarmTime.getTimeInMillis() <= System.currentTimeMillis()) {
            alarmTime.add(Calendar.DAY_OF_MONTH, 1);
        }

        // INTERVAL_DAY = repeat every 24 hours
        alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                alarmTime.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY,
                pendingIntent
        );
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
