package az.musviq.bookservice.controller;

import az.musviq.bookservice.dto.request.CreateCategoryRequest;
import az.musviq.bookservice.dto.response.CategoryResponse;
import az.musviq.bookservice.service.concrete.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    @Operation(summary = "Create a new category",
            description = "Creates a new book category in the system.")
    @ApiResponse(responseCode = "201", description = "Category created successfully")
    @PostMapping
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CreateCategoryRequest categoryRequest){
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.create(categoryRequest));
    }

    @Operation(summary = "Retrieve all categories", description = "Returns a list of all available book categories.")
    @ApiResponse(responseCode = "200", description = "Categories retrieved successfully")
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> findAll(){
        return ResponseEntity.ok(categoryService.findAll());
    }

    @Operation(summary = "Retrieve a category by ID",
            description = "Returns the details of a category identified by its unique ID.")
    @ApiResponse(responseCode = "200", description = "Category found")
    @GetMapping("{id}")
    public ResponseEntity<CategoryResponse> findById(@PathVariable Long id){
        return ResponseEntity.ok(categoryService.findById(id));
    }

    @Operation(summary = "Update a category",
            description = "Updates the information of an existing category.")
    @ApiResponse(responseCode = "200", description = "Category updated successfully")
    @PutMapping("{id}")
    public ResponseEntity<CategoryResponse> update(@PathVariable Long id, @Valid @RequestBody CreateCategoryRequest categoryRequest){
        return ResponseEntity.ok(categoryService.update(id, categoryRequest));
    }

    @Operation(summary = "Delete a category",
            description = "Deletes the category identified by its unique ID.")
    @ApiResponse(responseCode = "204", description = "Category deleted successfully")
    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id){
        categoryService.deleteById(id);
    }

}
