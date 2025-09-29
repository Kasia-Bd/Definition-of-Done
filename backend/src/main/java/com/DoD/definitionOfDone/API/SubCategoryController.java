package com.DoD.definitionOfDone.API;

import com.DoD.definitionOfDone.models.DTO.SubCategoryDTO;
import com.DoD.definitionOfDone.models.SubCategory;
import com.DoD.definitionOfDone.services.SubCategoryService;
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
@RequestMapping("/api/subcategories")
@RequiredArgsConstructor
public class SubCategoryController {

    private final SubCategoryService subCategoryService;

    @PreAuthorize("hasRole('USER')")
    @GetMapping("getForCategory/{categoryName}")
    public List<SubCategoryDTO> getSubcategoriesForCategory(@PathVariable String categoryName){
        log.info("Controller: Getting all subcategories for category: {}", categoryName);
        return subCategoryService.getSubcategoriesForCategory(categoryName);
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    @PostMapping("/add")
    public ResponseEntity<SubCategoryDTO> createSubCategory(@RequestBody SubCategory subCategory){
        SubCategoryDTO categoryNew = subCategoryService.createSubCategory(subCategory);
        if (categoryNew != null){
            log.info("Service: Creating new sub category entry: {} {}", subCategory.getSubCategoryId(),
                    subCategory.getSubCategoryName());
            return ResponseEntity.status(HttpStatus.CREATED).body(categoryNew);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/getById/{subCategoryId}")
    public ResponseEntity<SubCategoryDTO> findSubCategoryById(@PathVariable Long subCategoryId){
        if (subCategoryId != null){
            log.info("Controller: Getting subcategory by id: {}", subCategoryId);
            return ResponseEntity.status(HttpStatus.OK).body(subCategoryService.findSubCategoryById(subCategoryId));
        } else {
            log.error("Controller: Getting subcategory - no id provided ");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/getByName/{subCategoryName}")
    public ResponseEntity<SubCategoryDTO> findSubCategoryByName(@PathVariable String subCategoryName){
        if (!StringUtils.isEmpty(subCategoryName)){
            log.info("Controller: Getting subcategory by name: {}", subCategoryName);
            return ResponseEntity.status(HttpStatus.OK).body(subCategoryService.findSubCategoryByName(subCategoryName));
        } else {
            log.error("Controller: Getting subcategory - no subcategoryName provided");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/getBySubCategoryName/{categoryName}/{subCategoryName}")
    public ResponseEntity<List<SubCategoryDTO>> findLikeBySubCategoryName(@PathVariable String categoryName, @PathVariable String subCategoryName){
        if (!StringUtils.isEmpty(subCategoryName)){
            log.info("Controller: Getting subcategory by name: {}", subCategoryName);
            return ResponseEntity.status(HttpStatus.OK).body(subCategoryService.findLikeBySubCategoryName(categoryName, subCategoryName));
        } else {
            log.error("Controller: Getting subcategory - no subcategoryName provided");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    @DeleteMapping("/delete/{subCategoryId}")
    public ResponseEntity<SubCategoryDTO> deleteSubCategory(@PathVariable Long subCategoryId){
        log.info("Controller: Deleting subCategory entry: {}", subCategoryId);
        return ResponseEntity.status(HttpStatus.OK).body(subCategoryService.deleteSubCategory(subCategoryId));
    }

}
