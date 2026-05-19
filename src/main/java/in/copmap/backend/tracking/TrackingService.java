package in.copmap.backend.tracking;

import in.copmap.backend.assignment.Assignment;
import in.copmap.backend.assignment.AssignmentRepository;
import in.copmap.backend.assignment.AssignmentStatus;
import in.copmap.backend.identity.User;
import in.copmap.backend.operation.Operation;
import in.copmap.backend.operation.OperationRepository;
import in.copmap.backend.tracking.LocationLog;
import in.copmap.backend.tracking.LocationLogRepository;
import in.copmap.backend.tracking.dto.LocationUpdateRequest;
import in.copmap.backend.tracking.events.LocationReceivedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrackingService {

    private final AssignmentRepository assignmentRepository;
    private final OperationRepository operationRepository;
    private final LocationLogRepository locationLogRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void processLocationUpdate(LocationUpdateRequest request, User currentUser) {
        // Validate timestamp (reject stale packets older than 5 minutes)
        if (request.getTimestamp().isBefore(LocalDateTime.now().minusMinutes(5))) {
            log.warn("Rejected stale location packet for assignment: {}", request.getAssignmentId());
            return;
        }

        Assignment assignment = assignmentRepository.findById(request.getAssignmentId())
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        // Only the assigned officer can send their location
        if (!assignment.getUserId().equals(currentUser.getId())) {
            throw new RuntimeException("Unauthorized: Cannot send location for another assignment");
        }
        
        if (assignment.getStatus() != AssignmentStatus.ON_DUTY) {
            throw new RuntimeException("Cannot send location: Assignment is not active");
        }

        Operation operation = operationRepository.findById(assignment.getOperationId()).orElseThrow();

        // 1. Persist Location to DB (Simulated TSDB/Postgres partitioning in prod)
        LocationLog locationLog = new LocationLog();
        locationLog.setAssignmentId(assignment.getId());
        locationLog.setLatitude(request.getLatitude());
        locationLog.setLongitude(request.getLongitude());
        locationLog.setTimestamp(request.getTimestamp());
        locationLogRepository.save(locationLog);

        // 2. Publish Internal Application Event
        // Decoupling ingestion from broadcasting/redis caching/geo-fencing
        LocationReceivedEvent event = new LocationReceivedEvent(
                operation.getId(),
                assignment.getId(),
                currentUser.getId(),
                operation.getStationId(),
                request.getLatitude(),
                request.getLongitude(),
                request.getTimestamp()
        );
        eventPublisher.publishEvent(event);
    }
}
