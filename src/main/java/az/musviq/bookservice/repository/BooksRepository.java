package az.musviq.bookservice.repository;

import az.musviq.bookservice.entity.BooksEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BooksRepository extends JpaRepository<BooksEntity, Long> {

    @EntityGraph(attributePaths = "category")
    Page<BooksEntity> findAll(Pageable pageable);

    @Query(
            """
         select b from BooksEntity b where lower(b.title) like lower(concat('%' ,:keyword ,'%'))
                   or lower(b.author) like lower(concat('%' ,:keyword ,'%') ) \s
        \s"""
    )
    Page<BooksEntity> searchByTitleOrAuthor(@Param("keyword") String keyword,Pageable pageable);

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

}
