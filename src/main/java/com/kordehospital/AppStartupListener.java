package com.kordehospital;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppStartupListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        Thread initThread = new Thread(() -> initializeDatabaseSchema(), "korde-db-init");
        initThread.setDaemon(true);
        initThread.start();
    }

    private void initializeDatabaseSchema() {
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("[AppStartupListener] Skipping DB schema check: database not reachable yet.");
                return;
            }

            try (Statement stmt = con.createStatement()) {
                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS admin_users ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "username VARCHAR(100) NOT NULL UNIQUE, "
                        + "password_hash VARCHAR(255) NOT NULL, "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
                );

                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS appointments ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "patient_name VARCHAR(150) NOT NULL, "
                        + "mobile VARCHAR(20) NOT NULL, "
                        + "email VARCHAR(150), "
                        + "doctor VARCHAR(150) NOT NULL, "
                        + "appointment_date DATE NOT NULL, "
                        + "appointment_time TIME NOT NULL, "
                        + "reason TEXT, "
                        + "status VARCHAR(50) DEFAULT 'Pending', "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
                );

                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS patients ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "patient_name VARCHAR(150) NOT NULL, "
                        + "guardian_name VARCHAR(150) NOT NULL, "
                        + "age DOUBLE NOT NULL, "
                        + "gender VARCHAR(20) NOT NULL, "
                        + "blood_group VARCHAR(20), "
                        + "weight DOUBLE NOT NULL, "
                        + "address TEXT NOT NULL, "
                        + "mobile VARCHAR(20) NOT NULL, "
                        + "allergies TEXT, "
                        + "medical_history TEXT, "
                        + "current_problem TEXT, "
                        + "selected_doctor VARCHAR(150) NOT NULL, "
                        + "patient_category VARCHAR(30) DEFAULT 'Adult', "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
                );

                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS medical_visits ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "patient_id INT NOT NULL, "
                        + "visit_date DATE NOT NULL, "
                        + "diagnosis TEXT, "
                        + "prescription TEXT, "
                        + "doctor_notes TEXT, "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                        + "CONSTRAINT fk_patient_visit FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE)"
                );

                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS hospital_blogs ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "title VARCHAR(255) NOT NULL, "
                        + "author VARCHAR(150), "
                        + "category VARCHAR(100), "
                        + "read_time VARCHAR(50), "
                        + "excerpt TEXT, "
                        + "content LONGTEXT, "
                        + "image_url VARCHAR(500), "
                        + "status VARCHAR(50) DEFAULT 'Published', "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
                );

                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS hospital_services ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "title VARCHAR(200) NOT NULL, "
                        + "subtitle VARCHAR(255), "
                        + "icon VARCHAR(100), "
                        + "description TEXT, "
                        + "badge VARCHAR(100), "
                        + "status VARCHAR(50) DEFAULT 'Active', "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
                );

                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS hospital_gallery ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "title VARCHAR(200) NOT NULL, "
                        + "image_url VARCHAR(500) NOT NULL, "
                        + "category VARCHAR(100), "
                        + "caption TEXT, "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
                );
            }

            // Ensure default admin exists when admin_users table is empty
            try (Statement checkStmt = con.createStatement();
                 ResultSet rs = checkStmt.executeQuery("SELECT COUNT(*) FROM admin_users")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    String defaultUser = System.getenv("ADMIN_USER");
                    if (defaultUser == null || defaultUser.trim().isEmpty()) {
                        defaultUser = "admin";
                    }
                    String defaultPass = System.getenv("ADMIN_PASS");
                    if (defaultPass == null || defaultPass.isEmpty()) {
                        defaultPass = "admin123";
                    }
                    String hash = sha256(defaultPass);
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO admin_users (username, password_hash) VALUES (?, ?)")) {
                        ps.setString(1, defaultUser.trim());
                        ps.setString(2, hash);
                        ps.executeUpdate();
                        System.out.println("[AppStartupListener] Created default admin user: " + defaultUser.trim());
                    }
                }
            }

            System.out.println("[AppStartupListener] Database schema verified successfully.");
        } catch (Exception e) {
            System.out.println("[AppStartupListener] Schema initialization notice: " + e.getMessage());
        }
    }

    private String sha256(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (byte b : hash) {
            String h = Integer.toHexString(0xff & b);
            if (h.length() == 1) {
                hex.append('0');
            }
            hex.append(h);
        }
        return hex.toString();
    }
}
