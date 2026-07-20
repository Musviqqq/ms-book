package az.musviq.bookservice.service.impl;

import az.musviq.bookservice.dto.request.CreateCategoryRequest;
import az.musviq.bookservice.dto.response.CategoryResponse;
import az.musviq.bookservice.entity.CategoriesEntity;
import az.musviq.bookservice.exception.CategoryAlreadyExistException;
import az.musviq.bookservice.exception.NotFoundException;
import az.musviq.bookservice.mapper.CategoryMapper;
import az.musviq.bookservice.model.enums.ErrorEnums;
import az.musviq.bookservice.repository.BooksRepository;
import az.musviq.bookservice.repository.CategoriesRepository;
import az.musviq.bookservice.service.concrete.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryServiceImpl implements CategoryService {
    private final CategoriesRepository categoriesRepository;
    private final CategoryMapper categoryMapper;

    @Transactional
    @Override
    public CategoryResponse create (CreateCategoryRequest categoryRequest) {
        log.info("Creating category with name={}", categoryRequest.getName());
        if(categoriesRepository.existsByNameIgnoreCase(categoryRequest.getName())) {
            log.warn("Category with name={} already exists", categoryRequest.getName());
            throw  new CategoryAlreadyExistException("Category alredy exist with name: "
                    + categoryRequest.getName());
        }
        CategoriesEntity entity = categoryMapper.toEntity(categoryRequest);
        CategoriesEntity save = categoriesRepository.save(entity);
        log.info("Category created successfully with id={} and name={}",
                save.getId(),
                save.getName());
        return categoryMapper.toResponse(save);
    }

    @Transactional
    @Override
    public CategoryResponse update(Long id, CreateCategoryRequest categoryRequest) {
        log.info("Updating category with this name: {}", categoryRequest.getName());
        CategoriesEntity categoriesEntity = categoriesRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        ErrorEnums.CATEGORY_001.name(),
                        ErrorEnums.CATEGORY_001.getMessage()));

        if(categoriesRepository.existsByNameIgnoreCaseAndIdNot(categoryRequest.getName(), id)) {
            log.warn("Category with name={} already exists", categoryRequest.getName());
            throw new CategoryAlreadyExistException(
                    "Category already exist with name: "+categoryRequest.getName());
        }
        categoriesEntity.setName(categoryRequest.getName());
        categoriesEntity.setDescription(categoryRequest.getDescription());
        CategoriesEntity save = categoriesRepository.save(categoriesEntity);
        log.info("Category updated successfully. id={}, newName={}",
                save.getId(),
                save.getName());
        return categoryMapper.toResponse(save);

    }

    @Override
    public List<CategoryResponse> findAll() {
        log.info("Finding all categories");
       return  categoriesRepository.findAll().stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Override
    public CategoryResponse findById(Long id) {
        log.info("Finding category with id={}", id);
        CategoryResponse categoryResponse = categoriesRepository.findById(id)
                .map(categoryMapper::toResponse)
                .orElseThrow(() -> {
                    log.warn("Category with id={} not found", id);
                    return new NotFoundException(
                            ErrorEnums.CATEGORY_001.name(),
                            ErrorEnums.CATEGORY_001.getMessage());
                });

        log.info("Category found successfully with id={}",categoryResponse.getId());
        return categoryResponse;
    }

    @Transactional
    @Override
    public void deleteById(Long id) {
        log.info("Deleting category with id={}", id);
        if(!categoriesRepository.existsById(id)) {
            throw new NotFoundException(
                    ErrorEnums.CATEGORY_001.name(),
                    ErrorEnums.CATEGORY_001.getMessage());
        }

        categoriesRepository.deleteById(id);
        log.info("Category deleted successfully with id={}",id);

    }
}
