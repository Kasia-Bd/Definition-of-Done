package com.DoD.definitionOfDone.services.mapper;

import com.DoD.definitionOfDone.models.Category;
import com.DoD.definitionOfDone.models.DTO.CategoryDTO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryMapper {

    public CategoryDTO entityToDTO(Category category){
        if (category == null){
            return null;
        }
        return new CategoryDTO(category.getCategoryId(), category.getCategoryName(), new ArrayList<>());
    }

    public Category dtoToEntity(CategoryDTO categoryDto){
        if (categoryDto == null){
            return null;
        }
        return new Category(categoryDto.getCategoryId(), categoryDto.getCategoryName(), new ArrayList<>());
    }
}
