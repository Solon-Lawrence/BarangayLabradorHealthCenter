package healthcenter;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;

public class DatabaseConnection {

    // Default XAMPP MySQL settings (port 3306, user "root", empty password)
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME    = "barangay_healthcenter";
    private static final String DB_URL     = SERVER_URL + DB_NAME;
    private static final String DB_USER    = "root";
    private static final String DB_PASS    = "";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    public static void initializeDatabase() {
        String createDbSQL = "CREATE DATABASE IF NOT EXISTS " + DB_NAME;

        String createSeniorsSQL = "CREATE TABLE IF NOT EXISTS senior_citizens ("
                + "id INT PRIMARY KEY AUTO_INCREMENT, "
                + "osca_id VARCHAR(50) UNIQUE NOT NULL, "
                + "full_name VARCHAR(150) NOT NULL, "
                + "birth_date VARCHAR(20) NOT NULL, "
                + "age INT NOT NULL, "
                + "address_zone VARCHAR(100) NOT NULL, "
                + "contact_number VARCHAR(30), "
                + "maintenance_meds TEXT, "
                + "next_prescription_date VARCHAR(20), "
                + "is_archived TINYINT(1) NOT NULL DEFAULT 0"
                + ");";

        String createUsersSQL = "CREATE TABLE IF NOT EXISTS staff_users ("
                + "id INT PRIMARY KEY AUTO_INCREMENT, "
                + "username VARCHAR(50) UNIQUE NOT NULL, "
                + "password VARCHAR(255) NOT NULL, "
                + "full_name VARCHAR(150) NOT NULL, "
                + "role VARCHAR(50) NOT NULL"
                + ");";

        String createHistorySQL = "CREATE TABLE IF NOT EXISTS pickup_history ("
                + "id INT PRIMARY KEY AUTO_INCREMENT, "
                + "osca_id VARCHAR(50) NOT NULL, "
                + "scheduled_date VARCHAR(20), "
                + "action_date VARCHAR(20) NOT NULL, "
                + "event_type VARCHAR(30) NOT NULL, "
                + "days_late INT NOT NULL DEFAULT 0, "
                + "notes VARCHAR(255), "
                + "recorded_by VARCHAR(100) NOT NULL, "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ");";

        String createAuditSQL = "CREATE TABLE IF NOT EXISTS audit_logs ("
                + "id INT PRIMARY KEY AUTO_INCREMENT, "
                + "log_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "username VARCHAR(50) NOT NULL, "
                + "role VARCHAR(50) NOT NULL, "
                + "action VARCHAR(50) NOT NULL, "
                + "target_osca_id VARCHAR(50), "
                + "details VARCHAR(255)"
                + ");";
        
        String createDoctorScheduleSQL = "CREATE TABLE IF NOT EXISTS doctor_schedule ("
                + "id INT PRIMARY KEY AUTO_INCREMENT, "
                + "doctor_name VARCHAR(100) NOT NULL, "
                + "visit_date DATE NOT NULL, "
                + "start_time TIME NOT NULL, "
                + "end_time TIME NULL, "
                + "status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED', "
                + "arrived_at TIMESTAMP NULL, "
                + "notes VARCHAR(255), "
                + "created_by VARCHAR(50) NOT NULL"
                + ");";
        
        String createMedicinesSQL = "CREATE TABLE IF NOT EXISTS medicines ("
                + "id INT PRIMARY KEY AUTO_INCREMENT, "
                + "name VARCHAR(120) NOT NULL, "
                + "strength VARCHAR(40) NOT NULL DEFAULT '', "
                + "form VARCHAR(40) NOT NULL DEFAULT 'Tablet', "
                + "default_unit VARCHAR(30) NOT NULL DEFAULT 'tablets', "
                + "is_active TINYINT(1) NOT NULL DEFAULT 1, "
                + "UNIQUE KEY uq_medicine_name_strength (name, strength)"
                + ");";

        String createSeniorMedsSQL = "CREATE TABLE IF NOT EXISTS senior_medications ("
                + "id INT PRIMARY KEY AUTO_INCREMENT, "
                + "senior_id INT NOT NULL, "
                + "medicine_id INT NOT NULL, "
                + "instructions VARCHAR(100) NOT NULL DEFAULT '', "
                + "qty_per_refill INT NULL, "
                + "unit VARCHAR(30) NOT NULL DEFAULT 'tablets', "
                + "supply_days INT NULL, "
                + "added_by VARCHAR(50) NOT NULL DEFAULT '', "
                + "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, "
                + "UNIQUE KEY uq_senior_med (senior_id, medicine_id), "
                + "CONSTRAINT fk_sm_senior FOREIGN KEY (senior_id) REFERENCES senior_citizens(id) ON DELETE CASCADE, "
                + "CONSTRAINT fk_sm_medicine FOREIGN KEY (medicine_id) REFERENCES medicines(id)"
                + ");";
        
        String createDispenseLogSQL = "CREATE TABLE IF NOT EXISTS medicine_dispense_log ("
                + "id INT PRIMARY KEY AUTO_INCREMENT, "
                + "pickup_id INT NOT NULL, "
                + "senior_id INT NOT NULL, "
                + "medicine_id INT NULL, "
                + "medicine_label VARCHAR(160) NOT NULL, "
                + "qty_given INT NOT NULL, "
                + "unit VARCHAR(30) NOT NULL DEFAULT 'tablets', "
                + "dispensed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "CONSTRAINT fk_mdl_pickup FOREIGN KEY (pickup_id) REFERENCES pickup_history(id) ON DELETE CASCADE, "
                + "CONSTRAINT fk_mdl_senior FOREIGN KEY (senior_id) REFERENCES senior_citizens(id) ON DELETE CASCADE"
                + ");";

        try (Connection serverConn = DriverManager.getConnection(SERVER_URL, DB_USER, DB_PASS);
             Statement serverStmt = serverConn.createStatement()) {
            serverStmt.executeUpdate(createDbSQL);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Cannot connect to XAMPP MySQL.\nMake sure MySQL is started in XAMPP!\n\nDetails: " + e.getMessage(),
                    "XAMPP Connection Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {

            // 1. Create tables
            stmt.executeUpdate(createSeniorsSQL);
            stmt.executeUpdate(createUsersSQL);
            stmt.executeUpdate(createHistorySQL);
            stmt.executeUpdate(createAuditSQL);
            stmt.executeUpdate(createDoctorScheduleSQL);
            stmt.executeUpdate(createMedicinesSQL);
            stmt.executeUpdate(createSeniorMedsSQL);
            stmt.executeUpdate(createMedicinesSQL);
            stmt.executeUpdate(createSeniorMedsSQL);
            stmt.executeUpdate(createDispenseLogSQL);
            ensureColumn(stmt, "ALTER TABLE senior_medications ADD COLUMN supply_days INT NULL");

            // 2. Safely upgrade existing tables (for databases created earlier)
            ensureColumn(stmt, "ALTER TABLE senior_citizens ADD COLUMN is_archived TINYINT(1) NOT NULL DEFAULT 0");
            stmt.executeUpdate("ALTER TABLE staff_users MODIFY COLUMN password VARCHAR(255) NOT NULL");
            ensureColumn(stmt, "ALTER TABLE staff_users ADD COLUMN recovery_code_hash VARCHAR(255) NULL");
            ensureColumn(stmt, "ALTER TABLE staff_users ADD COLUMN recovery_code_set_at TIMESTAMP NULL");

            // 3. Migrate any legacy plain-text passwords (e.g., old 'admin' / '1234') to PBKDF2 hashes
            migrateLegacyUsers(conn);

            if (isStaffTableEmpty(conn)) {
            seedUserIfMissing(conn, "admin", "Admin@2026", "Health Center Admin", "ADMIN");
            seedUserIfMissing(conn, "nurse", "Nurse@2026", "Rural Health Nurse", "NURSE");
            seedUserIfMissing(conn, "bhw",   "Bhw@2026",   "Barangay Health Worker", "BHW");
            }

            // 5. Performance indexes
            ensureIndex(stmt, "CREATE INDEX idx_seniors_name ON senior_citizens(full_name)");
            ensureIndex(stmt, "CREATE INDEX idx_seniors_zone ON senior_citizens(address_zone)");
            ensureIndex(stmt, "CREATE INDEX idx_seniors_rx ON senior_citizens(next_prescription_date)");
            ensureIndex(stmt, "CREATE INDEX idx_seniors_archived ON senior_citizens(is_archived)");
            ensureIndex(stmt, "CREATE INDEX idx_history_osca ON pickup_history(osca_id)");
            ensureIndex(stmt, "CREATE INDEX idx_audit_time ON audit_logs(log_time)");
            ensureIndex(stmt, "CREATE INDEX idx_doctor_schedule_date ON doctor_schedule(visit_date)");
            ensureIndex(stmt, "CREATE INDEX idx_senior_meds_senior ON senior_medications(senior_id)");
            ensureIndex(stmt, "CREATE INDEX idx_senior_meds_med ON senior_medications(medicine_id)");
            ensureIndex(stmt, "CREATE INDEX idx_dispense_pickup ON medicine_dispense_log(pickup_id)");
            ensureIndex(stmt, "CREATE INDEX idx_dispense_senior ON medicine_dispense_log(senior_id)");
            
            // One-time catalog seed + legacy maintenance_meds migration (safe: runs only if empty)
            MedicineDAO.seedDefaultCatalogAndMigrateLegacy(conn);

            System.out.println("SUCCESS: Database, tables, hashed role accounts, and indexes are ready!");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Table Setup Error: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private static boolean isStaffTableEmpty(Connection conn) throws SQLException {
        try (Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM staff_users")) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    private static void migrateLegacyUsers(Connection conn) throws SQLException {
        String selectSQL = "SELECT id, username, password, role FROM staff_users";
        String updateSQL = "UPDATE staff_users SET password = ?, role = ? WHERE id = ?";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(selectSQL);
             PreparedStatement upd = conn.prepareStatement(updateSQL)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String uname = rs.getString("username");
                String pwd = rs.getString("password");
                String role = rs.getString("role");
                boolean changed = false;

                // Upgrade old weak admin/1234 account automatically
                if ("admin".equalsIgnoreCase(uname) && "1234".equals(pwd)) {
                    pwd = SecurityUtil.hashPassword("Admin@2026");
                    role = "ADMIN";
                    changed = true;
                } else if (!SecurityUtil.isHashed(pwd)) {
                    pwd = SecurityUtil.hashPassword(pwd);
                    changed = true;
                }

                // Normalize old role text to standardized RBAC codes
                if ("admin".equalsIgnoreCase(uname) && !"ADMIN".equalsIgnoreCase(role)) {
                    role = "ADMIN";
                    changed = true;
                } else if ("Barangay Health Worker".equalsIgnoreCase(role)) {
                    role = "BHW";
                    changed = true;
                }

                if (changed) {
                    upd.setString(1, pwd);
                    upd.setString(2, role);
                    upd.setInt(3, id);
                    upd.executeUpdate();
                }
            }
        }
    }

    private static void seedUserIfMissing(Connection conn, String username,
            String plainPassword, String fullName, String role) throws SQLException {
        String sql = "INSERT IGNORE INTO staff_users (username, password, full_name, role) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, SecurityUtil.hashPassword(plainPassword));
            pstmt.setString(3, fullName);
            pstmt.setString(4, role);
            pstmt.executeUpdate();
        }
    }

    private static void ensureColumn(Statement stmt, String alterSQL) throws SQLException {
        try {
            stmt.executeUpdate(alterSQL);
        } catch (SQLException e) {
            // MySQL error 1060 = Duplicate column name (safe to ignore)
            if (e.getErrorCode() != 1060) {
                throw e;
            }
        }
    }

    private static void ensureIndex(Statement stmt, String createIndexSQL) throws SQLException {
        try {
            stmt.executeUpdate(createIndexSQL);
        } catch (SQLException e) {
            // MySQL error 1061 = Duplicate key name (safe to ignore)
            if (e.getErrorCode() != 1061) {
                throw e;
            }
        }
    }

    public static void main(String[] args) {
        initializeDatabase();
    }
}