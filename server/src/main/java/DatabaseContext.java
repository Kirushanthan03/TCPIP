

import modelDto.Student;

import java.sql.SQLException;


public class DatabaseContext {
    private DatabaseStrategy strategy;

    public void setStrategy(DatabaseStrategy strategy) {
        this.strategy = strategy;
    }

    public void saveStudent(Student student) throws SQLException {
        if (strategy == null) {
            throw new IllegalStateException("Database strategy not set");
        }
        strategy.save(student);
    }
}
