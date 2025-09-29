package com.DoD.definitionOfDone.API;

import com.DoD.definitionOfDone.models.DTO.SentenceDTO;
import com.DoD.definitionOfDone.models.Sentence;
import com.DoD.definitionOfDone.services.SentenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/sentences")
@RequiredArgsConstructor
public class SentenceController {

    private final SentenceService sentenceService;

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/getById/{idSentence}")
    public ResponseEntity<SentenceDTO> getSentence(@PathVariable Long idSentence){
        if (idSentence != null){
            log.info("Controller: Getting sentence entry: {}", idSentence);
            return ResponseEntity.status(HttpStatus.OK).body(sentenceService.findSentenceById(idSentence));
        } else {
            log.error("Controller: Getting sentence - no id provided");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    @PostMapping("/add")
    public ResponseEntity<SentenceDTO> createSentence(@RequestBody Sentence sentence){
        log.info("Controller: Creating new Sentence entry: {}", sentence.getSentenceId());
        return ResponseEntity.status(HttpStatus.CREATED).body(sentenceService.createSentence(sentence));
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    @DeleteMapping("/delete/{idSentence}")
    public ResponseEntity<SentenceDTO> deleteSentence(@PathVariable Long idSentence){
        log.info("Controller: Deleting Sentence entry: {}", idSentence);
        return ResponseEntity.status(HttpStatus.OK).body(sentenceService.deleteSentence(idSentence));
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/all")
    public ResponseEntity<List<SentenceDTO>> getAllSentences(){
        log.info("Controller: Retrieving all sentences");
        return ResponseEntity.status(HttpStatus.OK).body(sentenceService.getAllSentences());
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/getBySubCategory/{subCategoryName}")
    public List<SentenceDTO> getSentencesBySubCategory(@PathVariable String subCategoryName){
        log.info("Controller: Getting all sentences for a subCategory: {}", subCategoryName);
        return sentenceService.getSentencesBySubCategory(subCategoryName);
    }


}
