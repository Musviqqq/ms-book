package az.musviq.bookservice.service.concrete;

import az.musviq.bookservice.dto.request.CreateBookRequest;
import az.musviq.bookservice.dto.response.BookResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BookService {

    BookResponse create(CreateBookRequest bookRequest);
    BookResponse update(Long id, CreateBookRequest bookRequest);
    List<BookResponse> findAll();
    Page<BookResponse> findAllByPage(Pageable pageable);
    BookResponse findById(Long id);
    Page<BookResponse> searchByTitleOrAuthor(String keyword, Pageable pageable);
    void deactivateBook(Long id);
}
