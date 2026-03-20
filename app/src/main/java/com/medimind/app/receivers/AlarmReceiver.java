package com.medimind.app.receivers;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.medimind.app.R;

public class AlarmReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "medimind_reminders";
    private static final String CHANNEL_NAME = "Medicine Reminders";

    @Override
    public void onReceive(Context context, Intent intent) {
        // Retrieve medicine details passed from AddMedicineActivity
        String medicineName = intent.getStringExtra("medicine_name");
        String medicineDosage = intent.getStringExtra("medicine_dosage");
        int medicineId = intent.getIntExtra("medicine_id", 0);

        // Ensure notification channel exists (required for Android 8+)
        createNotificationChannel(context);

        // Build the notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("\uD83D\uDC8A Time for your medicine!")
                .setContentText(medicineName + " — " + medicineDosage)
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("It's time to take your " + medicineName + " (" + medicineDosage + ").\nStay healthy!"))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true); // Dismiss when tapped

        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Each medicine gets a unique notification ID so they don't overwrite each other
        manager.notify(medicineId, builder.build());
    }

    private void createNotificationChannel(Context context) {
        // Notification channels are required on Android Oreo (API 26) and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Daily medicine reminder notifications from MediMind");
            channel.enableVibration(true);

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }
}
