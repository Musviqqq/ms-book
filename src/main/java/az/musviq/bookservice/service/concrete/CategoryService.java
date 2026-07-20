package az.musviq.bookservice.service.concrete;

import az.musviq.bookservice.dto.request.CreateCategoryRequest;
import az.musviq.bookservice.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {
    CategoryResponse create (CreateCategoryRequest categoryRequest);
    CategoryResponse update(Long id, CreateCategoryRequest categoryRequest);
    List<CategoryResponse> findAll();
    CategoryResponse findById(Long id);
    void deleteById(Long id);
}
