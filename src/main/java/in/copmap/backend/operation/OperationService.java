package in.copmap.backend.operation;

import in.copmap.backend.identity.User;
import in.copmap.backend.operation.dto.CreateOperationRequest;
import lombok.RequiredArgsConstructor;
import in.copmap.backend.audit.Auditable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OperationService {

    private final OperationRepository operationRepository;

    @Transactional
    @Auditable(actionType = "CREATE", entityType = "OPERATION")
    public Operation createOperation(CreateOperationRequest request, User currentUser) {
        Operation operation = switch (request.getType()) {
            case PATROL -> {
                PatrolDetails p = new PatrolDetails();
                p.setPatrolRoute(request.getPatrolRoute());
                p.setBeatArea(request.getBeatArea());
                p.setPatrolMode(request.getPatrolMode());
                yield p;
            }
            case BANDOBAST -> {
                BandobastDetails b = new BandobastDetails();
                b.setEventName(request.getEventName());
                b.setExpectedCrowd(request.getExpectedCrowd());
                b.setSensitivityLevel(request.getSensitivityLevel());
                yield b;
            }
            case NAKABANDI -> {
                NakabandiDetails n = new NakabandiDetails();
                n.setCheckpointLocation(request.getCheckpointLocation());
                n.setVehicleCheckType(request.getVehicleCheckType());
                yield n;
            }
        };

        operation.setType(request.getType());
        operation.setTitle(request.getTitle());
        operation.setDescription(request.getDescription());
        operation.setStartTime(request.getStartTime());
        operation.setEndTime(request.getEndTime());
        operation.setStatus(OperationStatus.PLANNED);
        operation.setCreatedBy(currentUser.getId());
        operation.setStationId(currentUser.getStationId());

        return operationRepository.save(operation);
    }

    public List<Operation> getOperationsForStation(Long stationId) {
        return operationRepository.findByStationId(stationId);
    }
    
    @Transactional
    public Operation updateStatus(Long operationId, OperationStatus newStatus, User currentUser) {
        Operation operation = operationRepository.findById(operationId)
            .orElseThrow(() -> new RuntimeException("Operation not found"));
            
        // Rule: Only Station Officer can close an operation, and they must belong to the same station
        if (newStatus == OperationStatus.COMPLETED || newStatus == OperationStatus.CANCELLED) {
            if (!currentUser.getRole().name().equals("ROLE_STATION_OFFICER") || !operation.getStationId().equals(currentUser.getStationId())) {
                throw new RuntimeException("Unauthorized to close/cancel this operation");
            }
        }
        
        operation.setStatus(newStatus);
        return operationRepository.save(operation);
    }
}
