package healthcenter;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;

public class DoctorScheduleDAO {

    /**
     * Returns {LocalDate date, LocalTime start, String doctorName} for the earliest
     * SCHEDULED visit with visit_date >= CURDATE(), or null if none exists.
     */
    public static Object[] getNextVisit() {
        String sql = "SELECT visit_date, start_time, doctor_name "
                + "FROM doctor_schedule "
                + "WHERE status = 'SCHEDULED' "
                + "AND (visit_date > CURDATE() OR (visit_date = CURDATE() AND COALESCE(end_time, start_time) >= CURTIME())) "
                + "ORDER BY visit_date ASC, start_time ASC "
                + "LIMIT 1";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                Date sqlDate = rs.getDate("visit_date");
                Time sqlTime = rs.getTime("start_time");
                String doctor = rs.getString("doctor_name");

                if (sqlDate != null && sqlTime != null) {
                    return new Object[]{sqlDate.toLocalDate(), sqlTime.toLocalTime(), doctor};
                }
            }
        } catch (SQLException e) {
            System.err.println("DoctorScheduleDAO warning: " + e.getMessage());
        }
        return null;
    }
}