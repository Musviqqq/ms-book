package az.musviq.bookservice.service.impl

import az.musviq.bookservice.entity.BorrowsEntity
import az.musviq.bookservice.model.enums.BorrowStatus
import az.musviq.bookservice.repository.BorrowsRepository
import az.musviq.bookservice.scheduler.BorrowScheduler
import spock.lang.Specification

import java.time.LocalDate

class BorrowSchedulerTest extends Specification {
    BorrowsRepository borrowRepository = Mock()
    BorrowScheduler scheduler = new BorrowScheduler(borrowRepository)


    def "overdue borrow-ların statusu OVERDUE-a dəyişir"() {
        given:
        def borrow = new BorrowsEntity(status: BorrowStatus.BORROWED,
                dueDate: LocalDate.now().minusDays(1))
        borrowRepository.findByDueDateBefore(_ as LocalDate) >> [borrow]

        when:
        scheduler.scheduler()

        then:
        borrow.status == BorrowStatus.OVERDUE
    }
}
