package in.copmap.backend.identity;

import in.copmap.backend.identity.dto.AuthResponse;
import in.copmap.backend.identity.dto.LoginRequest;
import in.copmap.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.PostConstruct;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository repository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getBadgeNumber(),
                        request.getPassword()
                )
        );
        var user = repository.findByBadgeNumber(request.getBadgeNumber()).orElseThrow();
        var jwtToken = jwtService.generateToken(user);
        
        return ResponseEntity.ok(AuthResponse.builder()
                .token(jwtToken)
                .name(user.getName())
                .role(user.getRole().name())
                .stationId(user.getStationId())
                .build());
    }

    // A temporary method to seed some mock data for the screening task
    @PostConstruct
    public void seedUsers() {
        if (repository.count() == 0) {
            repository.save(User.builder()
                    .badgeNumber("OFFICER_1")
                    .name("Ramesh Kumar")
                    .passwordHash(passwordEncoder.encode("password"))
                    .role(Role.ROLE_OFFICER)
                    .stationId(101L)
                    .build());
            
            repository.save(User.builder()
                    .badgeNumber("SHO_101")
                    .name("Inspector Sharma")
                    .passwordHash(passwordEncoder.encode("password"))
                    .role(Role.ROLE_STATION_OFFICER)
                    .stationId(101L)
                    .build());

            repository.save(User.builder()
                    .badgeNumber("ACP_NORTH")
                    .name("ACP Verma")
                    .passwordHash(passwordEncoder.encode("password"))
                    .role(Role.ROLE_SUPERVISOR)
                    .stationId(null) // Supervisors oversee multiple stations
                    .build());
        }
    }
}
