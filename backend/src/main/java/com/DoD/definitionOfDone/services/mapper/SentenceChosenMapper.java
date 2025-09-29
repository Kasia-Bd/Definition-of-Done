package com.DoD.definitionOfDone.services.mapper;

import com.DoD.definitionOfDone.models.DTO.SentenceChosenDTO;
import com.DoD.definitionOfDone.models.SentenceChosen;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;

@RequiredArgsConstructor
@Service
public class SentenceChosenMapper {

    public SentenceChosenDTO entityToDTO(SentenceChosen sentenceChosen){
        if (sentenceChosen == null) {
            return null;
        }
        if (Objects.equals(sentenceChosen.getSentence(), null)){
            return new SentenceChosenDTO(sentenceChosen.getSentenceChosenId(),
                    sentenceChosen.getContent(),
                    sentenceChosen.getJsonContent(),
                    null);
        }
        return new SentenceChosenDTO(sentenceChosen.getSentenceChosenId(),
                sentenceChosen.getContent(),
                sentenceChosen.getJsonContent(),
                sentenceChosen.getSentence().getSentenceId());
    }

    public SentenceChosen dtoToEntity(SentenceChosenDTO sentenceChosenDTO){
        if (sentenceChosenDTO == null) {
            return null;
        }
        return new SentenceChosen(sentenceChosenDTO.getSentenceChosenId(),
                sentenceChosenDTO.getContent(),
                null,
                sentenceChosenDTO.getJsonContent(),
                null);
    }
}
