package TaskManager.Mapper;

import TaskManager.Dto.SubTaskResponse;
import TaskManager.Model.SubTaskModel;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SubTaskMapper {


    public List<SubTaskResponse> mapToSubTaskResponse(List<SubTaskModel> subTasks) {
        return subTasks.stream().map(this::mapToResponseFromRequestST).toList();
    }

    public SubTaskResponse mapToResponseFromRequestST(SubTaskModel subTaskModel) {
        return SubTaskResponse.builder( )
                .subTaskId(subTaskModel.getSubTaskId())
                .subTaskName(subTaskModel.getSubTaskName())
                .build();
    }

    public SubTaskResponse mapToSingleSubTaskResponse(SubTaskModel subTaskModel) {
        return SubTaskResponse.builder( )
                .subTaskId(subTaskModel.getSubTaskId())
                .subTaskName(subTaskModel.getSubTaskName())
                .build();
    }
}
