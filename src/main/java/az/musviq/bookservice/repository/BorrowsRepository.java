package az.musviq.bookservice.repository;

import az.musviq.bookservice.dto.request.CreateBookRequest;
import az.musviq.bookservice.entity.BooksEntity;
import az.musviq.bookservice.entity.BorrowsEntity;
import az.musviq.bookservice.model.enums.BorrowStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BorrowsRepository extends JpaRepository<BorrowsEntity, Long> {
    @Query("""
    SELECT COUNT(b) > 0
    FROM BorrowsEntity b
    WHERE b.userId = :userId
      AND b.books.id = :bookId
      AND b.status = :status
    """)
    boolean existsActiveBorrow(@Param("userId") Long userId,
                               @Param("bookId") Long bookId,
                               @Param("status") BorrowStatus status);

//    boolean existsByUserIdAndBookIdAndStatus(Long userId, Long bookId, BorrowStatus status);

    @Query(" select b from BorrowsEntity b join fetch b.books where b.userId=:userId")
    List<BorrowsEntity> findByUserId(Long userId);


    @Query("SELECT b from BorrowsEntity b JOIN fetch b.books " +
            "where b.status='BORROWED' AND b.dueDate<:date")
    List<BorrowsEntity> findByDueDateBefore(@Param("date") LocalDate date);

    @Query("SELECT b FROM BorrowsEntity b " +
            "WHERE b.status=:status AND b.dueDate< :currentDate")
    List<BorrowsEntity> findOverdueBorrows(@Param("status") BorrowStatus status,@Param("currentDate") LocalDate currentDate);
}
