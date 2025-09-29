package com.DoD.definitionOfDone.models.DTO;

import com.DoD.definitionOfDone.models.User;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class ActiveProjectDTO {

    private Long activeProjectId;
    private String activeProjectName;

}
