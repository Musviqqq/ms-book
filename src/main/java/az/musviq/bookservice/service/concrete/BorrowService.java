package az.musviq.bookservice.service.concrete;

import az.musviq.bookservice.dto.request.CreateBorrowRequest;
import az.musviq.bookservice.dto.response.BorrowResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BorrowService {
    BorrowResponse borrowBook(CreateBorrowRequest borrowRequest, Long userId);
    BorrowResponse returnBook(Long borrowId, Long currentUserId);
    List<BorrowResponse> getMyBorrows(Long userId);
    Page<BorrowResponse> getAllBorrows(Pageable pageable);
    List<BorrowResponse> findOverdueBorrows();
}
