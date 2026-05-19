package in.copmap.backend.assignment;

import in.copmap.backend.assignment.dto.AssignOfficerRequest;
import in.copmap.backend.identity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    @PostMapping
    public ResponseEntity<Assignment> assignOfficer(
            @RequestBody AssignOfficerRequest request,
            @AuthenticationPrincipal User currentUser) {
        Assignment assignment = assignmentService.assignOfficer(request, currentUser);
        return ResponseEntity.ok(assignment);
    }

    @PatchMapping("/{id}/start")
    public ResponseEntity<Assignment> startShift(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(assignmentService.startShift(id, currentUser));
    }

    @GetMapping("/operation/{operationId}")
    public ResponseEntity<List<Assignment>> getByOperation(@PathVariable Long operationId) {
        return ResponseEntity.ok(assignmentService.getAssignmentsForOperation(operationId));
    }
}
