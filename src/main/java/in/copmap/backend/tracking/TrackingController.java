package in.copmap.backend.tracking;

import in.copmap.backend.identity.User;
import in.copmap.backend.tracking.dto.LocationUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tracking")
@RequiredArgsConstructor
public class TrackingController {

    private final TrackingService trackingService;

    @PostMapping("/location")
    public ResponseEntity<Void> updateLocation(
            @RequestBody LocationUpdateRequest request,
            @AuthenticationPrincipal User currentUser) {
            
        trackingService.processLocationUpdate(request, currentUser);
        return ResponseEntity.ok().build();
    }
}
