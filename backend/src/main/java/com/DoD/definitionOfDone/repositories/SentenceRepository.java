package com.DoD.definitionOfDone.repositories;

import com.DoD.definitionOfDone.models.Sentence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SentenceRepository extends JpaRepository<Sentence, Long>  {

    @Query("SELECT s FROM Sentence s JOIN s.subCategory sc WHERE sc.subCategoryName = :subCategoryName")
    List<Sentence> getSentencesBySubCategory(@Param("subCategoryName") String subCategoryName);

}
