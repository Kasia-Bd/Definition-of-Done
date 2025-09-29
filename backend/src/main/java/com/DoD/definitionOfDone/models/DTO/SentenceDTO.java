package com.DoD.definitionOfDone.models.DTO;

import com.DoD.definitionOfDone.services.ParserLogic;
import jakarta.persistence.Column;
import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;


@AllArgsConstructor
@Getter
public class SentenceDTO {

    private Long sentenceId;

    @Column(length = 500, columnDefinition = "text")
    @Lob
    private String content;

    private List<ParserLogic.Part> parts;

}
