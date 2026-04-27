package com.fenistudio.gateway;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SmsReceiver - ইনকামিং SMS ধরে Firebase-এ পাঠায়
 * এটাই সিস্টেমের মূল অংশ
 */
public class SmsReceiver extends BroadcastReceiver {

    private static final String TAG = "FeniGateway";
    private static final String PREFS_NAME = "FeniGateway";

    @Override
    public void onReceive(Context context, Intent intent) {

        // Gateway Active কিনা চেক করো
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (!prefs.getBoolean("is_active", false)) {
            Log.d(TAG, "Gateway inactive, SMS ignore করা হলো");
            return;
        }

        String licenseKey = prefs.getString("license_key", "");
        if (licenseKey.isEmpty()) {
            Log.d(TAG, "License key নেই, SMS ignore করা হলো");
            return;
        }

        // SMS পড়ো
        Bundle bundle = intent.getExtras();
        if (bundle == null) return;

        Object[] pdus = (Object[]) bundle.get("pdus");
        if (pdus == null) return;

        for (Object pdu : pdus) {
            SmsMessage sms = SmsMessage.createFromPdu((byte[]) pdu);
            String sender = sms.getDisplayOriginatingAddress();
            String body   = sms.getMessageBody();

            Log.d(TAG, "SMS এলো → From: " + sender);
            Log.d(TAG, "SMS Body: " + body);

            // bKash SMS কিনা যাচাই করো
            if (isBkashSms(sender, body)) {
                Log.d(TAG, "✅ bKash SMS চিহ্নিত হয়েছে");
                parseBkashSms(context, body, licenseKey, prefs);
            }
        }
    }

    /**
     * bKash SMS কিনা তা যাচাই করে
     * bKash সাধারণত "bKash" বা "01755" থেকে SMS পাঠায়
     */
    private boolean isBkashSms(String sender, String body) {
        if (sender == null || body == null) return false;

        String senderLower = sender.toLowerCase();
        String bodyLower   = body.toLowerCase();

        return senderLower.contains("bkash")
            || senderLower.contains("01755")
            || (bodyLower.contains("trxid") && bodyLower.contains("tk"))
            || bodyLower.contains("bkash");
    }

    /**
     * bKash SMS থেকে Transaction ID ও Amount বের করে
     *
     * bKash SMS উদাহরণ:
     * "You have received Tk 10.00 from 01700000000. TrxID ABC12345XY. Balance Tk 100.00."
     * "Send Money Tk 10.00 to 01800000000. TrxID AB1234CDEF. Balance Tk 50.00."
     */
    private void parseBkashSms(Context context, String body, String licenseKey, SharedPreferences prefs) {
        String transactionId = null;
        double amount = 0;

        // ─── Transaction ID বের করা ───
        // Pattern: TrxID ABC123XYZ (letters + numbers)
        Pattern trxPattern = Pattern.compile("TrxID\\s+([A-Z0-9]{8,12})", Pattern.CASE_INSENSITIVE);
        Matcher trxMatcher = trxPattern.matcher(body);
        if (trxMatcher.find()) {
            transactionId = trxMatcher.group(1).toUpperCase();
        }

        // ─── Amount বের করা ───
        // Pattern: Tk 10.00 অথবা Tk 1,000.00
        Pattern amountPattern = Pattern.compile("Tk\\.?\\s+([\\d,]+\\.?\\d*)", Pattern.CASE_INSENSITIVE);
        Matcher amountMatcher = amountPattern.matcher(body);
        if (amountMatcher.find()) {
            try {
                String amountStr = amountMatcher.group(1).replace(",", "");
                amount = Double.parseDouble(amountStr);
            } catch (NumberFormatException e) {
                Log.e(TAG, "Amount parse error: " + e.getMessage());
            }
        }

        // দুটোই পাওয়া গেলে Firebase-এ আপলোড করো
        if (transactionId != null && amount > 0) {
            Log.d(TAG, "Transaction ID: " + transactionId + " | Amount: " + amount);
            uploadToFirebase(context, transactionId, amount, body, licenseKey, prefs);
        } else {
            Log.w(TAG, "Transaction ID বা Amount পাওয়া যায়নি");
            // তবুও full SMS সেভ করো (backup হিসেবে)
            saveUnparsedSms(body, licenseKey);
        }
    }

    /**
     * Firebase Firestore-এ Transaction আপলোড করে
     */
    private void uploadToFirebase(Context context, String transactionId, double amount,
                                   String fullSms, String licenseKey, SharedPreferences prefs) {

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // বর্তমান সময়
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            .format(new Date());

        // Firebase-এ যা সেভ হবে
        Map<String, Object> data = new HashMap<>();
        data.put("transaction_id", transactionId);
        data.put("amount",         amount);
        data.put("full_sms",       fullSms);
        data.put("license_key",    licenseKey);
        data.put("status",         "pending");   // pending → verified হবে user verify করলে
        data.put("timestamp",      timestamp);
        data.put("timestamp_ms",   System.currentTimeMillis());
        data.put("source",         "bkash");

        // Transaction ID-ই Document ID হবে (duplicate এড়াতে)
        db.collection("transactions")
            .document(transactionId)
            .set(data)
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "✅ Firebase-এ আপলোড সফল: " + transactionId);

                // Counter বাড়াও
                int count = prefs.getInt("sms_count", 0) + 1;
                prefs.edit().putInt("sms_count", count).apply();

                // Notification দেখাও
                NotificationHelper.show(context,
                    "💰 নতুন পেমেন্ট এসেছে!",
                    "TrxID: " + transactionId + " | ৳" + amount);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "❌ Firebase আপলোড ব্যর্থ: " + e.getMessage());

                // ব্যর্থ হলে LocalDB-তে সেভ করো (পরে retry করবে)
                saveToLocalBackup(context, transactionId, amount, fullSms, licenseKey);
            });
    }

    /**
     * Parse না হওয়া SMS সেভ করে রাখে (debugging-এর জন্য)
     */
    private void saveUnparsedSms(String body, String licenseKey) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Map<String, Object> data = new HashMap<>();
        data.put("full_sms",    body);
        data.put("license_key", licenseKey);
        data.put("status",      "unparsed");
        data.put("timestamp_ms", System.currentTimeMillis());

        db.collection("unparsed_sms").add(data)
            .addOnSuccessListener(ref -> Log.d(TAG, "Unparsed SMS সেভ হয়েছে: " + ref.getId()))
            .addOnFailureListener(e -> Log.e(TAG, "Unparsed SMS সেভ ব্যর্থ"));
    }

    /**
     * Firebase ব্যর্থ হলে LocalStorage-এ সেভ করে
     */
    private void saveToLocalBackup(Context context, String transactionId, double amount,
                                    String fullSms, String licenseKey) {
        SharedPreferences backup = context.getSharedPreferences("FeniBackup", Context.MODE_PRIVATE);
        String key = "backup_" + System.currentTimeMillis();
        String value = transactionId + "|" + amount + "|" + licenseKey + "|" + fullSms;
        backup.edit().putString(key, value).apply();
        Log.d(TAG, "Local backup-এ সেভ হয়েছে");
    }
}
