package az.musviq.bookservice.mapper;

import az.musviq.bookservice.dto.request.CreateBorrowRequest;
import az.musviq.bookservice.dto.response.BorrowResponse;
import az.musviq.bookservice.entity.BorrowsEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface BorrowMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "books.id", source = "bookId")
    @Mapping(target = "borrowedAt", ignore = true)
    @Mapping(target = "dueDate", ignore = true)
    @Mapping(target = "returnedAt", ignore = true)
    @Mapping(target = "status", ignore = true)
    BorrowsEntity toEntity(CreateBorrowRequest request);

    @Mapping(target ="books",source = "books.id")
    BorrowResponse toResponse (BorrowsEntity entity);
}
