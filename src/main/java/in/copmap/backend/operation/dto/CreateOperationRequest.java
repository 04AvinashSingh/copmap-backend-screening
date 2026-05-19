package in.copmap.backend.operation.dto;

import in.copmap.backend.operation.OperationType;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CreateOperationRequest {
    private OperationType type;
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    // Subtype specific fields (using a flat structure for simplicity in the request, or we could use polymorphic deserialization)
    private String patrolRoute;
    private String beatArea;
    private String patrolMode;
    
    private String eventName;
    private Integer expectedCrowd;
    private String sensitivityLevel;

    private String checkpointLocation;
    private String vehicleCheckType;
}
