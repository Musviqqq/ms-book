package az.musviq.bookservice.controller;

import az.musviq.bookservice.dto.request.CreateBorrowRequest;
import az.musviq.bookservice.dto.response.BorrowResponse;
import az.musviq.bookservice.service.concrete.BorrowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/borrows")
@RequiredArgsConstructor
@Tag(name = "Borrows API",
        description = "Endpoints for borrowing, returning, and retrieving borrowed books.")
public class BorrowController {
    private final BorrowService borrowService;

    @Operation(summary = "Borrow a book",
            description = "Creates a new borrow record for the specified book.")
    @ApiResponse(responseCode = "201", description = "Book borrowed successfully")
    @PostMapping
    public ResponseEntity<BorrowResponse> create(@Valid @RequestBody CreateBorrowRequest  borrowRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(borrowService.borrowBook(borrowRequest, borrowRequest.getBookId()));
    }

    @Operation(summary = "Return a borrowed book",
            description = "Marks a borrowed book as returned and updates its availability.")
    @ApiResponse(responseCode = "200", description = "Book returned successfully")
    @PostMapping("/{borrowId}/return")
    public ResponseEntity<BorrowResponse> returnBook(@PathVariable Long borrowId, @RequestParam Long userId){
        return ResponseEntity.ok(borrowService.returnBook(borrowId, userId));
    }

    @Operation(summary = "Retrieve user's borrowed books",
            description = "Returns all books currently or previously borrowed by the specified user.")
    @ApiResponse(responseCode = "200", description = "Borrow records retrieved successfully")
    @GetMapping("/my")
    public ResponseEntity<List<BorrowResponse>> getMyBorrows(@RequestParam("userId") Long userId){
        return ResponseEntity.ok(borrowService.getMyBorrows(userId));
    }

    @Operation(summary = "Retrieve all borrow records",
            description = "Returns a paginated list of all borrow records.")
    @ApiResponse(responseCode = "200",
            description = "Borrow records retrieved successfully")
    @GetMapping
    public ResponseEntity<Page<BorrowResponse>> getAllBorrows(Pageable pageable){
        return ResponseEntity.ok(borrowService.getAllBorrows(pageable));
    }

    @Operation(summary = "Retrieve overdue borrow records",
            description = "Returns all borrow records that are overdue.")
    @ApiResponse(responseCode = "200",
            description = "Overdue borrow records retrieved successfully")
    @GetMapping("/overdue")
    public ResponseEntity<List<BorrowResponse>> getOverdueBorrows(){
        return ResponseEntity.ok(borrowService.findOverdueBorrows());
    }


}
