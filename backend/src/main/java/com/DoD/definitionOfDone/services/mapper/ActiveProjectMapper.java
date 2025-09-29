package com.DoD.definitionOfDone.services.mapper;

import com.DoD.definitionOfDone.models.ActiveProject;
import com.DoD.definitionOfDone.models.DTO.ActiveProjectDTO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class ActiveProjectMapper {

    public ActiveProjectDTO entityToDTO(ActiveProject activeProject){
        if (activeProject == null){
            return null;
        }
        return new ActiveProjectDTO(activeProject.getActiveProjectId(), activeProject.getActiveProjectName());
    }

    public ActiveProject dtoToEntity(ActiveProjectDTO activeProjectDTO){
        if (activeProjectDTO == null){
            return null;
        }
        return new ActiveProject(activeProjectDTO.getActiveProjectId(),
                activeProjectDTO.getActiveProjectName(),
                new ArrayList<>(),
                null);
    }

}
