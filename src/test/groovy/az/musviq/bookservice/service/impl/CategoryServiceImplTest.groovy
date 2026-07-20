package az.musviq.bookservice.service.impl

import az.musviq.bookservice.dto.request.CreateCategoryRequest
import az.musviq.bookservice.dto.response.CategoryResponse
import az.musviq.bookservice.entity.CategoriesEntity
import az.musviq.bookservice.exception.CategoryAlreadyExistException
import az.musviq.bookservice.exception.NotFoundException
import az.musviq.bookservice.mapper.CategoryMapper
import az.musviq.bookservice.repository.CategoriesRepository
import spock.lang.Specification

class CategoryServiceImplTest extends Specification {
    CategoriesRepository categoriesRepository = Mock()
    CategoryMapper categoryMapper = Mock()


    CategoryServiceImpl categoryService =
            new CategoryServiceImpl(categoriesRepository, categoryMapper)

    def "should create category successfully"() {

        given:
        def request = new CreateCategoryRequest(
                name: "Programming",
                description: "Programming books"
        )

        def entity = new CategoriesEntity(
                id: 1L,
                name: "Programming",
                description: "Programming books"
        )

        def response = new CategoryResponse(
                id: 1L,
                name: "Programming",
                description: "Programming books"
        )

        when:
        def result = categoryService.create(request)

        then:
        1 * categoriesRepository.existsByNameIgnoreCase("Programming") >> false
        1 * categoryMapper.toEntity(request) >> entity
        1 * categoriesRepository.save(_ as CategoriesEntity) >> entity
        1 * categoryMapper.toResponse(entity) >> response

        result == response
    }

    def "should throw exception when category name already exists"() {
        given:
        def request = new CreateCategoryRequest(
                name: "Programming",
                description: "Programming books"
        )

        categoriesRepository.existsByNameIgnoreCase("Programming") >> true

        when:
        categoryService.create(request)

        then:
        thrown(CategoryAlreadyExistException)

        0 * categoryMapper._
        0 * categoriesRepository.save(_)
    }

    def "should delete category successfully"() {

        given:
        categoriesRepository.existsById(1L) >> true

        when:
        categoryService.deleteById(1L)

        then:
        1 * categoriesRepository.deleteById(1L)
    }

}
