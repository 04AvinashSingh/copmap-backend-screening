package in.copmap.backend.audit;

import in.copmap.backend.identity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAspect {

    private final AuditLogRepository auditLogRepository;

    @AfterReturning(pointcut = "@annotation(auditable)", returning = "result")
    public void logAudit(JoinPoint joinPoint, Auditable auditable, Object result) {
        try {
            Long actorId = null;
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof User user) {
                actorId = user.getId();
            }

            Long entityId = extractId(result);

            AuditLog logEntry = new AuditLog();
            logEntry.setActorId(actorId != null ? actorId : 0L); // 0L for system
            logEntry.setActionType(auditable.actionType());
            logEntry.setEntityType(auditable.entityType());
            logEntry.setEntityId(entityId != null ? entityId : 0L);
            
            // In a real scenario, we'd serialize old/new states for detailed auditing
            logEntry.setNewValue(result != null ? result.toString() : "Success");
            
            auditLogRepository.save(logEntry);
        } catch (Exception e) {
            log.error("Failed to write audit log for {}.{}", 
                    joinPoint.getSignature().getDeclaringTypeName(), 
                    joinPoint.getSignature().getName(), e);
        }
    }

    private Long extractId(Object entity) {
        if (entity == null) return null;
        try {
            Field idField = entity.getClass().getDeclaredField("id");
            idField.setAccessible(true);
            return (Long) idField.get(entity);
        } catch (Exception e) {
            // Traverse up to base class if using Inheritance
            try {
                Field idField = entity.getClass().getSuperclass().getDeclaredField("id");
                idField.setAccessible(true);
                return (Long) idField.get(entity);
            } catch (Exception ex) {
                return null;
            }
        }
    }
}
