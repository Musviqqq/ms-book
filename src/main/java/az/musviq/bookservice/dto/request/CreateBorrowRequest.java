package az.musviq.bookservice.dto.request;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CreateBorrowRequest {

    @NotNull(message = "Book id is required")
    private Long bookId;

    @NotNull(message = "User id is required")
    private Long userId;
}
