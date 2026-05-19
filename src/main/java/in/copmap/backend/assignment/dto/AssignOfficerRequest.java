package in.copmap.backend.assignment.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AssignOfficerRequest {
    private Long operationId;
    private Long userId;
    private String assignedArea;
    private LocalDateTime shiftStart;
    private LocalDateTime shiftEnd;
}
