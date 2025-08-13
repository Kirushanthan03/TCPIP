import modelDto.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class MySqlStrategy implements DatabaseStrategy {

    private Connection connection;

    // Constructor to initialize the connection
    public MySqlStrategy() {
        try {
            this.connection = MySQLManager.getInstance().getConnection();
            System.out.println("MySQL connection established successfully");

            // Create table if it doesn't exist
            createTableIfNotExists();
        } catch (SQLException e) {
            System.err.println("Failed to connect to MySQL: " + e.getMessage());
            throw new RuntimeException("MySQL connection failed", e);
        }
    }

    private void createTableIfNotExists() throws SQLException {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS students (" +
                "id INT PRIMARY KEY, " +
                "name VARCHAR(100) NOT NULL, " +
                "department VARCHAR(100) NOT NULL) " ;

        try (PreparedStatement statement = connection.prepareStatement(createTableSQL)) {
            statement.execute();
            System.out.println("Students table checked/created successfully");
        }
    }

    @Override
    public void save(Student student) {
        String insertSQL = "INSERT INTO students (id, name, department) VALUES (?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(insertSQL)) {
            statement.setInt(1, student.getId());
            statement.setString(2, student.getName());
            statement.setString(3, student.getDepartment());


            int rowsAffected = statement.executeUpdate();
            System.out.println("Student saved to MySQL: " + student.getName() +
                    " (Rows affected: " + rowsAffected + ")");
        } catch (SQLException e) {
            System.err.println("Failed to save student to MySQL: " + e.getMessage());
            throw new RuntimeException("MySQL save operation failed", e);
        }
    }


}
