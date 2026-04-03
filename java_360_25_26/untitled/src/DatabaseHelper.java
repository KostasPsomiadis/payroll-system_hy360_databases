import java.sql.*;
import java.time.LocalDate;
import java.time.Period;

public class DatabaseHelper {

    // Connection info for XAMPP
    private static final String URL = "jdbc:mysql://localhost:3306/hy360_payroll_2025?serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "";

    // Simple method to get connection
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }


    // Just insert the department name into TMHMA table to create department
    public static void addDepartment(String name) throws Exception {
        String sql = "INSERT INTO TMHMA (Onoma) VALUES (?)";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, name);
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new Exception("Error creating department: " + e.getMessage());
        }
    }


    // Adds a kid, but checks if parent is married first
    public static void addChild(int eid, LocalDate birthDate) throws Exception {
        Connection conn = getConnection();

        // Check if employee is married
        String checkStatusSql = "SELECT Oikogeneiakh_Katastash FROM YPALLHLOS WHERE eid = ?";
        try (PreparedStatement pstCheck = conn.prepareStatement(checkStatusSql)) {
            pstCheck.setInt(1, eid);
            ResultSet rs = pstCheck.executeQuery();

            if (!rs.next()) {
                throw new Exception("Employee ID not found.");
            }

            boolean isMarried = rs.getBoolean("Oikogeneiakh_Katastash");
            // If not married, stop here
            if (!isMarried) {
                throw new Exception("ERROR! Employees that are not married can't have a child!");
            }
        }

        try {
            // Find the next ID for the child
            String maxCidSql = "SELECT MAX(cid) FROM PAIDI WHERE eid = ?";
            int nextCid = 1;
            try (PreparedStatement pstMax = conn.prepareStatement(maxCidSql)) {
                pstMax.setInt(1, eid);
                ResultSet rs = pstMax.executeQuery();
                if (rs.next()) {
                    nextCid = rs.getInt(1) + 1;
                }
            }

            // Insert the child into the table
            String insertSql = "INSERT INTO PAIDI (eid, cid, Hmeromhnia_Gennhshs) VALUES (?, ?, ?)";
            try (PreparedStatement pstInsert = conn.prepareStatement(insertSql)) {
                pstInsert.setInt(1, eid);
                pstInsert.setInt(2, nextCid);
                pstInsert.setDate(3, java.sql.Date.valueOf(birthDate));
                pstInsert.executeUpdate();
            }
        } catch (SQLException e) {
            throw new Exception("Error adding child: " + e.getMessage());
        } finally {
            conn.close();
        }
    }


    // Updates details. If we leave something empty, it keeps the old value.
    public static void updateEmployeeDetails(int eid, String newAddress, String newPhone, String newIban, Boolean newFamilyStatus) throws Exception {
        Connection conn = getConnection();
        try {
            // 1. Get old data first
            String selectSql = "SELECT Dieythynsh_katoikias, Thlefwno, IBAN, Oikogeneiakh_Katastash FROM YPALLHLOS WHERE eid = ?";
            String oldAddress, oldPhone, oldIban;
            boolean oldStatus;

            try (PreparedStatement pstSel = conn.prepareStatement(selectSql)) {
                pstSel.setInt(1, eid);
                ResultSet rs = pstSel.executeQuery();
                if (!rs.next()) throw new Exception("Employee ID not found.");

                oldAddress = rs.getString("Dieythynsh_katoikias");
                oldPhone = rs.getString("Thlefwno");
                oldIban = rs.getString("IBAN");
                oldStatus = rs.getBoolean("Oikogeneiakh_Katastash");
            }

            // Check what to keep
            String finalAddress = (newAddress == null || newAddress.trim().isEmpty()) ? oldAddress : newAddress;
            String finalPhone = (newPhone == null || newPhone.trim().isEmpty()) ? oldPhone : newPhone;
            String finalIban = (newIban == null || newIban.trim().isEmpty()) ? oldIban : newIban;
            boolean finalStatus = (newFamilyStatus == null) ? oldStatus : newFamilyStatus;

            // Do the update query
            String updateSql = "UPDATE YPALLHLOS SET Dieythynsh_katoikias = ?, Thlefwno = ?, IBAN = ?, Oikogeneiakh_Katastash = ? WHERE eid = ?";
            try (PreparedStatement pstUpd = conn.prepareStatement(updateSql)) {
                pstUpd.setString(1, finalAddress);
                pstUpd.setString(2, finalPhone);
                pstUpd.setString(3, finalIban);
                pstUpd.setBoolean(4, finalStatus);
                pstUpd.setInt(5, eid);
                pstUpd.executeUpdate();
            }
        } catch (SQLException e) {
            throw new Exception("Update Error: " + e.getMessage());
        } finally {
            conn.close();
        }
    }

    // Runs any SQL we type and gives back the result string
    public static String executeRawQuery(String sql) throws Exception {
        StringBuilder result = new StringBuilder();
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            boolean isResultSet = stmt.execute(sql);

            if (isResultSet) {
                // If it's a SELECT, get the data
                try (ResultSet rs = stmt.getResultSet()) {
                    ResultSetMetaData metaData = rs.getMetaData();
                    int columnCount = metaData.getColumnCount();

                    // Column Headers
                    for (int i = 1; i <= columnCount; i++) result.append(metaData.getColumnName(i)).append("\t");
                    result.append("\n--------------------------------------------------\n");

                    // Row Data
                    while (rs.next()) {
                        for (int i = 1; i <= columnCount; i++) result.append(rs.getString(i)).append("\t");
                        result.append("\n");
                    }
                }
            } else {
                // If it's INSERT/UPDATE, just show rows affected
                int rows = stmt.getUpdateCount();
                result.append("Query executed. Rows affected: ").append(rows);
            }
        } catch (SQLException e) {
            throw new Exception("SQL Error: " + e.getMessage());
        }
        return result.toString();
    }


    // Show payroll status
    public static String getQuery1_PayrollStatus(LocalDate date) throws SQLException {
        StringBuilder sb = new StringBuilder("Payroll Status (" + date + "):\n");
        String sql = "SELECT y.Onoma, y.Epwnymo, y.Kathgoria_proswpikoy, p.Poso FROM YPALLHLOS y JOIN PLHRWMH p ON y.eid = p.eid WHERE p.Hmeromhnia_Plhrwmhs = ? ORDER BY y.Kathgoria_proswpikoy";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setDate(1, java.sql.Date.valueOf(date));
            ResultSet rs = pst.executeQuery();
            while (rs.next()) sb.append(rs.getString(3)).append(": ").append(rs.getString(2)).append(" ").append(rs.getString(1)).append(" - ").append(rs.getFloat(4)).append("€\n");
        }
        return sb.toString();
    }

    // Stats (Max, Min, Avg)
    public static String getQuery2_SalaryStats(LocalDate date) throws SQLException {
        StringBuilder sb = new StringBuilder("Stats (" + date + "):\n");
        String sql = "SELECT y.Kathgoria_proswpikoy, MAX(p.Poso), MIN(p.Poso), AVG(p.Poso) FROM YPALLHLOS y JOIN PLHRWMH p ON y.eid = p.eid WHERE p.Hmeromhnia_Plhrwmhs = ? GROUP BY y.Kathgoria_proswpikoy";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setDate(1, java.sql.Date.valueOf(date));
            ResultSet rs = pst.executeQuery();
            while (rs.next()) sb.append(rs.getString(1)).append(" -> Max: ").append(rs.getFloat(2)).append(", Min: ").append(rs.getFloat(3)).append(", Avg: ").append(rs.getFloat(4)).append("\n");
        }
        return sb.toString();
    }

    // Avg salary per month
    public static String getQuery3_AvgIncrease() throws SQLException {
        StringBuilder sb = new StringBuilder("Avg Evolution:\n");
        String sql = "SELECT Hmeromhnia_Plhrwmhs, AVG(Poso) FROM PLHRWMH GROUP BY Hmeromhnia_Plhrwmhs ORDER BY Hmeromhnia_Plhrwmhs";
        try (Connection conn = getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) sb.append(rs.getDate(1)).append(" -> ").append(rs.getFloat(2)).append("€\n");
        }
        return sb.toString();
    }

    // Payment history for one guy
    public static String getQuery4_EmployeeHistory(int eid) throws SQLException {
        StringBuilder sb = new StringBuilder("History for " + eid + ":\n");
        String sqlPay = "SELECT Hmeromhnia_Plhrwmhs, Poso FROM PLHRWMH WHERE eid = ? ORDER BY Hmeromhnia_Plhrwmhs DESC";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(sqlPay)) {
            pst.setInt(1, eid);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) sb.append(rs.getDate(1)).append(": ").append(rs.getFloat(2)).append("€\n");
        }
        return sb.toString();
    }

    // Total cost per category
    public static String getQuery5_TotalCost(LocalDate date) throws SQLException {
        StringBuilder sb = new StringBuilder("Total Cost (" + date + "):\n");
        String sql = "SELECT y.Kathgoria_proswpikoy, SUM(p.Poso) FROM YPALLHLOS y JOIN PLHRWMH p ON y.eid = p.eid WHERE p.Hmeromhnia_Plhrwmhs = ? GROUP BY y.Kathgoria_proswpikoy";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setDate(1, java.sql.Date.valueOf(date));
            ResultSet rs = pst.executeQuery();
            while (rs.next()) sb.append(rs.getString(1)).append(": ").append(rs.getFloat(2)).append("€\n");
        }
        return sb.toString();
    }

    // Hiring: inserts into YPALLHLOS and the sub-table
    public static void hireEmployee(int eid, String onoma, String epwnymo, String dieythynsh, String thlefwno, String iban, String trapeza, LocalDate hmeromhniaEnarxis, boolean isMarried, String kathgoria, String type, int did) throws Exception {
        if (hmeromhniaEnarxis.getDayOfMonth() != 1) throw new Exception("Hiring date must be 1st of month.");
        String insertYpallhlos = "INSERT INTO YPALLHLOS VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String insertSub = "PERMANENT".equals(type) ? "INSERT INTO MONIMOS_YPALLHLOS (eid) VALUES (?)" : "INSERT INTO SYMBASIOYXOS (eid) VALUES (?)";

        // Using transaction so we don't mess up data
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pst = conn.prepareStatement(insertYpallhlos)) {
                pst.setInt(1, eid);
                pst.setString(2, onoma); pst.setString(3, epwnymo); pst.setString(4, dieythynsh);
                pst.setString(5, thlefwno); pst.setString(6, iban); pst.setString(7, trapeza); pst.setDate(8, java.sql.Date.valueOf(hmeromhniaEnarxis));
                pst.setBoolean(9, isMarried); pst.setString(10, kathgoria); pst.setString(11, type);
                pst.setInt(12, did);
                pst.executeUpdate();
            }
            try (PreparedStatement pst = conn.prepareStatement(insertSub)) {
                pst.setInt(1, eid);
                pst.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) { throw new Exception("DB Error: " + e.getMessage()); }
    }

    // Sign a contract (only for contract workers)
    public static void signContract(int eid, LocalDate start, LocalDate end, float misthos) throws Exception {
        if (start.getDayOfMonth() != 1 || end.isBefore(start)) throw new Exception("Invalid Contract Dates");
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement("INSERT INTO SYMBASH (Hmeromhnia_Enarkshs_symbashs, Hmeromhnia_Lhkshs_symbashs, Misthos, eid) VALUES (?, ?, ?, ?)")) {
            pst.setDate(1, java.sql.Date.valueOf(start));
            pst.setDate(2, java.sql.Date.valueOf(end)); pst.setFloat(3, misthos); pst.setInt(4, eid); pst.executeUpdate();
        }
    }

    // Fire: Pay them first, then delete
    public static void fireOrRetireEmployee(int eid, LocalDate date, float baseAdmin, float baseTeaching, float bonusRes, float bonusLib) throws Exception {
        if (date.getDayOfMonth() != date.lengthOfMonth()) throw new Exception("Last day of month only.");
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);

            // Calc salary one last time
            float salary = calculateSalary(conn, eid, date, baseAdmin, baseTeaching, bonusRes, bonusLib);

            // Add payment record
            try (PreparedStatement pst = conn.prepareStatement("INSERT INTO PLHRWMH (Hmeromhnia_Plhrwmhs, Poso, eid) VALUES (?, ?, ?)")) {
                pst.setDate(1, java.sql.Date.valueOf(date));
                pst.setFloat(2, salary); pst.setInt(3, eid); pst.executeUpdate();
            }
            // Delete the guy
            try (PreparedStatement pst = conn.prepareStatement("DELETE FROM YPALLHLOS WHERE eid = ?")) {
                pst.setInt(1, eid);
                pst.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) { throw new Exception("DB Error: " + e.getMessage()); }
    }

    // Run payroll for everyone
    public static void runPayroll(LocalDate paymentDate, float baseAdmin, float baseTeaching, float bonusRes, float bonusLib) throws Exception {
        if (paymentDate.getDayOfMonth() != paymentDate.lengthOfMonth()) throw new Exception("Payroll only on last day.");
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstInsert = conn.prepareStatement("INSERT INTO PLHRWMH (Hmeromhnia_Plhrwmhs, Poso, eid) VALUES (?, ?, ?)");
                 Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT eid FROM YPALLHLOS")) {
                while (rs.next()) {
                    float salary = calculateSalary(conn, rs.getInt("eid"), paymentDate, baseAdmin, baseTeaching, bonusRes, bonusLib);
                    if (salary > 0) {
                        pstInsert.setDate(1, java.sql.Date.valueOf(paymentDate));
                        pstInsert.setFloat(2, salary); pstInsert.setInt(3, rs.getInt("eid")); pstInsert.addBatch();
                    }
                }
                pstInsert.executeBatch();
            }
            conn.commit();
        } catch (SQLException e) { throw new Exception("Payroll Error: " + e.getMessage()); }
    }

    // Helper to calc salary
    private static float calculateSalary(Connection conn, int eid, LocalDate paymentDate, float baseAdmin, float baseTeaching, float bonusRes, float bonusLib) throws SQLException {
        String sqlEmp = "SELECT * FROM YPALLHLOS WHERE eid = ?";
        try (PreparedStatement pst = conn.prepareStatement(sqlEmp)) {
            pst.setInt(1, eid);
            ResultSet rs = pst.executeQuery();
            if (!rs.next()) return 0;

            float vasikos = 0;
            // If Permanent
            if ("PERMANENT".equals(rs.getString("employment_type"))) {
                vasikos = "ADMIN".equals(rs.getString("Kathgoria_proswpikoy")) ? baseAdmin : baseTeaching;
                // +15% for every year after the 1st
                int years = Period.between(rs.getDate("Hmeromhnia_Enarkshs").toLocalDate(), paymentDate).getYears();
                if (years > 1) vasikos += vasikos * 0.15f * (years - 1);
            } else {
                // If Contract
                try (PreparedStatement pstC = conn.prepareStatement("SELECT Misthos FROM SYMBASH WHERE eid = ? AND ? BETWEEN Hmeromhnia_Enarkshs_symbashs AND Hmeromhnia_Lhkshs_symbashs")) {
                    pstC.setInt(1, eid);
                    pstC.setDate(2, java.sql.Date.valueOf(paymentDate));
                    ResultSet rsC = pstC.executeQuery();
                    if (rsC.next()) vasikos = rsC.getFloat("Misthos"); else return 0;
                }
            }

            // Family bonus: 5% spouse + 5% per kid under 18
            float familyRate = 0;
            if (rs.getBoolean("Oikogeneiakh_Katastash")) {
                familyRate += 0.05f;
                try (PreparedStatement pstK = conn.prepareStatement("SELECT COUNT(*) FROM PAIDI WHERE eid = ? AND DATEDIFF(?, Hmeromhnia_Gennhshs) / 365.25 < 18")) {
                    pstK.setInt(1, eid);
                    pstK.setDate(2, java.sql.Date.valueOf(paymentDate));
                    ResultSet rsK = pstK.executeQuery();
                    if (rsK.next()) familyRate += 0.05f * rsK.getInt(1);
                }
            }

            // Extra bonuses (Research/Library)
            float bonus = 0;
            if ("TEACHING".equals(rs.getString("Kathgoria_proswpikoy"))) {
                bonus = "PERMANENT".equals(rs.getString("employment_type")) ? bonusRes : bonusLib;
            }

            return vasikos + (vasikos * familyRate) + bonus;
        }
    }
}