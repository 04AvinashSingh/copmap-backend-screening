package in.copmap.backend.assignment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByOperationId(Long operationId);
    List<Assignment> findByUserIdAndStatus(Long userId, AssignmentStatus status);
    
    @Query("SELECT COUNT(a) FROM Assignment a WHERE a.userId = :userId AND a.status = :status AND " +
           "(a.shiftStart <= :endTime AND a.shiftEnd >= :startTime)")
    int countOverlappingActiveAssignments(
        @Param("userId") Long userId, 
        @Param("status") AssignmentStatus status,
        @Param("startTime") LocalDateTime startTime, 
        @Param("endTime") LocalDateTime endTime
    );
}
