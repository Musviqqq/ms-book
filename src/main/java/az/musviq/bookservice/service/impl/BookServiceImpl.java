package az.musviq.bookservice.service.impl;

import az.musviq.bookservice.dto.request.CreateBookRequest;
import az.musviq.bookservice.dto.response.BookResponse;
import az.musviq.bookservice.entity.BooksEntity;
import az.musviq.bookservice.entity.CategoriesEntity;
import az.musviq.bookservice.exception.BookAlreadyExistsException;
import az.musviq.bookservice.exception.InvalidBookDataException;
import az.musviq.bookservice.exception.NotFoundException;
import az.musviq.bookservice.mapper.BookMapper;
import az.musviq.bookservice.model.enums.ErrorEnums;
import az.musviq.bookservice.repository.BooksRepository;
import az.musviq.bookservice.repository.CategoriesRepository;
import az.musviq.bookservice.service.concrete.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookServiceImpl implements BookService {
    private final BooksRepository booksRepository;
    private final CategoriesRepository categoriesRepository;
    private final BookMapper bookMapper;

    @Transactional
    @Override
    public BookResponse create(CreateBookRequest bookRequest){
        log.info("Creating new book with ISBN: {}", bookRequest.getIsbn());
        if(booksRepository.existsByIsbn(bookRequest.getIsbn())){
            log.warn("Book with isbn={} already exists", bookRequest.getIsbn());
            throw new BookAlreadyExistsException("Book already exists with isbn: "+bookRequest.getIsbn());
        }
        if(bookRequest.getAvailableCopies()>bookRequest.getTotalCopies()){
            log.warn("Invalid book data - available copies: {} big than total copies: {}", bookRequest.getAvailableCopies(), bookRequest.getTotalCopies());
            throw new InvalidBookDataException("Invalid book data - available copies: "+bookRequest.getAvailableCopies());
        }

        CategoriesEntity category = categoriesRepository.findById(
                        bookRequest.getCategoryId())
                .orElseThrow(() -> {
                    log.warn("Category not found with id={}", bookRequest.getCategoryId());
                    return new NotFoundException(
                            ErrorEnums.CATEGORY_001.name(),
                            ErrorEnums.CATEGORY_001.getMessage()
                    );
                });



        BooksEntity entity = bookMapper.toEntity(bookRequest);
        entity.setCategory(category);
        BooksEntity savedBook = booksRepository.save(entity);

        log.info("Book created successfully with id={}",savedBook.getId());
        return bookMapper.toResponse(savedBook);


    }

    @Transactional
    @Override
    @CacheEvict(value = "books", key = "#id")
    public BookResponse update(Long id, CreateBookRequest bookRequest){

        BooksEntity book = booksRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Book not found with id={}", id);
                    return new NotFoundException(ErrorEnums.BOOK_001.name()
                            , ErrorEnums.BOOK_001.getMessage());
                });

        log.info("Updating book with ISBN: {}", bookRequest.getIsbn());
        if(booksRepository.existsByIsbnAndIdNot(bookRequest.getIsbn(),id)){
            log.warn("Book with isbn={} already exists", bookRequest.getIsbn());
            throw new BookAlreadyExistsException("Book already exists with isbn: "+bookRequest.getIsbn());
        }

        if (bookRequest.getAvailableCopies() > bookRequest.getTotalCopies()) {
            log.warn(
                    "Invalid copies data. availableCopies={}, totalCopies={}",
                    bookRequest.getAvailableCopies(),
                    bookRequest.getTotalCopies()
            );
            throw new InvalidBookDataException("Available copies cannot exceed total copies");
        }

        CategoriesEntity category = categoriesRepository.findById(
                        bookRequest.getCategoryId())
                .orElseThrow(() -> {
                    log.warn("Category not found with id={}", bookRequest.getCategoryId());
                    return new NotFoundException(
                            ErrorEnums.CATEGORY_001.name(),
                            ErrorEnums.CATEGORY_001.getMessage()
                    );
                });

        book.setTitle(bookRequest.getTitle());
        book.setAuthor(bookRequest.getAuthor());
        book.setIsbn(bookRequest.getIsbn());
        book.setDescription(bookRequest.getDescription());
        book.setCategory(category);
        book.setTotalCopies(bookRequest.getTotalCopies());
        book.setAvailableCopies(bookRequest.getAvailableCopies());
        book.setPublishedYear(bookRequest.getPublishedYear());

        BooksEntity updatedBook = booksRepository.save(book);

        log.info("Book updated successfully with id={}",updatedBook.getId());
        return bookMapper.toResponse(updatedBook);

    }



    @Override
    public List<BookResponse> findAll(){
        log.info("Finding all books");
        return booksRepository.findAll().stream()
                .map(bookMapper::toResponse)
                .toList();
    }

    @Override
    public Page<BookResponse> findAllByPage(Pageable pageable){
        log.info("Finding all books by page: {}, size:{}", pageable.getPageNumber(), pageable.getPageSize());
        return booksRepository.findAll(pageable)
                .map(bookMapper::toResponse);
    }

    @Override
    @Cacheable(value = "books",key = "#id")
    public BookResponse findById(Long id){
        log.info("Finding book by id: {}", id);
        BookResponse bookResponse = booksRepository.findById(id)
                .map(bookMapper::toResponse)
                .orElseThrow(() -> {
                    log.warn("Book with id={} not found", id);
                    return new NotFoundException(
                            ErrorEnums.BOOK_001.name(),
                            ErrorEnums.BOOK_001.getMessage());
                });

        log.info("Book found successfully with id={}",bookResponse.getId());
        return bookResponse;
    }

    @Override
    public Page<BookResponse> searchByTitleOrAuthor(String keyword,Pageable pageable){
        log.info(
                "Searching books with keyword={}, page={}, size={}",
                keyword,
                pageable.getPageNumber(),
                pageable.getPageSize()
        );

        Page<BookResponse> map = booksRepository.searchByTitleOrAuthor(keyword, pageable)
                .map(bookMapper::toResponse);

        log.info("Books found successfully with keyword={},totalFound={}",keyword,map.getTotalElements());
        return map;
    }

    @Transactional
    @Override
    @CacheEvict(value = "books", key = "#id")
    public void deactivateBook(Long id){
        log.info("Deactivating book with id: {}", id);
        BooksEntity book = booksRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Book not found with id={}", id);
                    return new NotFoundException(ErrorEnums.BOOK_001.name()
                            , ErrorEnums.BOOK_001.getMessage());
                });

        if(!book.getIsActive()){
            log.warn("Book already deactivated with id={}", id);
            return;
        }
        book.setIsActive(false);
        booksRepository.save(book);
        log.info("Book deactivated successfully with id={}",id);
    }


}
