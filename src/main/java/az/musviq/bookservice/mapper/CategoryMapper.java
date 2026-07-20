package az.musviq.bookservice.mapper;

import az.musviq.bookservice.dto.request.CreateCategoryRequest;
import az.musviq.bookservice.dto.response.CategoryResponse;
import az.musviq.bookservice.entity.CategoriesEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "book", ignore = true)
    CategoriesEntity toEntity (CreateCategoryRequest request);

    CategoryResponse toResponse (CategoriesEntity entity);
}
