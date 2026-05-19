package in.copmap.backend.operation;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "bandobast_details")
@Getter
@Setter
public class BandobastDetails extends Operation {
    private String eventName;
    private Integer expectedCrowd;
    private String sensitivityLevel; // e.g., HIGH, MEDIUM, LOW
}
