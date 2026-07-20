package az.musviq.bookservice.model.enums;


import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@RequiredArgsConstructor
@Getter
@ToString
public enum ErrorEnums {
    CATEGORY_001("Category not found with this id"),
    BOOK_001("Book not found with this id"),
    BORROW_001("Borrow not found with this id"),
    BORROW_002("Borrow is not belong this user"),
    VALIDATION_001("Validation error has occurred"),
    INVALID("Process is not correct.Please repeat again");


    private final String message;
}
