package com.DoD.definitionOfDone.repositories;

import com.DoD.definitionOfDone.models.SentenceChosen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SentenceChosenRepository extends JpaRepository<SentenceChosen, Long> {

    @Query("SELECT s FROM SentenceChosen s WHERE s.activeProject.activeProjectId = :projectId")
    List<SentenceChosen> findAllByProjectId(@Param("projectId") Long projectId);

    @Modifying
    @Query("DELETE FROM SentenceChosen s WHERE s.activeProject.activeProjectId = :activeProjectId")
    void deleteAllSentenceChosenByActiveProjectId(@Param("activeProjectId") Long activeProjectId);
}
