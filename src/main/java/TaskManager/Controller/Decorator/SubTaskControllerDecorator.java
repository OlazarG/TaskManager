package TaskManager.Controller.Decorator;

import TaskManager.Controller.SubTaskController;
import TaskManager.Dto.SubTaskRequest;
import TaskManager.Dto.SubTaskResponse;
import TaskManager.Service.SubTaskService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/task/")
@RequiredArgsConstructor
public class SubTaskControllerDecorator implements SubTaskController {


    private final SubTaskService subTaskService;

    @Operation(summary = "Crea una nueva sub lista de tareas", description = "Ingrese el id de la tarea y las sub lista de tareas que desea agregar")
    @PostMapping("/{id}/subtasks")
    @ResponseStatus(HttpStatus.CREATED)
    public void createSubTask(@PathVariable("id") Integer taskId, @RequestBody SubTaskRequest subTaskRequest) throws BadRequestException {
        subTaskService.createSubTask(taskId,subTaskRequest);
    }

    @Operation(summary = "Obtener sub lista de tareas atravez del id de una tarea", description = "Ingrese el id de la tarea")
    @GetMapping("/{id}/subtasks")
    @ResponseStatus(HttpStatus.OK)
    public Page<SubTaskResponse> getAllSubTasks(@PathVariable("id") Integer taskId, Pageable pageable){
        return subTaskService.getAllSubTasks(taskId,pageable);
    }


    @Operation(summary = "Obtener una sub tarea atravez de su id", description = "Ingrese el id de la sub tarea ")
    @GetMapping("/{taskId}/subtasks/{subTaskId}")
    @ResponseStatus(HttpStatus.OK)
    public SubTaskResponse getSubTaskById(@PathVariable("taskId") Integer taskId, @PathVariable("subTaskId") Integer subTaskId){
        return subTaskService.getSubTaskById(taskId,subTaskId);
    }



    @Operation(summary = "Moficicar una sub tarea atravez de su id", description = "Ingrese el id de la sub tarea que desea modificar ")
    @PutMapping("/{taskId}/subtasks/{subTaskId}")
    @ResponseStatus(HttpStatus.OK)
    public SubTaskResponse updateSubTaskById(@PathVariable("taskId") Integer taskId, @PathVariable("subTaskId") Integer subTaskId,@RequestParam String subTaskName){
        return subTaskService.updateSubTaskById(taskId,subTaskId,subTaskName);
    }

    @Operation(summary = "Eliminar una sub tarea atravez de su id", description = "Ingrese el id de la sub tarea que desea eliminar ")
    @DeleteMapping("/{taskId}/subtasks/{subTaskId}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteSubTaskById(@PathVariable("taskId") Integer taskId, @PathVariable("subTaskId") Integer subTaskId){
         subTaskService.deleteSubTaskById(taskId,subTaskId);
    }

}
