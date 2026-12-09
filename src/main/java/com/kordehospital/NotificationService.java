package com.kordehospital;

import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class NotificationService {

    // Indian Fast2SMS / Gateway configuration (if set in system property or environment)
    private static final String FAST2SMS_API_KEY = System.getProperty("FAST2SMS_API_KEY", System.getenv("FAST2SMS_API_KEY"));

    /**
     * Sends an automatic appointment booking notification via SMS in the background.
     * Non-blocking: executes on a separate daemon thread.
     */
    public static void sendAutomaticBookingAlert(String mobile, String patientName, String doctor, String date, String time, int appointmentId) {
        Thread worker = new Thread(() -> {
            try {
                if (mobile == null || mobile.trim().isEmpty()) {
                    return;
                }
                String cleanMob = mobile.replaceAll("[^0-9]", "");
                if (cleanMob.length() == 10) {
                    String message = "Namaste " + patientName + "! Your appointment at KORDE MULTISPECIALITY HOSPITAL, Warud is CONFIRMED. Token: #" 
                            + appointmentId + " | Doctor: " + doctor + " | Date: " + date + " " + time + " | OPD Helpline: 9403106464. Address: Indira Chowk, Warud.";

                    // If Fast2SMS or custom SMS Gateway configured:
                    if (FAST2SMS_API_KEY != null && !FAST2SMS_API_KEY.trim().isEmpty()) {
                        String urlString = "https://www.fast2sms.com/dev/bulkV2?authorization=" 
                                + URLEncoder.encode(FAST2SMS_API_KEY, "UTF-8")
                                + "&route=q&message=" + URLEncoder.encode(message, "UTF-8")
                                + "&language=english&flash=0&numbers=" + cleanMob;
                        URL url = new URL(urlString);
                        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                        conn.setRequestMethod("GET");
                        conn.setConnectTimeout(5000);
                        conn.setReadTimeout(5000);
                        int respCode = conn.getResponseCode();
                        conn.disconnect();
                        System.out.println("[SMS Notification] Gateway response code: " + respCode + " to mobile " + cleanMob);
                    } else {
                        System.out.println("[Automated Dispatch System] Prepared booking notification for #" + appointmentId + " to " + cleanMob);
                    }
                }
            } catch (Exception e) {
                System.out.println("[NotificationService Exception] " + e.getMessage());
            }
        });
        worker.setDaemon(true);
        worker.start();
    }
}
