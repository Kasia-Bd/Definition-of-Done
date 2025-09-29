package com.DoD.definitionOfDone.models.DTO;

import com.DoD.definitionOfDone.models.ActiveProject;
import com.DoD.definitionOfDone.models.Sentence;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class SentenceChosenDTO {

    private Long sentenceChosenId;

    private String content;

    private String jsonContent;

    private Long sentenceId;

}
