package in.copmap.backend.operation;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "patrol_details")
@Getter
@Setter
public class PatrolDetails extends Operation {
    private String patrolRoute;
    private String beatArea;
    private String patrolMode; // e.g., FOOT, VEHICLE
}
