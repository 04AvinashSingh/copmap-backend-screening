package in.copmap.backend.assignment;

import in.copmap.backend.assignment.dto.AssignOfficerRequest;
import in.copmap.backend.identity.User;
import in.copmap.backend.operation.Operation;
import in.copmap.backend.operation.OperationRepository;
import in.copmap.backend.operation.OperationStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.copmap.backend.audit.Auditable;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final OperationRepository operationRepository;

    @Transactional
    @Auditable(actionType = "ASSIGN", entityType = "ASSIGNMENT")
    public Assignment assignOfficer(AssignOfficerRequest request, User currentUser) {
        Operation operation = operationRepository.findById(request.getOperationId())
                .orElseThrow(() -> new RuntimeException("Operation not found"));
                
        // Validation: Only STATION_OFFICER can assign, and only for their station
        if (!currentUser.getRole().name().equals("ROLE_STATION_OFFICER") || !operation.getStationId().equals(currentUser.getStationId())) {
            throw new RuntimeException("Unauthorized to assign officers to this operation");
        }
        
        // Validation: Operation must not be completed or cancelled
        if (operation.getStatus() == OperationStatus.COMPLETED || operation.getStatus() == OperationStatus.CANCELLED) {
            throw new RuntimeException("Cannot assign officers to a closed operation");
        }

        // Validation: No overlapping active assignments for the officer
        int overlapping = assignmentRepository.countOverlappingActiveAssignments(
                request.getUserId(), 
                AssignmentStatus.ON_DUTY, 
                request.getShiftStart(), 
                request.getShiftEnd()
        );
        
        if (overlapping > 0) {
            throw new RuntimeException("Officer already has an overlapping active assignment");
        }

        Assignment assignment = new Assignment();
        assignment.setOperationId(request.getOperationId());
        assignment.setUserId(request.getUserId());
        assignment.setAssignedArea(request.getAssignedArea());
        assignment.setShiftStart(request.getShiftStart());
        assignment.setShiftEnd(request.getShiftEnd());
        assignment.setStatus(AssignmentStatus.PENDING); // They need to "start shift" to become ON_DUTY

        // If operation was just PLANNED, move it to ASSIGNED
        if (operation.getStatus() == OperationStatus.PLANNED) {
            operation.setStatus(OperationStatus.ASSIGNED);
            operationRepository.save(operation);
        }

        return assignmentRepository.save(assignment);
    }
    
    @Transactional
    public Assignment startShift(Long assignmentId, User currentUser) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));
                
        // Constraint: Officer cannot join an unassigned operation
        if (!assignment.getUserId().equals(currentUser.getId())) {
            throw new RuntimeException("Unauthorized: You can only start your own assignments");
        }
        
        assignment.setStatus(AssignmentStatus.ON_DUTY);
        assignment.setReportingTime(LocalDateTime.now());
        
        // Update operation to ACTIVE if not already
        Operation operation = operationRepository.findById(assignment.getOperationId()).orElseThrow();
        if (operation.getStatus() == OperationStatus.ASSIGNED || operation.getStatus() == OperationStatus.PLANNED) {
            operation.setStatus(OperationStatus.ACTIVE);
            operationRepository.save(operation);
        }
        
        return assignmentRepository.save(assignment);
    }

    public List<Assignment> getAssignmentsForOperation(Long operationId) {
        return assignmentRepository.findByOperationId(operationId);
    }
}
