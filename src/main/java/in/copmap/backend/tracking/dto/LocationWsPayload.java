package in.copmap.backend.tracking.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class LocationWsPayload {
    private String eventType; // e.g., "LOCATION_UPDATE"
    private Long operationId;
    private Long officerId;
    private Double latitude;
    private Double longitude;
    private LocalDateTime timestamp;
}
