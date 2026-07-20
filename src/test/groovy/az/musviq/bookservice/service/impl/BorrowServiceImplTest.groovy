package az.musviq.bookservice.service.impl

import az.musviq.bookservice.dto.request.BorrowEvent
import az.musviq.bookservice.dto.request.CreateBorrowRequest
import az.musviq.bookservice.dto.response.BorrowResponse
import az.musviq.bookservice.entity.BooksEntity
import az.musviq.bookservice.entity.BorrowsEntity
import az.musviq.bookservice.exception.ConflictException
import az.musviq.bookservice.exception.DuplicateBorrowException
import az.musviq.bookservice.mapper.BorrowMapper
import az.musviq.bookservice.poducer.BorrowEventProducer
import az.musviq.bookservice.repository.BooksRepository
import az.musviq.bookservice.repository.BorrowsRepository
import az.musviq.bookservice.model.enums.BorrowStatus
import spock.lang.Specification

class BorrowServiceImplTest extends Specification {
    private final BorrowsRepository borrowsRepository=Mock()
    private final BooksRepository booksRepository=Mock()
    private final BorrowMapper borrowMapper=Mock()
    private final BorrowEventProducer borrowEventProducer=Mock()

    BorrowServiceImpl borrowService=new BorrowServiceImpl
            (borrowsRepository,booksRepository,borrowMapper,borrowEventProducer)

    def "should borrow book successfully"() {
        given:
        def request = new CreateBorrowRequest(bookId: 1L)

        def book = new BooksEntity(
                id: 1L,
                title: "Spring",
                availableCopies: 5,
                isActive: true
        )

        def borrow = BorrowsEntity.builder()
                .id(10L)
                .books(book)
                .userId(100L)
                .status(BorrowStatus.BORROWED)
                .build()

        def response = new BorrowResponse(id: 10L)

        booksRepository.findById(1L) >> Optional.of(book)
        borrowsRepository.existsByUserIdAndBooksAndStatus(100L, 1L, BorrowStatus.BORROWED) >> false
        borrowsRepository.save(_ as BorrowsEntity) >> borrow
        borrowMapper.toResponse(borrow) >> response

        when:
        def result = borrowService.borrowBook(request, 100L)

        then:
        result == response

        1 * borrowEventProducer.sendBorrowCreated(_ as BorrowEvent)
    }

    def "should throw exception when book already borrowed"() {
        given:
        def request = new CreateBorrowRequest(bookId: 1L)

        def book = new BooksEntity(
                id: 1L,
                availableCopies: 5,
                isActive: true
        )

        booksRepository.findById(1L) >> Optional.of(book)

        borrowsRepository.existsByUserIdAndBooksAndStatus(
                100L,
                1L,
                BorrowStatus.BORROWED
        ) >> true

        when:
        borrowService.borrowBook(request, 100L)

        then:
        thrown(DuplicateBorrowException)
    }

    def "should throw exception when no available copies"() {
        given:
        def request = new CreateBorrowRequest(bookId: 1L)

        def book = new BooksEntity(
                id: 1L,
                availableCopies: 0,
                isActive: true
        )

        booksRepository.findById(1L) >> Optional.of(book)

        borrowsRepository.existsByUserIdAndBooksAndStatus(
                100L,
                1L,
                BorrowStatus.BORROWED
        ) >> false

        when:
        borrowService.borrowBook(request, 100L)

        then:
        thrown(ConflictException)
    }
}
