import java.sql.*;
import java.util.Scanner;
public class HospitalManagementSystem {
    // Database connection variables
    static final String URL = "jdbc:mysql://localhost:3306/hospital_db";
    static final String USER = "root";
    static final String PASSWORD = "S915455@s4546";
    static Scanner sc = new Scanner(System.in);
    public static void main(String[] args) {
        int choice;
        do {
            System.out.println("\n====== HOSPITAL MANAGEMENT SYSTEM ======");
            System.out.println("1. Add Patient");
            System.out.println("2. View All Patients");
            System.out.println("3. Update Patient");
            System.out.println("4. Delete Patient");
            System.out.println("5. View Appointments");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");
            try {
                choice = sc.nextInt();
                sc.nextLine(); // consume newline
            } catch (Exception e) {
                System.out.println("❌ Invalid input. Please enter a number.");
                sc.nextLine(); // clear buffer
                choice = 0;
                continue;
            }
            switch (choice) {  // ✅ FIXED: Was an incomplete "switch" token
                case 1:
                    addPatient();
                    break;
                case 2:
                    viewPatients();
                    break;
                case 3:
                    updatePatient();
                    break;
                case 4:
                    deletePatient();
                    break;
                case 5:
                    viewAppointments();
                    break;
                case 6:
                    System.out.println("👋 Exiting program...");
                    break;
                default:
                    System.out.println("❌ Invalid choice, please try again.");
            }
        } while (choice != 6);
        sc.close();
    }
    // Helper method to get a database connection
    private static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found", e);
        }
    }
    // ===================== CRUD FUNCTIONS ======================
    // 1️⃣ Add a new patient
    static void addPatient() {
        try {
            System.out.print("Enter name: ");
            String name = sc.nextLine();
            System.out.print("Enter gender (Male/Female/Other): ");
            String gender = sc.nextLine();
            System.out.print("Enter age: ");
            int age = sc.nextInt();
            sc.nextLine();
            System.out.print("Enter address: ");
            String address = sc.nextLine();
            System.out.print("Enter phone: ");
            String phone = sc.nextLine();
            System.out.print("Enter email: ");
            String email = sc.nextLine();
            String sql = "INSERT INTO patient (name, gender, age, address, phone, email) VALUES (?, ?, ?, ?, ?, ?)";
            // try-with-resources automatically closes connection and statement
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setString(2, gender);
                ps.setInt(3, age);
                ps.setString(4, address);
                ps.setString(5, phone);
                ps.setString(6, email);
                int rowsAffected = ps.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("✅ Patient added successfully!");
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Database error: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Invalid input: " + e.getMessage());
            sc.nextLine(); // clear buffer
        }
    }
    // 2️⃣ View all patients
    static void viewPatients() {
        String sql = "SELECT * FROM patient";
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n========== Patient List ==========");
            System.out.printf("%-5s %-20s %-10s %-5s %-15s %-25s%n",
                    "ID", "Name", "Gender", "Age", "Phone", "Email");
            System.out.println("=".repeat(85));
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                System.out.printf("%-5d %-20s %-10s %-5d %-15s %-25s%n",
                        rs.getInt("patient_id"),
                        rs.getString("name"),
                        rs.getString("gender"),
                        rs.getInt("age"),
                        rs.getString("phone"),
                        rs.getString("email"));
            }
            if (!hasData) {
                System.out.println("No patients found.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error retrieving patients: " + e.getMessage());
        }
    }
    // 3️⃣ Update patient information
    static void updatePatient() {
        try {
            System.out.print("Enter Patient ID to update: ");
            int id = sc.nextInt();
            sc.nextLine();
            System.out.print("Enter new address: ");
            String newAddress = sc.nextLine();
            String sql = "UPDATE patient SET address = ? WHERE patient_id = ?";
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, newAddress);
                ps.setInt(2, id);
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    System.out.println("✅ Patient updated successfully!");
                } else {
                    System.out.println("❌ Patient not found.");
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error updating patient: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Invalid input: " + e.getMessage());
            sc.nextLine();
        }
    }
    // 4️⃣ Delete a patient
    static void deletePatient() {
        try {
            System.out.print("Enter Patient ID to delete: ");
            int id = sc.nextInt();
            sc.nextLine();
            String sql = "DELETE FROM patient WHERE patient_id = ?";
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    System.out.println("✅ Patient deleted successfully!");
                } else {
                    System.out.println("❌ Patient not found.");
                }
            }
        } catch (SQLException e) {
            // Check for foreign key constraint violation
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                System.err.println("❌ Cannot delete: Patient has related appointments.");
            } else {
                System.err.println("❌ Error deleting patient: " + e.getMessage());
            }
        } catch (Exception e) {
            System.err.println("❌ Invalid input: " + e.getMessage());
            sc.nextLine();
        }
    }
    // 5️⃣ View Appointments with Doctor and Patient info
    static void viewAppointments() {
        String sql = """
                SELECT a.appointment_id, p.name AS patient_name, d.name AS doctor_name,
                       a.appointment_date, a.status
                FROM appointment a
                JOIN patient p ON a.patient_id = p.patient_id
                JOIN doctor d ON a.doctor_id = d.doctor_id
                ORDER BY a.appointment_date DESC
                """;
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n========== Appointments ==========");
            System.out.printf("%-5s %-20s %-20s %-20s %-10s%n",
                    "ID", "Patient", "Doctor", "Date", "Status");
            System.out.println("=".repeat(80));
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                System.out.printf("%-5d %-20s %-20s %-20s %-10s%n",
                        rs.getInt("appointment_id"),
                        rs.getString("patient_name"),
                        rs.getString("doctor_name"),
                        rs.getTimestamp("appointment_date"),
                        rs.getString("status"));
            }
            if (!hasData) {
                System.out.println("No appointments found.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error retrieving appointments: " + e.getMessage());
        }
    }
}