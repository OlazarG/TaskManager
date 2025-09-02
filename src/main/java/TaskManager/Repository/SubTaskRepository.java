package TaskManager.Repository;

import TaskManager.Model.SubTaskModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubTaskRepository extends JpaRepository<SubTaskModel, Integer> {
}
