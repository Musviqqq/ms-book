package az.musviq.bookservice.poducer;

import az.musviq.bookservice.config.RabbitMqConfig;
import az.musviq.bookservice.dto.request.BorrowEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BorrowEventProducer {

    private final RabbitTemplate rabbitTemplate;

    public void sendBorrowCreated(BorrowEvent borrowEvent) {
        rabbitTemplate.convertAndSend(RabbitMqConfig.EXCHANGE,RabbitMqConfig.BORROW_CREATED,borrowEvent);
        log.info("Publishing BORROWED event: {}", borrowEvent);
    }

    public void sendBorrowReturned(BorrowEvent borrowEvent) {
        rabbitTemplate.convertAndSend(RabbitMqConfig.EXCHANGE,RabbitMqConfig.BORROW_RETURNED,borrowEvent);
        log.info("Publishing RETURNED event: {}", borrowEvent);
    }
}
