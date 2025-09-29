package com.DoD.definitionOfDone.services.mapper;

import com.DoD.definitionOfDone.models.DTO.CategoryDTO;
import com.DoD.definitionOfDone.models.DTO.SubCategoryDTO;
import com.DoD.definitionOfDone.models.SubCategory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class SubCategoryMapper {

    public SubCategoryDTO entityToDTO(SubCategory subCategory){
        if (subCategory == null){
            return null;
        }
        return new SubCategoryDTO(subCategory.getSubCategoryId(),
                subCategory.getSubCategoryName());
    }

    public SubCategory dtoToEntity(SubCategoryDTO subCategoryDto){
        if (subCategoryDto == null){
            return null;
        }
        return new SubCategory(subCategoryDto.getSubCategoryId(),
                subCategoryDto.getSubCategoryName(), null);
    }

}
