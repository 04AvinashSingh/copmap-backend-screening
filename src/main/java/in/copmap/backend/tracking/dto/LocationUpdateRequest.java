package in.copmap.backend.tracking.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LocationUpdateRequest {
    private Long assignmentId;
    private Double latitude;
    private Double longitude;
    private LocalDateTime timestamp;
}
