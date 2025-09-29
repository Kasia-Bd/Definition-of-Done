package com.DoD.definitionOfDone.repositories;

import com.DoD.definitionOfDone.models.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    @Query("SELECT c FROM Category c WHERE c.categoryName = :categoryName")
    Optional<Category> findByCategoryName(@Param("categoryName") String categoryName);

    @Query("SELECT c FROM Category c WHERE c.categoryName LIKE %:categoryName%")
    List<Category> findLikeByCategoryName(@Param("categoryName") String categoryName);
}
