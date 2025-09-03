package TaskManager.Controller.TaskDecorator;


import TaskManager.Controller.TaskController;
import TaskManager.Dto.TaskRequest;
import TaskManager.Dto.TaskResponse;
import TaskManager.Model.TaskModel;
import TaskManager.Service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/task")
@RequiredArgsConstructor
public class TaskControllerDecorator implements TaskController {

    private final TaskService taskService;


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createTask(@RequestBody TaskRequest taskRequest){
        taskService.createTask(taskRequest);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Page<TaskResponse> getAllTasks(Pageable pageable){
        return taskService.getAllTasks(pageable);
    }


    @GetMapping("/:{id}")
    @ResponseStatus(HttpStatus.OK)
    public TaskResponse getTaskById(Integer taskId){
        return taskService.getTaskById(taskId);
    }


    @DeleteMapping("/:{id}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteTaskById(Integer taskId){
        taskService.deleteTaskById(taskId);
    }

}
