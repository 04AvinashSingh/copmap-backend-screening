package in.copmap.backend.tracking.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class LocationReceivedEvent {
    private final Long operationId;
    private final Long assignmentId;
    private final Long officerId;
    private final Long stationId;
    private final Double latitude;
    private final Double longitude;
    private final LocalDateTime timestamp;
}
