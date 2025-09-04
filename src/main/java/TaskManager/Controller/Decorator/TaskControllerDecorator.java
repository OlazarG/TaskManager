package TaskManager.Controller.Decorator;


import TaskManager.Controller.TaskController;
import TaskManager.Dto.PaginatedResponse;
import TaskManager.Dto.TaskRequest;
import TaskManager.Dto.TaskResponse;
import TaskManager.Service.SubTaskService;
import TaskManager.Service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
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
    private final SubTaskService subTaskService;

    @Operation(summary = "Crea una nueva tarea con una sub lista de tareas", description = "Ingrese el nombre de la tarea y si desea la sub lista de tareas")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createTask(@Valid @RequestBody TaskRequest taskRequest) {
        taskService.createTask(taskRequest);
    }

    @Operation(summary = "Trae todas las tareas con paginación avanzada", 
               description = "Soporta parámetros: page, limit, sortBy, order, category")
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public PaginatedResponse<TaskResponse> getAllTasks(
            @Parameter(description = "Número de página (base 1)", example = "1")
            @RequestParam(defaultValue = "1") int page,
            
            @Parameter(description = "Cantidad de elementos por página", example = "10")
            @RequestParam(defaultValue = "10") int limit,
            
            @Parameter(description = "Campo para ordenar (id, name, category)", example = "name")
            @RequestParam(required = false) String sortBy,
            
            @Parameter(description = "Dirección de ordenamiento (asc, desc)", example = "asc")
            @RequestParam(defaultValue = "asc") String order,
            
            @Parameter(description = "Filtrar por categoría", example = "work")
            @RequestParam(required = false) String category) {
        
        return taskService.getAllTasks(page, limit, sortBy, order, category);
    }

    @Operation(summary = "Trae todas las tareas con paginación básica (compatibilidad)")
    @GetMapping("/basic")
    @ResponseStatus(HttpStatus.OK)
    public Page<TaskResponse> getAllTasks(Pageable pageable){
        return taskService.getAllTasks(pageable);
    }


    @Operation(summary = "Ingresando el id de la tarea que desea, se buscara y traera dicha tarea si existe", description = "Ingrese el id de la tarea")
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public TaskResponse getTaskById(@PathVariable("id") Integer taskId){
        return taskService.getTaskById(taskId);
    }

    @Operation(summary = "Elimine una tarea con su sub lista de tareas", description = "Ingrese el id de la tarea que desea eliminar")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteTaskById(@PathVariable("id")Integer taskId){
        taskService.deleteTaskById(taskId);
    }

    @Operation(summary = "Actualice una tarea existente ingresando el id de la misma", description = "Ingrese el id de la tarea y el nuevo nombre que desea darle")
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public TaskResponse updateTaskById(@PathVariable("id") Integer taskId, @RequestParam String taskName){
        return taskService.updateTaskById(taskId,taskName);
    }


}
