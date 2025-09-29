package com.DoD.definitionOfDone.services;

import com.DoD.definitionOfDone.models.ActiveProject;
import com.DoD.definitionOfDone.models.DTO.ActiveProjectDTO;
import com.DoD.definitionOfDone.models.Sentence;
import com.DoD.definitionOfDone.models.SentenceChosen;
import com.DoD.definitionOfDone.models.User;
import com.DoD.definitionOfDone.repositories.ActiveProjectRepository;
import com.DoD.definitionOfDone.repositories.SentenceChosenRepository;
import com.DoD.definitionOfDone.repositories.UserRepository;
import com.DoD.definitionOfDone.services.mapper.ActiveProjectMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@AllArgsConstructor
public class ActiveProjectService {

    private final ActiveProjectRepository activeProjectRepository;

    private final ActiveProjectMapper activeProjectMapper;
    private final SentenceChosenRepository sentenceChosenRepository;
    private final UserRepository userRepository;

    public List<ActiveProjectDTO> getAllProjectsForAUser(Long userId){
        log.info("Service: Get all projects for the user " + userId);

        return activeProjectRepository.getAllProjectsByIdUser(userId)
                .stream()
                .map(activeProject -> activeProjectMapper.entityToDTO(activeProject))
                .collect(Collectors.toList());
    }

    public ActiveProjectDTO findActiveProjectById(Long activeProjectId){
        log.info("Service: Getting active project entry by id: {}", activeProjectId);
        return activeProjectRepository
                .findById(activeProjectId)
                .map(activeProject -> activeProjectMapper.entityToDTO(activeProject))
                .orElseThrow(() ->
                        new EntityNotFoundException("Active project entity not found with id " + activeProjectId));
    }

    public ActiveProjectDTO findActiveProjectByNameAndUser(String activeProjectName, Long userId){
        try {
            log.info("Service: Getting active project entry by name: {}", activeProjectName);
            return activeProjectRepository
                    .findByNameAndUserId(activeProjectName, userId)
                    .map(activeProject -> activeProjectMapper.entityToDTO(activeProject))
                    .orElse(null);
        } catch (EntityNotFoundException e){
            log.error("Service: Failed to find active project with name: {}", activeProjectName);
            throw e;
        }
    }

    public ActiveProjectDTO findActiveProjectByName(String activeProjectName){
        try {
            log.info("Service: Getting active project entry by name: {}", activeProjectName);
            return activeProjectRepository
                    .findByActiveProjectName(activeProjectName)
                    .map(activeProject -> activeProjectMapper.entityToDTO(activeProject))
                    .orElse(null);
        } catch (EntityNotFoundException e){
            log.error("Service: Failed to find active project with name: {}", activeProjectName);
            throw e;
        }
    }

    @Transactional
    public ActiveProjectDTO createActiveProject(ActiveProject activeProject, Integer userId){
        try {
            log.info("Service: Creating new active project entry: {}",
                    activeProject.getActiveProjectName());

            User user = userRepository.findById(Integer.toUnsignedLong(userId)).orElse(null);
            if (user == null) {
                log.warn("Service: User not found with ID: {}", userId);
                throw new EntityNotFoundException("User not found with ID: " + userId);
            }

            activeProject.setUser(user);
            ActiveProject activeProjectNew = activeProjectRepository.save(activeProject);
            return activeProjectMapper.entityToDTO(activeProjectNew);
        } catch (Exception e){
            log.error("Service: Error creating new Active Project entry: {}",
                    activeProject.getActiveProjectName());
            throw e;
        }
    }

    @Transactional
    public ActiveProjectDTO copyActiveProject(Long activeProjectId, String newName){
        try {
            log.info("Service: Copying new active project entry: {}", activeProjectId);
            ActiveProject activeProject = activeProjectRepository.findById(activeProjectId).orElse(null);

            if (activeProject == null) {
                throw new RuntimeException("Active project not found!");
            }

            ActiveProject activeProjectCopied = new ActiveProject();
            activeProjectCopied.setActiveProjectName(newName);
            activeProjectCopied.setUser(activeProject.getUser());

            List<SentenceChosen> copiedSentences = new ArrayList<>();
            for (SentenceChosen sentence: activeProject.getSentencesChosen()){
                SentenceChosen copiedSentence = new SentenceChosen();
                copiedSentence.setSentence(sentence.getSentence());
                copiedSentence.setActiveProject(activeProjectCopied);
                copiedSentence.setJsonContent(sentence.getJsonContent());
                copiedSentence.setContent(sentence.getContent());

                copiedSentences.add(copiedSentence);
                sentenceChosenRepository.save(copiedSentence);
            }

            activeProjectCopied.setSentencesChosen(copiedSentences);

            activeProjectRepository.save(activeProjectCopied);
            return activeProjectMapper.entityToDTO(activeProjectCopied);

        } catch (Exception e){
            log.error("Service: Error copying new Active Project entry: {}", activeProjectId);
            throw e;
        }
    }

    @Transactional
    public ActiveProjectDTO deleteActiveProject(Long activeProjectId){
        try {
            sentenceChosenRepository.deleteAllSentenceChosenByActiveProjectId(activeProjectId);
            activeProjectRepository.deleteById(activeProjectId);

            log.info("Service: Deleting active project entry: {}", activeProjectId);
            return new ActiveProjectDTO(activeProjectId,  null);
        } catch (Exception e){
            log.error("Failed to delete active project ", e);
            throw e;
        }
    }

}