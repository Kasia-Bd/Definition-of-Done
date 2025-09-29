package com.DoD.definitionOfDone.services.mapper;

import com.DoD.definitionOfDone.models.DTO.SentenceDTO;
import com.DoD.definitionOfDone.models.Sentence;
import com.DoD.definitionOfDone.services.ParserLogic;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@RequiredArgsConstructor
@Service
public class SentenceMapper {

    private final ParserLogic parserLogic;

    public SentenceDTO entityToDTO(Sentence sentence){
        if (sentence == null){
            return null;
        }
        List<ParserLogic.Part> parts = parserLogic.execute(sentence.getContent());
        parts.sort(Comparator.comparing(part -> part.getOpeningIndex()));
        return new SentenceDTO(
                sentence.getSentenceId(),
                sentence.getContent(),
                parts);
    }

    public Sentence dtoToEntity(SentenceDTO sentenceDto){
        if (sentenceDto == null){
            return null;
        }
        return new Sentence(
                sentenceDto.getSentenceId(),
                sentenceDto.getContent(),
                null,
                new ArrayList<>());
    }

}
