package com.DoD.definitionOfDone.API;

import com.DoD.definitionOfDone.models.DTO.SentenceChosenDTO;
import com.DoD.definitionOfDone.models.SentenceChosen;
import com.DoD.definitionOfDone.services.SentenceChosenService;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/sentences-chosen")
@RequiredArgsConstructor
public class SentenceChosenController {

    private final SentenceChosenService sentenceChosenService;

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/getAllByProjectId/{projectId}")
    public ResponseEntity<List<SentenceChosenDTO>> getAllSentenceChosenByProjectId(@PathVariable Long projectId) {
        if (projectId != null) {
            log.info("Controller: Getting all sentence chosen for project with id {}", projectId);
            return ResponseEntity.status(HttpStatus.OK).body(sentenceChosenService.findAllByProjectId(projectId));
        } else {
            log.info("Controller: No id project provided - Getting all sentence chosen");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/getById/{idSentenceChosen}")
    public ResponseEntity<SentenceChosenDTO> getSentenceChosen(@PathVariable Long idSentenceChosen){
        if (idSentenceChosen != null){
            log.info("Controller: Getting sentence chosen for id: " + idSentenceChosen);
            return ResponseEntity.status(HttpStatus.OK).body(sentenceChosenService.findSentenceChosenById(idSentenceChosen));
        } else {
            log.error("Controller: No id sentence chosen provided - Getting sentence chosen for id: " + idSentenceChosen);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/add")
    public ResponseEntity<SentenceChosenDTO> createSentenceChosen(@RequestBody SentenceChosen sentenceChosen) throws JsonProcessingException {
        log.info("Controller: Creating sentence chosen");
        return ResponseEntity.status(HttpStatus.CREATED).body(sentenceChosenService.createSentenceChosen(sentenceChosen));
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/addWithoutTemplate")
    public ResponseEntity<SentenceChosenDTO> createSentenceChosenWithoutTemplate(@RequestBody SentenceChosen sentenceChosen) throws JsonProcessingException {
        log.info("Controller: Creating sentence chosen without template");
        return ResponseEntity.status(HttpStatus.CREATED).body(sentenceChosenService.createSentenceChosenWithoutTemplate(sentenceChosen));
    }

    @PreAuthorize("hasRole('USER')")
    @PutMapping("/update")
    public ResponseEntity<SentenceChosenDTO> updateSentenceChosen(@RequestBody SentenceChosen sentenceChosen) throws JsonProcessingException {
        log.info("Controller: Updating sentence chosen with id: {}", sentenceChosen.getSentenceChosenId());
        return ResponseEntity.status(HttpStatus.CREATED).body(sentenceChosenService.updateSentenceChosen(sentenceChosen));
    }

    @PreAuthorize("hasRole('USER')")
    @DeleteMapping("/delete/{idSentenceChosen}")
    public ResponseEntity<SentenceChosenDTO> deleteSentenceChosen(@PathVariable Long idSentenceChosen){
        log.info("Controller: Deleting sentence chosen: " + idSentenceChosen);
        return ResponseEntity.status(HttpStatus.OK).body(sentenceChosenService.deleteSentenceChosen(idSentenceChosen));
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/all")
    public ResponseEntity<List<SentenceChosenDTO>> getAllSentencesChosen(){
        log.info("Controller: Getting all sentences chosen");
        return ResponseEntity.status(HttpStatus.OK).body(sentenceChosenService.getAllSentencesChosen());
    }

}
