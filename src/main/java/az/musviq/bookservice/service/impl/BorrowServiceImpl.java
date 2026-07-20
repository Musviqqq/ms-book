package az.musviq.bookservice.service.impl;

import az.musviq.bookservice.dto.request.BorrowEvent;
import az.musviq.bookservice.dto.request.CreateBookRequest;
import az.musviq.bookservice.dto.request.CreateBorrowRequest;
import az.musviq.bookservice.dto.response.BorrowResponse;
import az.musviq.bookservice.entity.BooksEntity;
import az.musviq.bookservice.entity.BorrowsEntity;
import az.musviq.bookservice.exception.ConflictException;
import az.musviq.bookservice.exception.DuplicateBorrowException;
import az.musviq.bookservice.exception.InvalidBookDataException;
import az.musviq.bookservice.exception.NotFoundException;
import az.musviq.bookservice.mapper.BorrowMapper;
import az.musviq.bookservice.model.enums.BorrowStatus;
import az.musviq.bookservice.model.enums.ErrorEnums;
import az.musviq.bookservice.poducer.BorrowEventProducer;
import az.musviq.bookservice.repository.BooksRepository;
import az.musviq.bookservice.repository.BorrowsRepository;
import az.musviq.bookservice.service.concrete.BorrowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.weaver.ast.Not;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BorrowServiceImpl implements BorrowService {
    private final BorrowsRepository borrowsRepository;
    private final BooksRepository booksRepository;
    private final BorrowMapper borrowMapper;
    private final BorrowEventProducer borrowEventProducer;


    @Transactional
    @Override
    public BorrowResponse borrowBook(CreateBorrowRequest borrowRequest, Long userId) {
        log.info("User:{} want to borrow a book with bookId:{} ",userId,borrowRequest.getBookId());
        BooksEntity book = booksRepository.findById(borrowRequest.getBookId())
                .orElseThrow(() -> {
                    log.warn("Book not found with id={}", borrowRequest.getBookId());
                    return new NotFoundException(ErrorEnums.BOOK_001.name()
                            , ErrorEnums.BOOK_001.getMessage());
                });

        boolean alreadyBorrowed = borrowsRepository.existsActiveBorrow(userId,borrowRequest.getBookId(), BorrowStatus.BORROWED);
        if (alreadyBorrowed) {
            log.warn("Book already borrowed with id={}", borrowRequest.getBookId());
            throw new DuplicateBorrowException("Book already borrowed with id=" + borrowRequest.getBookId()+" for this user:"+ borrowRequest.getUserId());
        }

        if (book.getAvailableCopies() == null || book.getAvailableCopies() <= 0) {
            log.warn("Borrow rejected - no available copies for book {}", borrowRequest.getBookId());
            throw new ConflictException("Borrow rejected - no available copies for book"+ borrowRequest.getBookId());
        }

        if (!Boolean.TRUE.equals(book.getIsActive())) {
            log.warn("Borrow rejected because book {} is inactive", borrowRequest.getBookId());

            throw new InvalidBookDataException("Book is inactive with id=" + borrowRequest.getBookId());
        }

        BorrowsEntity borrows = BorrowsEntity.builder()
                .books(book)
                .userId(userId)
                .borrowedAt(LocalDateTime.now())
                .dueDate(LocalDateTime.now().toLocalDate().plusDays(14))
                .status(BorrowStatus.BORROWED)
                .build();

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        BorrowsEntity save = borrowsRepository.save(borrows);

        BorrowEvent event = BorrowEvent.builder()
                .borrowId(save.getId())
                .userId(userId)
                .bookId(book.getId())
                .bookTitle(book.getTitle())
                .eventType("BORROWED")
                .timestamp(LocalDateTime.now())
                .build();
        borrowEventProducer.sendBorrowCreated(event);

        log.info("Book {} successfully borrowed by user {}. New availableCopies={}, borrowId={}",
                borrowRequest.getBookId(), userId, book.getAvailableCopies(), save.getId());
        return borrowMapper.toResponse(save);

    }


    @Transactional
    @Override
    public BorrowResponse returnBook(Long borrowId, Long userId) {
        log.info("User {} want to return a book with id:{} ",userId,borrowId);
        BorrowsEntity borrowsEntity = borrowsRepository.findById(borrowId)
                .orElseThrow(() -> {
                    log.warn("Borrow not found={}", borrowId);
                    return new NotFoundException(ErrorEnums.BORROW_001.name(),
                            ErrorEnums.BORROW_001.getMessage());
                });

        if(!borrowsEntity.getUserId().equals(userId)){
            log.warn("Book returning rejected, borrow {} is not belong this user {}", borrowId, userId);
            throw  new NotFoundException(ErrorEnums.BORROW_002.name(),
                    ErrorEnums.BORROW_002.getMessage());
        }

        if(borrowsEntity.getStatus() == BorrowStatus.RETURNED){
            log.warn("Borrow rejected because book {} is already returned", borrowId);
            throw new ConflictException("Book returned because book is already returned with id=" + borrowId);
        }
        BooksEntity books=borrowsEntity.getBooks();

        borrowsEntity.setReturnedAt(LocalDateTime.now());
        borrowsEntity.setStatus(BorrowStatus.RETURNED);
        books.setAvailableCopies(books.getAvailableCopies() + 1);
        booksRepository.save(books);

        BorrowsEntity save = borrowsRepository.save(borrowsEntity);
        BorrowEvent event = BorrowEvent.builder()
                .borrowId(save.getId())
                .userId(userId)
                .bookId(books.getId())
                .bookTitle(books.getTitle())
                .eventType("BORROWED")
                .timestamp(LocalDateTime.now())
                .build();
        borrowEventProducer.sendBorrowReturned(event);
        log.info("Book {} successfully returned", borrowId);
        return borrowMapper.toResponse(save);
    }

    @Override
    public List<BorrowResponse> getMyBorrows(Long userId) {
        log.info("Finding user:{} all borrows.", userId);
        List<BorrowResponse> list = borrowsRepository.findByUserId(userId).stream()
                .map(borrowMapper::toResponse)
                .toList();
        log.info("User:{} all borrows, size {}", userId,list.size());
        return list;
    }

    @Override
    public Page<BorrowResponse> getAllBorrows(Pageable pageable) {
        log.info("Finding all borrows by page: {}, size:{}", pageable.getPageNumber(), pageable.getPageSize());

        return borrowsRepository.findAll(pageable)
                .map(borrowMapper::toResponse);
    }

    @Override
    public List<BorrowResponse> findOverdueBorrows() {
        log.info("Finding overdueBorrows by date:{}", LocalDate.now());
        LocalDate currentDate = LocalDate.now();
        List<BorrowResponse> list = borrowsRepository.findOverdueBorrows(BorrowStatus.BORROWED,currentDate)
                .stream()
                .map(borrowMapper::toResponse)
                .toList();
        log.info("Found {} overdue borrows", list.size());

        return list;
    }
}
