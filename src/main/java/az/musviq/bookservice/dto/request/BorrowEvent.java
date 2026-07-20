package az.musviq.bookservice.dto.request;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BorrowEvent {

    private Long borrowId;
    private Long userId;
    private Long bookId;
    private String bookTitle;
    private String eventType;
    private LocalDateTime timestamp;

}
