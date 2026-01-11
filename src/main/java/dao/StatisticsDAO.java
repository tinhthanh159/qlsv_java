package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StatisticsDAO {

    public int countStudents() {
        return count("students");
    }

    public int countLecturers() {
        return count("lecturers");
    }

    public int countCourses() {
        return count("courses");
    }

    public int countClasses() {
        return count("classes");
    }

    private int count(String tableName) {
        String sql = "SELECT COUNT(*) FROM " + tableName + " WHERE deleted_at IS NULL";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
