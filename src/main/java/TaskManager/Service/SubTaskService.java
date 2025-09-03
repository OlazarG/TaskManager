package TaskManager.Service;


import TaskManager.Dto.SubTaskRequest;
import TaskManager.Dto.SubTaskResponse;
import TaskManager.Dto.TaskResponse;
import TaskManager.Mapper.SubTaskMapper;
import TaskManager.Model.SubTaskModel;
import TaskManager.Model.TaskModel;
import TaskManager.Repository.SubTaskRepository;
import TaskManager.Repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubTaskService {

    private final SubTaskRepository subTaskRepository;
    private final TaskRepository taskRepository;
    private final SubTaskMapper subTaskMapper;



    // Crear sub tareas para una tarea por id ------->

    public void createSubTask(Integer taskId, SubTaskRequest stRequest) throws BadRequestException {

        TaskModel taskExisting = taskRepository.findById(taskId)
                .orElseThrow(() -> new NoSuchElementException("No se encontro el id  ingresado"));

        if (stRequest.getSubTaskName().isEmpty()){
            throw new BadRequestException("El campo sub_task_name no debe estar vacio");
        }

        subTaskRepository.save( SubTaskModel.builder()
                .subTaskName(stRequest.getSubTaskName())
                .task(taskExisting)
                .build());
    }

    // Crear sub tareas para una tarea por id ------->


    // traer todas las sub tareas de una tarea por id ------->

    public Page<SubTaskResponse> getAllSubTasks(Integer taskId, Pageable pageable) throws NoSuchElementException {

        TaskModel taskExisting = taskRepository.findById(taskId)
                .orElseThrow(() -> new NoSuchElementException("No se encontro el id  ingresado"));

        Page<SubTaskModel> subTasksPage = subTaskRepository.findByTask_TaskId(taskId, pageable);


        return subTasksPage.map(subTaskMapper::mapToSingleSubTaskResponse);
    }

    // traer todas las sub tareas de una tarea por id------->


    // traer  sub tarea por id ------->

    public SubTaskResponse getSubTaskById(Integer taskId,Integer subTaskId) throws NoSuchElementException {

        TaskModel taskExisting = taskRepository.findById(taskId)
                .orElseThrow(() -> new NoSuchElementException("No se encontro el id de la tarea ingresada"));


        SubTaskModel subtarea = taskExisting.getSubTasks().stream()
                .filter(sub -> sub.getSubTaskId().equals(subTaskId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException(
                        "SubTarea con el id especificado no encontrado "));

        return SubTaskResponse.builder()
                .subTaskId(subtarea.getSubTaskId())
                .subTaskName(subtarea.getSubTaskName())
                .build();

    }

    // traer sub tarea por id------->




    // actualizar  sub tarea por id ------->

    public SubTaskResponse updateSubTaskById(Integer taskId,Integer subTaskId, String subTaskRequest) throws NoSuchElementException {

        TaskModel taskExisting = taskRepository.findById(taskId)
                .orElseThrow(() -> new NoSuchElementException("No se encontro el id de la tarea ingresada"));


        SubTaskModel subtarea = taskExisting.getSubTasks().stream()
                .filter(sub -> sub.getSubTaskId().equals(subTaskId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException(
                        "SubTarea con el id especificado no encontrado "));

        subtarea.setSubTaskName(subTaskRequest);

        subTaskRepository.save(subtarea);

         return SubTaskResponse.builder()
                .subTaskId(subtarea.getSubTaskId())
                .subTaskName(subtarea.getSubTaskName())
                .build();

    }

    // actualizar sub tarea por id------->


    // eliminar  sub tarea por id ------->

    public void deleteSubTaskById(Integer taskId,Integer subTaskId) throws NoSuchElementException {

        TaskModel taskExisting = taskRepository.findById(taskId)
                .orElseThrow(() -> new NoSuchElementException("No se encontro el id de la tarea ingresada"));


        SubTaskModel subtarea = taskExisting.getSubTasks().stream()
                .filter(sub -> sub.getSubTaskId().equals(subTaskId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException(
                        "SubTarea con el id especificado no encontrado "));


        taskExisting.getSubTasks().remove(subtarea);

        taskRepository.save(taskExisting);

    }

    // eliminar sub tarea por id------->

}
