package TaskManager.Exception;

public class EntityNotFoundException extends RuntimeException {
    
    public EntityNotFoundException(String message) {
        super(message);
    }
    
    public EntityNotFoundException(String entityType, Integer id) {
        super(String.format("%s with ID %d not found", entityType, id));
    }
}
