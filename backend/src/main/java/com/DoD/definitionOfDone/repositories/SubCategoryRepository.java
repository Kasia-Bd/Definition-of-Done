package com.DoD.definitionOfDone.repositories;

import com.DoD.definitionOfDone.models.Sentence;
import com.DoD.definitionOfDone.models.SubCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubCategoryRepository extends JpaRepository<SubCategory, Long> {

    @Query("SELECT sc FROM SubCategory sc WHERE sc.category.categoryName = :categoryName")
    List<SubCategory> getSubCategoriesByCategory(@Param("categoryName") String categoryName);

    @Query("SELECT sc FROM SubCategory sc WHERE sc.subCategoryName = :subCategoryName")
    Optional<SubCategory> findBySubCategoryName(@Param("subCategoryName") String subCategoryName);

    @Query("SELECT sc FROM SubCategory sc WHERE sc.category.categoryName = :categoryName " +
            "AND sc.subCategoryName LIKE %:subCategoryName%")
    List<SubCategory> findLikeSubCategoryName(@Param("categoryName") String categoryName,
                                                @Param("subCategoryName") String subCategoryName);
}
