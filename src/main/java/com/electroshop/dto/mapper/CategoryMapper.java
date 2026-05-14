package com.electroshop.dto.mapper;

import com.electroshop.dto.request.CategoryRequest;
import com.electroshop.dto.response.CategoryResponse;
import com.electroshop.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper
public interface CategoryMapper {

    CategoryResponse toResponse(Category category);

    Category toEntity(CategoryRequest request);

    void updateEntity(CategoryRequest request, @MappingTarget Category category);
}
