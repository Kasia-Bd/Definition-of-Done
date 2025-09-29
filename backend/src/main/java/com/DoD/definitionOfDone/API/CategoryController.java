package com.DoD.definitionOfDone.API;

import com.DoD.definitionOfDone.models.Category;
import com.DoD.definitionOfDone.models.DTO.CategoryDTO;
import com.DoD.definitionOfDone.services.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("/all")
    @PreAuthorize("hasRole('USER')")
    public List<CategoryDTO> getAllCategories(){
        log.info("Service: Getting all categories");
        return categoryService.getAllCategories();
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<CategoryDTO> createCategory(@RequestBody Category category){
        CategoryDTO categoryNew = categoryService.createCategory(category);
        if (categoryNew != null){
            log.info("Service: Creating new category entry: {} {}", category.getCategoryId(),
                    category.getCategoryName());
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/getById/{categoryId}")
    public ResponseEntity<CategoryDTO> findCategoryById(@PathVariable Long categoryId){
        if (categoryId != null){
            log.info("Controller: Getting category entry by id: {} ", categoryId);
            return ResponseEntity.status(HttpStatus.OK).body(categoryService.findCategoryById(categoryId));
        } else {
            log.error("Controller: no categoryId provided");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/getByName/{categoryName}")
    public ResponseEntity<CategoryDTO> findCategoryByName(@PathVariable String categoryName){
        if (!StringUtils.isEmpty(categoryName)){
            log.info("Controller: Getting category entry by name: {} ", categoryName);
            return ResponseEntity.status(HttpStatus.OK).body(categoryService.findCategoryByName(categoryName));
        } else {
            log.error("Controller: no categoryName provided");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/getByLikeName/{categoryName}")
    public ResponseEntity<List<CategoryDTO>> findLikeByCategoryName(@PathVariable String categoryName){
        if (!StringUtils.isEmpty(categoryName)){
            log.info("Controller: Getting category entry by name: {} ", categoryName);
            return ResponseEntity.status(HttpStatus.OK).body(categoryService.findLikeByCategoryName(categoryName));
        } else {
            log.error("Controller: no categoryName provided");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    @DeleteMapping("/delete/{categoryId}")
    public ResponseEntity<CategoryDTO> deleteCategory(@PathVariable long categoryId){
        log.info("Controller: Deleting category entry: {} ", categoryId);
        return ResponseEntity.status(HttpStatus.OK).body(categoryService.deleteCategory(categoryId));
    }

}
