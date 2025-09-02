package TaskManager.Repository;

import TaskManager.Model.TaskModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<TaskModel,Integer> {

}
