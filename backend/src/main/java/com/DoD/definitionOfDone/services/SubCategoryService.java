package com.DoD.definitionOfDone.services;

import com.DoD.definitionOfDone.models.Category;
import com.DoD.definitionOfDone.models.DTO.SubCategoryDTO;
import com.DoD.definitionOfDone.models.Sentence;
import com.DoD.definitionOfDone.models.SubCategory;
import com.DoD.definitionOfDone.repositories.SubCategoryRepository;
import com.DoD.definitionOfDone.services.mapper.SubCategoryMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubCategoryService {

    private final SubCategoryRepository subCategoryRepository;

    private final SubCategoryMapper subCategoryMapper;

    public List<SubCategoryDTO> getSubcategoriesForCategory(String categoryName){
        log.info("Service: Get subcategories by category: {}", categoryName);
        List<SubCategory> subcategoriesForCategory = subCategoryRepository.getSubCategoriesByCategory(categoryName);
        List<SubCategoryDTO> subcategoriesForCategoryDto = new ArrayList<>();
        for (int i = 0; i < subcategoriesForCategory.size(); i++){
            SubCategoryDTO scDto = subCategoryMapper.entityToDTO(subcategoriesForCategory.get(i));
            subcategoriesForCategoryDto.add(scDto);
        }
        return subcategoriesForCategoryDto;
    }

    @Transactional
    public SubCategoryDTO createSubCategory(SubCategory subCategory){
        try {
            log.info("Service: Creating new Category entry: {} {}",
                    subCategory.getSubCategoryId(), subCategory.getSubCategoryName());
            SubCategory subCategoryNew = subCategoryRepository.save(subCategory);
            return subCategoryMapper.entityToDTO(subCategoryNew);
        } catch (Exception e){
            log.error("Service: Error creating new Category entry: {} {}",
                    subCategory.getSubCategoryId(), subCategory.getSubCategoryName());
            throw e;
        }
    }

    public SubCategoryDTO findSubCategoryById(Long subCategoryId){
        log.info("Service: Getting subcategory entry by id: {}", subCategoryId);
        return subCategoryRepository
                .findById(subCategoryId)
                .map(subcategory -> subCategoryMapper.entityToDTO(subcategory))
                .orElseThrow(
                () -> new EntityNotFoundException("SubCategory entity not found with id " + subCategoryId));
    }

    public SubCategoryDTO findSubCategoryByName(String subCategoryName){
        try {
            log.info("Service: Getting subcategory entry by name: {}", subCategoryName);
            return subCategoryRepository
                    .findBySubCategoryName(subCategoryName)
                    .map(subcategory -> subCategoryMapper.entityToDTO(subcategory))
                    .orElseThrow(
                            () -> new EntityNotFoundException("SubCategory entity not found with name " + subCategoryName));
        } catch (EntityNotFoundException e){
            log.error("Service: Failed to find subcategory with name: {}", subCategoryName);
            throw e;
        }
    }

    public List<SubCategoryDTO> findLikeBySubCategoryName(String categoryName, String subCategoryName){
        try {
            log.info("Service: Getting subcategory entry by name: {}", subCategoryName);
            List<SubCategory> subcategories = subCategoryRepository.findLikeSubCategoryName(categoryName, subCategoryName);

            if (subcategories.isEmpty()){
                return this.getSubcategoriesForCategory(categoryName);
            }

            return subcategories.stream()
                    .map(subcategory -> subCategoryMapper.entityToDTO(subcategory))
                    .collect(Collectors.toList());

        } catch (EntityNotFoundException e){
            log.error("Service: Failed to find subcategory with name: {}", subCategoryName);
            throw e;
        }
    }


    @Transactional
    public SubCategoryDTO deleteSubCategory(Long subCategoryId){
        try {
            subCategoryRepository.deleteById(subCategoryId);
            log.info("Service: Deleting SubCategory entry: {}", subCategoryId);
            return new SubCategoryDTO(subCategoryId, null);
        } catch (Exception e){
            log.error("Failed to delete sub category", e);
            throw e;
        }
    }

}
