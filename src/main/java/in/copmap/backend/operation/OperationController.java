package in.copmap.backend.operation;

import in.copmap.backend.identity.User;
import in.copmap.backend.operation.dto.CreateOperationRequest;
import in.copmap.backend.reporting.PdfReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/operations")
@RequiredArgsConstructor
public class OperationController {

    private final OperationService operationService;
    private final PdfReportService pdfReportService;

    @PostMapping
    public ResponseEntity<Operation> createOperation(
            @RequestBody CreateOperationRequest request,
            @AuthenticationPrincipal User currentUser) {
            
        // Check authorization: Only STATION_OFFICER can create operations for their station
        if (!currentUser.getRole().name().equals("ROLE_STATION_OFFICER")) {
            return ResponseEntity.status(403).build();
        }

        Operation created = operationService.createOperation(request, currentUser);
        return ResponseEntity.ok(created);
    }

    @GetMapping
    public ResponseEntity<List<Operation>> getOperations(@AuthenticationPrincipal User currentUser) {
        // STATION_OFFICER sees operations for their station
        // SUPERVISOR could potentially see all, but for now we filter by station if available, or return all for supervisor
        if (currentUser.getRole().name().equals("ROLE_SUPERVISOR")) {
            // Mock: Supervisor sees all for now, or we'd filter by district/zone
            return ResponseEntity.ok(operationService.getOperationsForStation(null)); // Need to adjust for supervisor view
        }
        
        List<Operation> ops = operationService.getOperationsForStation(currentUser.getStationId());
        return ResponseEntity.ok(ops);
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<Operation> updateStatus(
            @PathVariable Long id,
            @RequestParam OperationStatus status,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(operationService.updateStatus(id, status, currentUser));
    }

    @GetMapping("/{id}/report")
    public ResponseEntity<byte[]> getOperationReport(@PathVariable Long id) {
        try {
            byte[] pdf = pdfReportService.generateOperationReport(id);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=operation_report_" + id + ".pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdf);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
