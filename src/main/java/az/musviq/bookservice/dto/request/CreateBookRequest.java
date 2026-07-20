package az.musviq.bookservice.dto.request;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CreateBookRequest {

    @NotBlank(message = "Title can not be blank")
    @Size(max = 255)
    private String title;

    @NotBlank(message = "Author can not be blank")
    @Size(max = 150)
    private String author;

    @NotBlank(message = "Isbn can not be blank")
    @Size(max = 20)
    private String isbn;

    @Size(max = 1000)
    private String description;

    @NotNull(message = "Category can not be null")
    private Long categoryId;

    @NotNull
    @Positive
    private Integer totalCopies;

    @Min(0)
    private Integer publishedYear;

    @Min(0)
    private Integer availableCopies;

}
