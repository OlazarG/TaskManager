package TaskManager.Controller.Decorator;

import TaskManager.Controller.SubTaskController;
import TaskManager.Dto.PaginatedResponse;
import TaskManager.Dto.SubTaskRequest;
import TaskManager.Dto.SubTaskResponse;
import TaskManager.Service.SubTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/task/")
@RequiredArgsConstructor
public class SubTaskControllerDecorator implements SubTaskController {


    private final SubTaskService subTaskService;

    @Operation(summary = "Crea una nueva sub lista de tareas", description = "Ingrese el id de la tarea y las sub lista de tareas que desea agregar")
    @PostMapping("/{id}/subtasks")
    @ResponseStatus(HttpStatus.CREATED)
    public void createSubTask(@PathVariable("id") Integer taskId, @Valid @RequestBody SubTaskRequest subTaskRequest) {
        subTaskService.createSubTask(taskId,subTaskRequest);
    }

    @Operation(summary = "Obtener sub tareas con paginación avanzada", 
               description = "Soporta parámetros: page, limit, sortBy, order")
    @GetMapping("/{id}/subtasks")
    @ResponseStatus(HttpStatus.OK)
    public PaginatedResponse<SubTaskResponse> getAllSubTasks(
            @PathVariable("id") Integer taskId,
            
            @Parameter(description = "Número de página (base 1)", example = "1")
            @RequestParam(defaultValue = "1") int page,
            
            @Parameter(description = "Cantidad de elementos por página", example = "10")
            @RequestParam(defaultValue = "10") int limit,
            
            @Parameter(description = "Campo para ordenar (id, name)", example = "name")
            @RequestParam(required = false) String sortBy,
            
            @Parameter(description = "Dirección de ordenamiento (asc, desc)", example = "asc")
            @RequestParam(defaultValue = "asc") String order) {
        
        return subTaskService.getAllSubTasks(taskId, page, limit, sortBy, order);
    }

    @Operation(summary = "Obtener sub tareas con paginación básica (compatibilidad)")
    @GetMapping("/{id}/subtasks/basic")
    @ResponseStatus(HttpStatus.OK)
    public Page<SubTaskResponse> getAllSubTasks(@PathVariable("id") Integer taskId, Pageable pageable){
        return subTaskService.getAllSubTasks(taskId, pageable);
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
