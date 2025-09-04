package TaskManager.Repository;

import TaskManager.Model.TaskModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<TaskModel,Integer> {

    /**
     * Find tasks by category with pagination support
     * @param category The category to filter by
     * @param pageable Pagination and sorting parameters
     * @return Page of tasks matching the category
     */
    Page<TaskModel> findByCategoryIgnoreCase(String category, Pageable pageable);

    /**
     * Find tasks by category containing a string (case insensitive)
     * Useful for partial category matching
     * @param category The category to search for
     * @param pageable Pagination and sorting parameters
     * @return Page of tasks containing the category string
     */
    Page<TaskModel> findByCategoryContainingIgnoreCase(String category, Pageable pageable);

}
