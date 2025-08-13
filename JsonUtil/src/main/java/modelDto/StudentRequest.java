package modelDto;

import lombok.Data;

@Data
public class StudentRequest {
    private Student student;
    private String strategy;
}
