package in.copmap.backend.operation;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "nakabandi_details")
@Getter
@Setter
public class NakabandiDetails extends Operation {
    private String checkpointLocation;
    private String vehicleCheckType; // e.g., ALL, RANDOM, SUSPICIOUS
}
