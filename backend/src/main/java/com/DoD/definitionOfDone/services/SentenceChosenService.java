package com.DoD.definitionOfDone.services;

import com.DoD.definitionOfDone.models.DTO.SentenceChosenDTO;
import com.DoD.definitionOfDone.models.Sentence;
import com.DoD.definitionOfDone.models.SentenceChosen;
import com.DoD.definitionOfDone.repositories.SentenceChosenRepository;
import com.DoD.definitionOfDone.services.mapper.SentenceChosenMapper;
import com.DoD.definitionOfDone.services.mapper.SentenceMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SentenceChosenService {

    private final SentenceChosenRepository sentenceChosenRepository;
    private final ObjectMapper objectMapper;
    private final SentenceChosenMapper sentenceChosenMapper;
    private final SentenceService sentenceService;

    public SentenceChosenDTO findSentenceChosenById(Long sentenceChosenId){
        log.info("Service: Getting sentence chosen by id: {}");

        return sentenceChosenRepository.findById(sentenceChosenId)
                .map(sentenceChosen -> sentenceChosenMapper.entityToDTO(sentenceChosen))
                .orElseThrow(() -> new RuntimeException("Sentence chosen not found"));
    }

    @Transactional
    public List<SentenceChosenDTO> findAllByProjectId(Long projectId){
        try {
            log.info("Service: Getting sentences chosen by projectId: {}", projectId);
            List<SentenceChosen> sentences = sentenceChosenRepository.findAllByProjectId(projectId);
            List<SentenceChosenDTO> sentencesDTO = new ArrayList<>();
            for (int i = 0; i < sentences.size(); i++) {
                SentenceChosen sentenceChosen = sentences.get(i);
                sentencesDTO.add(sentenceChosenMapper.entityToDTO(sentenceChosen));
            }
            return sentencesDTO;
        } catch (Exception e) {
            log.error("Error occurred while fetching sentences for projectId {}: {}", projectId, e.getMessage());
            throw new RuntimeException("Error fetching sentences for the project", e);
        }
    }

    @Transactional
    public SentenceChosenDTO createSentenceChosen(SentenceChosen sentenceChosen) throws JsonProcessingException {
        try {
            SentenceChosen savedSentenceChosen = sentenceChosenRepository.save(sentenceChosen);
            return sentenceChosenMapper.entityToDTO(savedSentenceChosen);
        } catch (Exception e) {
            log.error("Service: Error creating sentence chosen: " + e.getMessage());
            throw e;
        }
    }

    public SentenceChosenDTO createSentenceChosenWithoutTemplate(SentenceChosen sentenceChosen) throws JsonProcessingException {
        try {
            Sentence sentence = new Sentence();
            sentence.setContent(sentenceChosen.getContent());
            sentenceService.createSentence(sentence);

            String text = "[{\"bracketType\":\"C\",\"openingIndex\":0,\"closingIndex\":114," +
                            "\"isOptional\":false,\"partsNested\":[],\"options\":[],\"leftOptions\":[]," +
                            "\"selectedOptions\":[],\"selectedOption\":null,\"inputText\":\"%s\"," +
                            "\"type\":\"core\",\"text\":\"" + sentenceChosen.getContent() + "\",\"included\":true,\"reverted\":true}]";
            sentenceChosen.setSentence(sentence);
            sentenceChosen.setJsonContent(text);
            SentenceChosen savedSentenceChosen = sentenceChosenRepository.save(sentenceChosen);

            return sentenceChosenMapper.entityToDTO(savedSentenceChosen);
        } catch (Exception e) {
            log.error("Service: Error creating sentence chosen without template: " + e.getMessage());
            throw e;
        }
    }

    @Transactional
    public SentenceChosenDTO updateSentenceChosen(SentenceChosen sentenceChosen) throws JsonProcessingException {
        try {
            SentenceChosen updatedSentenceChosen = sentenceChosenRepository.findById(sentenceChosen.getSentenceChosenId())
                    .map(sentenceChosen2 -> {
                        sentenceChosen2.setSentenceChosenId(sentenceChosen.getSentenceChosenId());
                        sentenceChosen2.setSentence(sentenceChosen.getSentence());
                        sentenceChosen2.setContent(sentenceChosen.getContent());
                        sentenceChosen2.setJsonContent(sentenceChosen.getJsonContent());
                        return sentenceChosenRepository.save(sentenceChosen2);
                    }).orElseGet(() -> {
                        return sentenceChosenRepository.save(sentenceChosen);
                    });
            return sentenceChosenMapper.entityToDTO(updatedSentenceChosen);
        } catch (Exception e) {
            log.error("Service: Error updating sentence chosen: " + e.getMessage());
            throw e;
        }
    }

    @Transactional
    public SentenceChosenDTO deleteSentenceChosen(Long sentenceChosenId){
        sentenceChosenRepository.deleteById(sentenceChosenId);
        log.info("Service: Deleting sentence chosen: " + sentenceChosenId);
        return new SentenceChosenDTO(sentenceChosenId, null, null, null);
    }

    // TODO
    @Transactional
    public void deleteAllSentenceChosenByActiveProjectId(Long activeProjectId){
        sentenceChosenRepository.deleteAllSentenceChosenByActiveProjectId(activeProjectId);
        log.info("Service: Deleting all sentence chosen by active project id: " + activeProjectId);
    }

    public List<SentenceChosenDTO> getAllSentencesChosen(){
        log.info("Service: Getting all sentences chosen");
        try {
            return sentenceChosenRepository
                    .findAll()
                    .stream()
                    .map(sentenceChosen -> sentenceChosenMapper.entityToDTO(sentenceChosen))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Service: Error getting all sentences chosen: " + e.getMessage());
            throw e;
        }
    }

}
