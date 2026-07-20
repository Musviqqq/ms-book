package az.musviq.bookservice.mapper;

import az.musviq.bookservice.dto.request.CreateBookRequest;
import az.musviq.bookservice.dto.request.CreateCategoryRequest;
import az.musviq.bookservice.dto.response.BookResponse;
import az.musviq.bookservice.entity.BooksEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BookMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "borrows", ignore = true)
    @Mapping(target = "category.id",source = "categoryId")
    BooksEntity toEntity(CreateBookRequest request);


    @Mapping(target = "category",source = "category.id")
    BookResponse toResponse (BooksEntity entity);
}
