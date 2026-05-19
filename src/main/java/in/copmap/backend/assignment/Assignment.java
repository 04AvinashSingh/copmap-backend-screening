package in.copmap.backend.assignment;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "assignments")
@Getter
@Setter
public class Assignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long operationId;

    @Column(nullable = false)
    private Long userId;

    private String assignedArea;

    private LocalDateTime shiftStart;
    
    private LocalDateTime shiftEnd;
    
    private LocalDateTime reportingTime;
    
    private Long relievedBy; // User ID who relieved this officer (for shift handovers)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssignmentStatus status;
}
