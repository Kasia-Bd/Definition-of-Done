package com.DoD.definitionOfDone.services;

import com.DoD.definitionOfDone.models.DTO.SentenceDTO;
import com.DoD.definitionOfDone.models.Sentence;
import com.DoD.definitionOfDone.repositories.SentenceRepository;
import com.DoD.definitionOfDone.services.mapper.SentenceMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.DoD.definitionOfDone.GlobalExceptionHandler;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SentenceService {

    private final SentenceRepository sentenceRepository;
    private final SentenceMapper sentenceMapper;

    public SentenceDTO findSentenceById(Long sentenceId){
        log.info("Service: Getting sentence entry: {}", sentenceId);

        return sentenceRepository
                .findById(sentenceId)
                .map(sentence -> sentenceMapper.entityToDTO(sentence))
                .orElseThrow(() ->
                new EntityNotFoundException("Sentence entity not found with id " + sentenceId));
    }

    @Transactional
    public SentenceDTO createSentence(Sentence sentence){
        try {
            log.info("Service: Creating new Sentence entry: {} {}", sentence.getSentenceId());
            Sentence savedSentence = sentenceRepository.save(sentence);
            return sentenceMapper.entityToDTO(savedSentence);
        } catch (Exception e) {
            log.error("Service: Error creating new Sentence entry: {} ", sentence.getSentenceId());
            throw e;
        }
    }

    @Transactional
    public SentenceDTO deleteSentence(Long sentenceId){
        sentenceRepository.deleteById(sentenceId);
        log.info("Service: Deleting Sentence entry: {}", sentenceId);
        return new SentenceDTO(sentenceId, null, null);
    }

    public List<SentenceDTO> getAllSentences(){
        log.info("Service: Retrieving all sentences");
        try {
            List<Sentence> allSentences = sentenceRepository.findAll();
            List<SentenceDTO> allSentencesDto = new ArrayList<>();
            for (int i = 0; i < allSentences.size(); i++){
                SentenceDTO sentenceDto = sentenceMapper.entityToDTO(allSentences.get(i));
                allSentencesDto.add(sentenceDto);
            }
            return allSentencesDto;

        } catch (Exception e) {
            log.error("Failed to retrieve sentences", e);
            throw e;
        }
    }

    public List<SentenceDTO> getSentencesBySubCategory(String subCategoryName){
        log.info("Service: Get sentences for subCategory: {}", subCategoryName);
        List<Sentence> sentencesFromSubCategory = sentenceRepository.getSentencesBySubCategory(subCategoryName);
        List<SentenceDTO> sentencesFromSubCategoryDto = new ArrayList<>();
        for (int i = 0; i < sentencesFromSubCategory.size(); i++){
            SentenceDTO sentenceDto = sentenceMapper.entityToDTO(sentencesFromSubCategory.get(i));
            sentencesFromSubCategoryDto.add(sentenceDto);
        }
        return sentencesFromSubCategoryDto;
    }

}
