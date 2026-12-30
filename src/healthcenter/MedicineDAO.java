package healthcenter;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Collections;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

public class MedicineDAO {

    /** Seniors return 1 full week (7 days) BEFORE their medicine supply runs out. */
    public static final int EARLY_REFILL_BUFFER_DAYS = 7;

    public static class CatalogMedicine {
        public final int id;
        public final String name;
        public final String strength;
        public final String form;
        public final String defaultUnit;
        public final boolean active;

        public CatalogMedicine(int id, String name, String strength, String form, String defaultUnit, boolean active) {
            this.id = id;
            this.name = (name == null) ? "" : name.trim();
            this.strength = (strength == null) ? "" : strength.trim();
            this.form = (form == null) ? "Tablet" : form.trim();
            this.defaultUnit = (defaultUnit == null || defaultUnit.trim().isEmpty()) ? "tablets" : defaultUnit.trim();
            this.active = active;
        }

        public String getDisplayLabel() {
            return strength.isEmpty() ? name : (name + " " + strength);
        }

        @Override
        public String toString() {
            return getDisplayLabel();
        }
    }

    public static class SeniorMedication {
        public final int id;
        public final int seniorId;
        public final int medicineId;
        public final String medicineLabel;
        public final String instructions;
        public final Integer qtyPerRefill;   // nullable (shown as "—")
        public final String unit;
        public final Integer supplyDays;     // nullable (e.g., 30 days -> pickup in 23 days)
        public final String addedBy;

        public SeniorMedication(int id, int seniorId, int medicineId, String medicineLabel,
                                String instructions, Integer qtyPerRefill, String unit,
                                Integer supplyDays, String addedBy) {
            this.id = id;
            this.seniorId = seniorId;
            this.medicineId = medicineId;
            this.medicineLabel = medicineLabel;
            this.instructions = (instructions == null) ? "" : instructions.trim();
            this.qtyPerRefill = qtyPerRefill;
            this.unit = (unit == null || unit.trim().isEmpty()) ? "tablets" : unit.trim();
            this.supplyDays = supplyDays;
            this.addedBy = (addedBy == null) ? "" : addedBy;
        }
    }

    /**
     * Calculates the early pickup date: 1 week (7 days) before the medicine runs out.
     * Example: 30-day supply -> return in 23 days; 15-day supply -> return in 8 days.
     */
    /** Returns the early-refill buffer in days based on supply length. */
    public static int getEarlyBufferDays(int supplyDays) {
        if (supplyDays >= 15) return EARLY_REFILL_BUFFER_DAYS; // 7 days (1 week early)
        if (supplyDays >= 8)  return 3;                        // 8–14d supply -> 3 days early
        if (supplyDays >= 4)  return 2;                        // 4–7d supply (1 wk) -> 2 days early
        if (supplyDays >= 2)  return 1;                        // 2–3d supply -> 1 day early
        return 0;  
    }

    public static int calculateEarlyPickupDays(int supplyDays) {
        if (supplyDays <= 1) return 1;
        return Math.max(1, supplyDays - getEarlyBufferDays(supplyDays));
    }

    public static LocalDate calculateEarlyRefillDate(LocalDate fromDate, int supplyDays) {
        return fromDate.plusDays(calculateEarlyPickupDays(supplyDays));
    }

    /** Formats a full summary into compact table link text: "Metformin 500 mg (+2 more)" */
    public static String formatCompactDisplay(String fullSummary, boolean canEdit) {
        if (fullSummary == null || fullSummary.trim().isEmpty()) {
            return canEdit ? "+ Add meds" : "—";
        }
        String[] parts = fullSummary.split(",");
        List<String> clean = new ArrayList<>();
        for (String p : parts) {
            String t = p.trim();
            if (!t.isEmpty()) clean.add(t);
        }
        if (clean.isEmpty()) {
            return canEdit ? "+ Add meds" : "—";
        }
        String first = clean.get(0);
        if (clean.size() == 1) {
            return first;
        }
        String firstNameOnly = first.replaceAll("\\s*\\([^)]*\\)$", "").trim();
        return firstNameOnly + " (+" + (clean.size() - 1) + " more)";
    }

    /** Builds a clean HTML tooltip showing all medicines when hovering a table cell */
    public static String buildTooltipHtml(String fullSummary) {
        if (fullSummary == null || fullSummary.trim().isEmpty()) {
            return "<html><b>No maintenance medicines assigned</b><br>Click to open Maintenance Medicines window.</html>";
        }
        StringBuilder sb = new StringBuilder("<html><b>Assigned Maintenance Medicines:</b><br>");
        for (String part : fullSummary.split(",")) {
            String t = part.trim();
            if (!t.isEmpty()) {
                sb.append("• ").append(escapeHtml(t)).append("<br>");
            }
        }
        sb.append("<i>Click to view/manage list &amp; quantities</i></html>");
        return sb.toString();
    }

    private static String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // =========================================================================
    // CATALOG OPERATIONS
    // =========================================================================

    public static List<CatalogMedicine> getActiveCatalog() throws SQLException {
        List<CatalogMedicine> list = new ArrayList<>();
        String sql = "SELECT id, name, strength, form, default_unit, is_active "
                + "FROM medicines WHERE is_active = 1 ORDER BY name ASC, strength ASC";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new CatalogMedicine(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("strength"),
                        rs.getString("form"),
                        rs.getString("default_unit"),
                        rs.getInt("is_active") == 1
                ));
            }
        }
        return list;
    }

    public static CatalogMedicine addCatalogMedicine(String name, String strength, String form, String defaultUnit)
            throws SQLException {
        String cleanName = (name == null) ? "" : name.trim();
        String cleanStrength = (strength == null) ? "" : strength.trim();
        String cleanForm = (form == null || form.trim().isEmpty()) ? "Tablet" : form.trim();
        String cleanUnit = (defaultUnit == null || defaultUnit.trim().isEmpty()) ? "tablets" : defaultUnit.trim();

        String sql = "INSERT INTO medicines (name, strength, form, default_unit, is_active) VALUES (?, ?, ?, ?, 1)";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cleanName);
            ps.setString(2, cleanStrength);
            ps.setString(3, cleanForm);
            ps.setString(4, cleanUnit);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : -1;
                return new CatalogMedicine(id, cleanName, cleanStrength, cleanForm, cleanUnit, true);
            }
        }
    }

    // =========================================================================
    // SENIOR MEDICATIONS CRUD + AUTO-SYNC TO senior_citizens.maintenance_meds
    // =========================================================================

    public static List<SeniorMedication> getSeniorMedications(int seniorId) throws SQLException {
        List<SeniorMedication> list = new ArrayList<>();
        String sql = "SELECT sm.id, sm.senior_id, sm.medicine_id, m.name, m.strength, "
                + "sm.instructions, sm.qty_per_refill, sm.unit, sm.supply_days, sm.added_by "
                + "FROM senior_medications sm "
                + "JOIN medicines m ON sm.medicine_id = m.id "
                + "WHERE sm.senior_id = ? "
                + "ORDER BY sm.id ASC";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, seniorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String mName = rs.getString("name");
                    String mStrength = rs.getString("strength");
                    String label = (mStrength == null || mStrength.trim().isEmpty())
                            ? mName : (mName + " " + mStrength);
                    Object qtyObj = rs.getObject("qty_per_refill");
                    Integer qty = (qtyObj == null) ? null : ((Number) qtyObj).intValue();
                    Object daysObj = rs.getObject("supply_days");
                    Integer supplyDays = (daysObj == null) ? null : ((Number) daysObj).intValue();

                    list.add(new SeniorMedication(
                            rs.getInt("id"),
                            rs.getInt("senior_id"),
                            rs.getInt("medicine_id"),
                            label,
                            rs.getString("instructions"),
                            qty,
                            rs.getString("unit"),
                            supplyDays,
                            rs.getString("added_by")
                    ));
                }
            }
        }
        return list;
    }

    public static void addSeniorMedication(int seniorId, int medicineId, String instructions,
                                           Integer qtyPerRefill, String unit, Integer supplyDays,
                                           String addedBy) throws SQLException {
        String sql = "INSERT INTO senior_medications "
                + "(senior_id, medicine_id, instructions, qty_per_refill, unit, supply_days, added_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, seniorId);
                    ps.setInt(2, medicineId);
                    ps.setString(3, (instructions == null) ? "" : instructions.trim());
                    if (qtyPerRefill == null || qtyPerRefill <= 0) {
                        ps.setNull(4, Types.INTEGER);
                    } else {
                        ps.setInt(4, qtyPerRefill);
                    }
                    ps.setString(5, (unit == null || unit.trim().isEmpty()) ? "tablets" : unit.trim());
                    if (supplyDays == null || supplyDays <= 0) {
                        ps.setNull(6, Types.INTEGER);
                    } else {
                        ps.setInt(6, supplyDays);
                    }
                    ps.setString(7, addedBy);
                    ps.executeUpdate();
                }
                syncSeniorMedsSummary(conn, seniorId);
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public static void updateSeniorMedication(int rowId, int seniorId, int medicineId, String instructions,
                                              Integer qtyPerRefill, String unit, Integer supplyDays)
            throws SQLException {
        String sql = "UPDATE senior_medications SET medicine_id = ?, instructions = ?, "
                + "qty_per_refill = ?, unit = ?, supply_days = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, medicineId);
                    ps.setString(2, (instructions == null) ? "" : instructions.trim());
                    if (qtyPerRefill == null || qtyPerRefill <= 0) {
                        ps.setNull(3, Types.INTEGER);
                    } else {
                        ps.setInt(3, qtyPerRefill);
                    }
                    ps.setString(4, (unit == null || unit.trim().isEmpty()) ? "tablets" : unit.trim());
                    if (supplyDays == null || supplyDays <= 0) {
                        ps.setNull(5, Types.INTEGER);
                    } else {
                        ps.setInt(5, supplyDays);
                    }
                    ps.setInt(6, rowId);
                    ps.executeUpdate();
                }
                syncSeniorMedsSummary(conn, seniorId);
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public static void removeSeniorMedication(int rowId, int seniorId) throws SQLException {
        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM senior_medications WHERE id = ?")) {
                    ps.setInt(1, rowId);
                    ps.executeUpdate();
                }
                syncSeniorMedsSummary(conn, seniorId);
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    /** Rebuilds senior_citizens.maintenance_meds so Notices, SMS, CSV & Reports stay 100% compatible. */
    public static String syncSeniorMedsSummary(Connection conn, int seniorId) throws SQLException {
        StringBuilder sb = new StringBuilder();
        String selectSql = "SELECT m.name, m.strength, sm.qty_per_refill, sm.unit "
                + "FROM senior_medications sm "
                + "JOIN medicines m ON sm.medicine_id = m.id "
                + "WHERE sm.senior_id = ? ORDER BY sm.id ASC";
        try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setInt(1, seniorId);
            try (ResultSet rs = ps.executeQuery()) {
                boolean first = true;
                while (rs.next()) {
                    if (!first) sb.append(", ");
                    first = false;
                    String name = rs.getString("name");
                    String strength = rs.getString("strength");
                    sb.append(name);
                    if (strength != null && !strength.trim().isEmpty()) {
                        sb.append(" ").append(strength.trim());
                    }
                    Object qtyObj = rs.getObject("qty_per_refill");
                    if (qtyObj != null && ((Number) qtyObj).intValue() > 0) {
                        String unit = rs.getString("unit");
                        sb.append(" (").append(((Number) qtyObj).intValue());
                        if (unit != null && !unit.trim().isEmpty()) {
                            sb.append(" ").append(unit.trim());
                        }
                        sb.append(")");
                    }
                }
            }
        }

        String summary = sb.toString();
        try (PreparedStatement upd = conn.prepareStatement(
                "UPDATE senior_citizens SET maintenance_meds = ? WHERE id = ?")) {
            upd.setString(1, summary);
            upd.setInt(2, seniorId);
            upd.executeUpdate();
        }
        return summary;
    }

    /** Finds the shortest assigned supply_days for a senior (used for 1-week early refill calculation). */
    public static Integer getShortestSupplyDays(int seniorId) {
        String sql = "SELECT MIN(supply_days) AS min_days FROM senior_medications "
                + "WHERE senior_id = ? AND supply_days IS NOT NULL AND supply_days > 0";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, seniorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getObject("min_days") != null) {
                    return rs.getInt("min_days");
                }
            }
        } catch (SQLException ignored) {}
        return null;
    }

    /** Top assigned medicines report helper (for Summary Report). */
    public static List<Object[]> getTopAssignedMedicines(int limit) {
        List<Object[]> results = new ArrayList<>();
        String sql = "SELECT TRIM(CONCAT(m.name, IF(m.strength = '', '', CONCAT(' ', m.strength)))) AS label, "
                + "COUNT(DISTINCT sm.senior_id) AS senior_cnt "
                + "FROM senior_medications sm "
                + "JOIN medicines m ON sm.medicine_id = m.id "
                + "JOIN senior_citizens s ON sm.senior_id = s.id "
                + "WHERE s.is_archived = 0 "
                + "GROUP BY m.id, label "
                + "ORDER BY senior_cnt DESC, label ASC LIMIT ?";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new Object[]{rs.getString("label"), rs.getInt("senior_cnt")});
                }
            }
        } catch (SQLException ignored) {}
        return results;
    }

    // =========================================================================
    // ONE-TIME AUTOMATIC MIGRATION OF EXISTING 1,001 SENIORS + DEFAULT CATALOG
    // =========================================================================

    private static final Pattern TRAILING_STRENGTH = Pattern.compile(
            "^(.*?)\\s+(\\d+(?:\\.\\d+)?\\s*(?:mg|mcg|g|ml|iu|IU|%))$", Pattern.CASE_INSENSITIVE);

    public static void seedDefaultCatalogAndMigrateLegacy(Connection conn) throws SQLException {
        // 1. Seed common Barangay Health Center medicines if missing
        String[][] defaults = {
            {"Amlodipine", "5 mg", "Tablet", "tablets"},
            {"Amlodipine", "10 mg", "Tablet", "tablets"},
            {"Losartan", "50 mg", "Tablet", "tablets"},
            {"Losartan", "100 mg", "Tablet", "tablets"},
            {"Metformin", "500 mg", "Tablet", "tablets"},
            {"Glimepiride", "2 mg", "Tablet", "tablets"},
            {"Atorvastatin", "20 mg", "Tablet", "tablets"},
            {"Simvastatin", "20 mg", "Tablet", "tablets"},
            {"Metoprolol", "50 mg", "Tablet", "tablets"},
            {"Aspirin", "80 mg", "Tablet", "tablets"},
            {"Clopidogrel", "75 mg", "Tablet", "tablets"},
            {"Calcium + Vitamin D3", "", "Tablet", "tablets"}
        };
        String seedSql = "INSERT IGNORE INTO medicines (name, strength, form, default_unit, is_active) VALUES (?, ?, ?, ?, 1)";
        try (PreparedStatement ps = conn.prepareStatement(seedSql)) {
            for (String[] d : defaults) {
                ps.setString(1, d[0]);
                ps.setString(2, d[1]);
                ps.setString(3, d[2]);
                ps.setString(4, d[3]);
                ps.addBatch();
            }
            ps.executeBatch();
        }

        // 2. Run migration ONLY when senior_medications is empty so it never runs twice
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM senior_medications")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        boolean prevAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try {
            // Load existing catalog into a lookup map: "name|strength" (lowercase) -> id
            Map<String, Integer> catalogMap = new HashMap<>();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT id, name, strength FROM medicines")) {
                while (rs.next()) {
                    String key = (rs.getString("name").trim() + "|" + rs.getString("strength").trim()).toLowerCase();
                    catalogMap.put(key, rs.getInt("id"));
                }
            }

            String insertCatalogSql = "INSERT INTO medicines (name, strength, form, default_unit, is_active) VALUES (?, ?, 'Tablet', 'tablets', 1)";
            String insertLinkSql = "INSERT IGNORE INTO senior_medications "
                    + "(senior_id, medicine_id, instructions, qty_per_refill, unit, supply_days, added_by) "
                    + "VALUES (?, ?, '', NULL, 'tablets', NULL, 'migration')";

            int migratedLinks = 0;
            try (Statement readSeniors = conn.createStatement();
                 ResultSet rs = readSeniors.executeQuery(
                         "SELECT id, maintenance_meds FROM senior_citizens "
                         + "WHERE maintenance_meds IS NOT NULL AND TRIM(maintenance_meds) != ''");
                 PreparedStatement insCat = conn.prepareStatement(insertCatalogSql, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement insLink = conn.prepareStatement(insertLinkSql)) {

                while (rs.next()) {
                    int seniorId = rs.getInt("id");
                    String raw = rs.getString("maintenance_meds");
                    for (String token : raw.split(",")) {
                        String item = token.trim().replaceAll("\\s*\\([^)]*\\)$", "").trim();
                        if (item.isEmpty()) continue;

                        String medName = item;
                        String strength = "";
                        Matcher m = TRAILING_STRENGTH.matcher(item);
                        if (m.matches()) {
                            medName = m.group(1).trim();
                            strength = m.group(2).trim().replaceAll("(?i)^(\\d+(?:\\.\\d+)?)\\s*([a-z%]+)$", "$1 $2");
                        }

                        String key = (medName + "|" + strength).toLowerCase();
                        Integer medId = catalogMap.get(key);
                        if (medId == null) {
                            insCat.setString(1, medName);
                            insCat.setString(2, strength);
                            insCat.executeUpdate();
                            try (ResultSet gen = insCat.getGeneratedKeys()) {
                                if (gen.next()) {
                                    medId = gen.getInt(1);
                                    catalogMap.put(key, medId);
                                }
                            }
                        }

                        if (medId != null) {
                            insLink.setInt(1, seniorId);
                            insLink.setInt(2, medId);
                            insLink.addBatch();
                            migratedLinks++;
                        }
                    }
                }
                insLink.executeBatch();
            }

            conn.commit();
            System.out.println("MIGRATION: Populated " + migratedLinks + " senior_medications rows (quantities left blank for Nurse).");
        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(prevAutoCommit);
        }
    }
    
    // =========================================================================
    // PHASE 3: DISPENSED QUANTITIES AT MARK PICKED UP & PICKUP HISTORY
    // =========================================================================

    public static class DispensedItem {
        public final Integer medicineId;
        public final String medicineLabel;
        public final int qtyGiven;
        public final String unit;

        public DispensedItem(Integer medicineId, String medicineLabel, int qtyGiven, String unit) {
            this.medicineId = medicineId;
            this.medicineLabel = medicineLabel;
            this.qtyGiven = qtyGiven;
            this.unit = (unit == null || unit.trim().isEmpty()) ? "tablets" : unit.trim();
        }
    }

    /**
     * Prompts Nurse/Admin to confirm or adjust the exact quantity dispensed for each assigned medicine.
     * Returns null if cancelled; returns empty list if the senior has no assigned catalog medicines yet.
     */
    public static List<DispensedItem> showDispenseConfirmDialog(Component parent, int seniorId, String fullName) {
        List<SeniorMedication> meds;
        try {
            meds = getSeniorMedications(seniorId);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(parent,
                    "Unable to load assigned medicines:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        if (meds.isEmpty()) {
            return Collections.emptyList();
        }

        JPanel grid = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 6, 4, 6);
        gc.anchor = GridBagConstraints.WEST;

        gc.gridx = 0; gc.gridy = 0;
        JLabel h1 = new JLabel("Medicine");
        h1.setFont(new Font("Segoe UI", Font.BOLD, 12));
        grid.add(h1, gc);

        gc.gridx = 1;
        JLabel h2 = new JLabel("Qty Given (0 = skipped)");
        h2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        grid.add(h2, gc);

        gc.gridx = 2;
        JLabel h3 = new JLabel("Unit");
        h3.setFont(new Font("Segoe UI", Font.BOLD, 12));
        grid.add(h3, gc);

        List<JSpinner> spinners = new ArrayList<>();
        for (int i = 0; i < meds.size(); i++) {
            SeniorMedication m = meds.get(i);
            int defaultQty = (m.qtyPerRefill != null && m.qtyPerRefill > 0) ? m.qtyPerRefill : 30;
            JSpinner sp = new JSpinner(new SpinnerNumberModel(defaultQty, 0, 999, 1));
            sp.setPreferredSize(new Dimension(80, 26));
            spinners.add(sp);

            gc.gridy = i + 1;
            gc.gridx = 0;
            grid.add(new JLabel(m.medicineLabel), gc);
            gc.gridx = 1;
            grid.add(sp, gc);
            gc.gridx = 2;
            grid.add(new JLabel(m.unit), gc);
        }

        JScrollPane scroll = new JScrollPane(grid);
        scroll.setPreferredSize(new Dimension(430, Math.min(260, 55 + meds.size() * 34)));

        JPanel wrapper = new JPanel(new BorderLayout(0, 8));
        JLabel lblNote = new JLabel("Verify actual quantities handed to patient (adjust if partial supply; 0 = skipped):");
        lblNote.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        wrapper.add(lblNote, BorderLayout.NORTH);
        wrapper.add(scroll, BorderLayout.CENTER);

        int res = JOptionPane.showConfirmDialog(parent, wrapper,
                "Confirm Quantities Dispensed — " + fullName,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return null;
        }

        List<DispensedItem> given = new ArrayList<>();
        for (int i = 0; i < meds.size(); i++) {
            JSpinner sp = spinners.get(i);
            try {
                sp.commitEdit();
            } catch (java.text.ParseException ex) {
                JOptionPane.showMessageDialog(parent,
                        "Invalid quantity for " + meds.get(i).medicineLabel + ". Enter a whole number (0-999).",
                        "Invalid Quantity", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            int qty = ((Number) sp.getValue()).intValue();
                        if (qty > 0) {
                SeniorMedication m = meds.get(i);
                given.add(new DispensedItem(m.medicineId, m.medicineLabel, qty, m.unit));
            }
        }
        if (given.isEmpty()) {
            JOptionPane.showMessageDialog(parent,
                    "All quantities are set to 0 (nothing dispensed).\n"
                    + "Enter at least 1 dispensed medicine, or cancel and use RESCHEDULE instead.",
                    "Nothing Dispensed", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return given;
    }
            
            
    /** Saves dispensed medicine quantities inside an active transaction. */
    public static void saveDispenseLog(Connection conn, int pickupId, int seniorId,
                                       List<DispensedItem> items) throws SQLException {
        if (items == null || items.isEmpty()) return;
        String sql = "INSERT INTO medicine_dispense_log "
                + "(pickup_id, senior_id, medicine_id, medicine_label, qty_given, unit) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (DispensedItem item : items) {
                ps.setInt(1, pickupId);
                ps.setInt(2, seniorId);
                if (item.medicineId == null) {
                    ps.setNull(3, Types.INTEGER);
                } else {
                    ps.setInt(3, item.medicineId);
                }
                ps.setString(4, item.medicineLabel);
                ps.setInt(5, item.qtyGiven);
                ps.setString(6, item.unit);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /** Formats a list of dispensed items into a compact readable string. */
    public static String formatDispensedSummary(List<DispensedItem> items) {
        if (items == null || items.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(", ");
            DispensedItem it = items.get(i);
            sb.append(it.medicineLabel).append(" (").append(it.qtyGiven).append(" ").append(it.unit).append(")");
        }
        return sb.toString();
    }

    /** Loads dispensed medicine summaries keyed by pickup_history.id for PickupHistoryFrame. */
    public static Map<Integer, String> getDispensedSummaryMapByOsca(String oscaId) {
        Map<Integer, StringBuilder> builders = new HashMap<>();
        String sql = "SELECT d.pickup_id, d.medicine_label, d.qty_given, d.unit "
                + "FROM medicine_dispense_log d "
                + "JOIN pickup_history h ON d.pickup_id = h.id "
                + "WHERE h.osca_id = ? "
                + "ORDER BY d.pickup_id DESC, d.id ASC";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, oscaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int pid = rs.getInt("pickup_id");
                    String entry = rs.getString("medicine_label")
                            + " (" + rs.getInt("qty_given") + " " + rs.getString("unit") + ")";
                    builders.computeIfAbsent(pid, k -> new StringBuilder());
                    StringBuilder sb = builders.get(pid);
                    if (sb.length() > 0) sb.append(", ");
                    sb.append(entry);
                }
            }
        } catch (SQLException ignored) {}

        Map<Integer, String> result = new HashMap<>();
        for (Map.Entry<Integer, StringBuilder> e : builders.entrySet()) {
            result.put(e.getKey(), e.getValue().toString());
        }
        return result;
    }
}