package com.DoD.definitionOfDone.services;

import com.DoD.definitionOfDone.models.Category;
import com.DoD.definitionOfDone.models.DTO.CategoryDTO;
import com.DoD.definitionOfDone.models.DTO.SubCategoryDTO;
import com.DoD.definitionOfDone.repositories.CategoryRepository;
import com.DoD.definitionOfDone.services.mapper.CategoryMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    private final CategoryMapper categoryMapper;

    private final SubCategoryService subCategoryService;

    public List<CategoryDTO> getAllCategories(){
        log.info("Service: Retrieving all categories");
        try {
            List<Category> allCategories = categoryRepository.findAll();
            List<CategoryDTO> allCategoriesDto = new ArrayList<>();
            for (int i = 0; i < allCategories.size(); i++){
                CategoryDTO cDto = categoryMapper.entityToDTO(allCategories.get(i));
                cDto.setSubcategories(subCategoryService.getSubcategoriesForCategory(cDto.getCategoryName()));
                allCategoriesDto.add(cDto);
            }
            return allCategoriesDto;

        } catch (Exception e) {
            log.error("Failed to retrieve categories", e);
            throw e;
        }
    }

    public CategoryDTO findCategoryById(Long categoryId){
        log.info("Service: Getting category entry by id: {}", categoryId);
        return  categoryRepository
                .findById(categoryId)
                .map(category -> categoryMapper.entityToDTO(category))
                .orElseThrow(
                () -> new EntityNotFoundException("Category entity not found with id " + categoryId));
    }

    public CategoryDTO findCategoryByName(String categoryName){
        try {
            log.info("Service: Getting category entry by name: {}", categoryName);
            return categoryRepository
                    .findByCategoryName(categoryName)
                    .map(category -> categoryMapper.entityToDTO(category))
                    .orElse(null);
        } catch (EntityNotFoundException e){
            log.error("Service: Failed to find category with name: {}", categoryName);
            throw e;
        }
    }

    public List<CategoryDTO> findLikeByCategoryName(String categoryName){
        try {
            log.info("Service: Getting category entry by name: {}", categoryName);
            List<Category> categories = categoryRepository.findLikeByCategoryName(categoryName);

            if (categories.isEmpty()) {
                return this.getAllCategories();
            }

            return categories.stream()
                    .map(category -> categoryMapper.entityToDTO(category))
                    .collect(Collectors.toList());

        } catch (EntityNotFoundException e){
            return Collections.emptyList();
        }
    }

    @Transactional
    public CategoryDTO createCategory(Category category){
        try {
            log.info("Service: Creating new Category entry: {} {}",
                    category.getCategoryId(), category.getCategoryName());
            Category categoryNew =  categoryRepository.save(category);
            return categoryMapper.entityToDTO(categoryNew);
        } catch (Exception e){
            log.error("Service: Error creating new Category entry: {} {}",
                    category.getCategoryId(), category.getCategoryName());
            throw e;
        }
    }


    public CategoryDTO deleteCategory(long categoryId){
        try {
            categoryRepository.deleteById(categoryId);
            log.info("Service: Deleting Category entry: {}", categoryId);
            return new CategoryDTO(categoryId, null, null);
        } catch (Exception e){
            log.error("Service: Failed to delete category", e);
            throw e;
        }
    }


}
