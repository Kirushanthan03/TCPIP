import modelDto.Student;

import java.sql.SQLException;


public interface DatabaseStrategy {
    void save(Student student) throws SQLException;
}
