package TaskManager.Repository;

import TaskManager.Model.SubTaskModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubTaskRepository extends JpaRepository<SubTaskModel, Integer> {


    Page<SubTaskModel> findByTask_TaskId(Integer taskId, Pageable pageable);
}
