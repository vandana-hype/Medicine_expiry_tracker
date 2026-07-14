import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicineDatabase {
    private static final String DB_URL = "jdbc:sqlite:medicine_tracker.db";

    public MedicineDatabase() {
        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS medicines (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "manufacturer TEXT, " +
                "batchNo TEXT, " +
                "expiryDate TEXT, " +
                "quantity INTEGER, " +
                "price REAL)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addMedicine(String name, String manufacturer, String batchNo, String expiryDate, int quantity, double price) {
        String sql = "INSERT INTO medicines(name, manufacturer, batchNo, expiryDate, quantity, price) VALUES(?,?,?,?,?,?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, manufacturer);
            pstmt.setString(3, batchNo);
            pstmt.setString(4, expiryDate);
            pstmt.setInt(5, quantity);
            pstmt.setDouble(6, price);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Medicine> getAllMedicines() {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicines ORDER BY expiryDate ASC";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Medicine(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("manufacturer"),
                        rs.getString("batchNo"),
                        rs.getString("expiryDate"),
                        rs.getInt("quantity"),
                        rs.getDouble("price")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
