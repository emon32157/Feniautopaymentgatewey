package com.fenistudio.gateway;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    private EditText etLicenseKey;
    private Button btnActivate;
    private TextView tvStatus, tvSmsCount;
    private SharedPreferences prefs;
    private static final int SMS_PERMISSION_CODE = 100;
    private static final String PREFS_NAME = "FeniGateway";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // SharedPreferences - লোকালি ডেটা সেভ রাখবে
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Views
        etLicenseKey = findViewById(R.id.etLicenseKey);
        btnActivate  = findViewById(R.id.btnActivate);
        tvStatus     = findViewById(R.id.tvStatus);
        tvSmsCount   = findViewById(R.id.tvSmsCount);

        // SMS Permission চাইবে
        requestSmsPermission();

        // বর্তমান অবস্থা দেখাবে
        updateUI();

        // Activate বাটন
        btnActivate.setOnClickListener(v -> {
            boolean isActive = prefs.getBoolean("is_active", false);
            if (isActive) {
                deactivate();
            } else {
                String key = etLicenseKey.getText().toString().trim();
                if (key.isEmpty()) {
                    Toast.makeText(this, "⚠️ License Key লিখুন", Toast.LENGTH_SHORT).show();
                    return;
                }
                validateLicenseKey(key);
            }
        });
    }

    /**
     * Firebase থেকে License Key যাচাই করবে
     */
    private void validateLicenseKey(String key) {
        btnActivate.setEnabled(false);
        btnActivate.setText("যাচাই করা হচ্ছে...");

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("api_keys").document(key).get()
            .addOnSuccessListener(doc -> {
                btnActivate.setEnabled(true);
                if (doc.exists()) {
                    // Key সঠিক - সেভ করো এবং Service শুরু করো
                    prefs.edit()
                        .putString("license_key", key)
                        .putBoolean("is_active", true)
                        .apply();

                    startGatewayService();
                    updateUI();
                    Toast.makeText(this, "✅ Gateway সফলভাবে Active হয়েছে!", Toast.LENGTH_LONG).show();
                } else {
                    updateUI();
                    Toast.makeText(this, "❌ License Key সঠিক নয়", Toast.LENGTH_SHORT).show();
                }
            })
            .addOnFailureListener(e -> {
                btnActivate.setEnabled(true);
                updateUI();
                Toast.makeText(this, "❌ Internet সংযোগ চেক করুন", Toast.LENGTH_SHORT).show();
            });
    }

    /**
     * Foreground Service শুরু করবে
     */
    private void startGatewayService() {
        Intent serviceIntent = new Intent(this, GatewayService.class);
        ContextCompat.startForegroundService(this, serviceIntent);
    }

    /**
     * Gateway বন্ধ করবে
     */
    private void deactivate() {
        prefs.edit()
            .putBoolean("is_active", false)
            .remove("license_key")
            .apply();
        stopService(new Intent(this, GatewayService.class));
        updateUI();
        Toast.makeText(this, "Gateway বন্ধ করা হয়েছে", Toast.LENGTH_SHORT).show();
    }

    /**
     * UI আপডেট করবে
     */
    private void updateUI() {
        boolean isActive = prefs.getBoolean("is_active", false);
        int smsCount = prefs.getInt("sms_count", 0);

        tvSmsCount.setText("মোট SMS ধরা হয়েছে: " + smsCount + " টি");

        if (isActive) {
            tvStatus.setText("● Gateway চালু আছে");
            tvStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            btnActivate.setText("Gateway বন্ধ করুন");
            btnActivate.setBackgroundTintList(
                getResources().getColorStateList(android.R.color.holo_red_light));
            etLicenseKey.setEnabled(false);
        } else {
            tvStatus.setText("● Gateway বন্ধ আছে");
            tvStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            btnActivate.setText("License দিয়ে চালু করুন");
            btnActivate.setBackgroundTintList(null);
            etLicenseKey.setEnabled(true);
        }
    }

    /**
     * SMS Permission Request
     */
    private void requestSmsPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                new String[]{
                    Manifest.permission.RECEIVE_SMS,
                    Manifest.permission.READ_SMS
                },
                SMS_PERMISSION_CODE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI(); // প্রতিবার ফিরে আসলে UI রিফ্রেশ হবে
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "✅ SMS Permission পাওয়া গেছে", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "⚠️ SMS Permission ছাড়া কাজ করবে না!", Toast.LENGTH_LONG).show();
            }
        }
    }
}
