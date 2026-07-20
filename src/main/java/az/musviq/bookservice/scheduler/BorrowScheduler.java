package az.musviq.bookservice.scheduler;

import az.musviq.bookservice.entity.BorrowsEntity;
import az.musviq.bookservice.model.enums.BorrowStatus;
import az.musviq.bookservice.repository.BorrowsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class BorrowScheduler {

    private final BorrowsRepository borrowsRepository;


    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    public void scheduler(){

        List<BorrowsEntity> byDueDateBefore = borrowsRepository.findByDueDateBefore(LocalDate.now());
        byDueDateBefore.forEach(entity -> {entity.setStatus(BorrowStatus.OVERDUE);});
        log.info("Borrows has marked overdue");
    }
}
