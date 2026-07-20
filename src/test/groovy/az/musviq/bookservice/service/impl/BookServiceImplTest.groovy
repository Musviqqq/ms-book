package az.musviq.bookservice.service.impl

import az.musviq.bookservice.dto.request.CreateBookRequest
import az.musviq.bookservice.dto.response.BookResponse
import az.musviq.bookservice.entity.BooksEntity
import az.musviq.bookservice.entity.CategoriesEntity
import az.musviq.bookservice.exception.NotFoundException
import az.musviq.bookservice.mapper.BookMapper
import az.musviq.bookservice.repository.BooksRepository
import az.musviq.bookservice.repository.CategoriesRepository
import spock.lang.Specification
import az.musviq.bookservice.exception.BookAlreadyExistsException
import az.musviq.bookservice.exception.InvalidBookDataException

class BookServiceImplTest extends Specification {

    private BooksRepository booksRepository = Mock()
    private CategoriesRepository categoriesRepository = Mock()
    private BookMapper bookMapper = Mock()

    BookServiceImpl bookService = new BookServiceImpl(
            booksRepository,
            categoriesRepository,
            bookMapper
    )

    def "should create book successfully"() {
        given:
        def request = new CreateBookRequest(
                title: "Clean Code",
                author: "Robert Martin",
                isbn: "123456",
                description: "Programming book",
                categoryId: 1L,
                totalCopies: 5,
                availableCopies: 5,
                publishedYear: 2020
        )

        def category = new CategoriesEntity(id: 1L)

        def entity = new BooksEntity(
                title: "Clean Code",
                isbn: "123456"
        )

        def savedEntity = new BooksEntity(
                id: 10L,
                title: "Clean Code",
                isbn: "123456"
        )

        def response = new BookResponse(
                id: 10L,
                title: "Clean Code",
                isbn: "123456"
        )

        when:
        def result = bookService.create(request)

        then:
        1 * booksRepository.existsByIsbn("123456") >> false
        1 * categoriesRepository.findById(1L) >> Optional.of(category)
        1 * bookMapper.toEntity(request) >> entity
        1 * booksRepository.save(entity) >> savedEntity
        1 * bookMapper.toResponse(savedEntity) >> response

        result.id == 10L
        result.title == "Clean Code"
    }

    def "should throw exception when isbn already exists"() {
        given:
        def request = new CreateBookRequest(
                isbn: "123456",
                categoryId: 1L,
                totalCopies: 5,
                availableCopies: 5
        )

        when:
        bookService.create(request)

        then:
        1 * booksRepository.existsByIsbn("123456") >> true

        thrown(BookAlreadyExistsException)
    }

    def "should throw exception when available copies exceed total copies"() {
        given:
        def request = new CreateBookRequest(
                isbn: "123456",
                categoryId: 1L,
                totalCopies: 5,
                availableCopies: 10
        )

        when:
        bookService.create(request)

        then:
        1 * booksRepository.existsByIsbn("123456") >> false

        thrown(InvalidBookDataException)
    }

    def "should throw exception when category is not found"() {
        given:
        def request = new CreateBookRequest(
                isbn: "123456",
                categoryId: 99L,
                totalCopies: 5,
                availableCopies: 5
        )

        when:
        bookService.create(request)

        then:
        1 * booksRepository.existsByIsbn("123456") >> false
        1 * categoriesRepository.findById(99L) >> Optional.empty()

        thrown(NotFoundException)
    }

    def "should save book entity exactly once"() {
        given:
        def request = new CreateBookRequest(
                title: "Spring in Action",
                author: "Craig Walls",
                isbn: "999999",
                categoryId: 1L,
                totalCopies: 3,
                availableCopies: 3
        )

        def category = new CategoriesEntity(id: 1L)
        def entity = new BooksEntity(isbn: "999999")
        def savedEntity = new BooksEntity(id: 1L, isbn: "999999")
        def response = new BookResponse(id: 1L, isbn: "999999")

        when:
        bookService.create(request)

        then:
        1 * booksRepository.existsByIsbn("999999") >> false
        1 * categoriesRepository.findById(1L) >> Optional.of(category)
        1 * bookMapper.toEntity(request) >> entity
        1 * booksRepository.save(entity) >> savedEntity
        1 * bookMapper.toResponse(savedEntity) >> response
    }
}
