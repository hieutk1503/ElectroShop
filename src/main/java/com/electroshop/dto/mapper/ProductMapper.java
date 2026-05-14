package com.electroshop.dto.mapper;

import com.electroshop.dto.response.ProductResponse;
import com.electroshop.entity.Product;
import com.electroshop.entity.ProductImage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Collections;
import java.util.List;

@Mapper
public interface ProductMapper {

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "imageUrls", source = "images", qualifiedByName = "mapImages")
    ProductResponse toResponse(Product product);

    @Named("mapImages")
    default List<String> mapImages(List<ProductImage> images) {
        if (images == null) return Collections.emptyList();
        return images.stream()
                .map(ProductImage::getImageUrl)
                .toList();
    }
}
