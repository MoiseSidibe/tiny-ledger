package com.tinyledger.api;

import com.tinyledger.model.*;
import com.tinyledger.service.LedgerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Deque;
import java.util.UUID;

@RestController
@RequestMapping("/api/ledger")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Ledger", description = "Manage customer transactions and balances")
public class LedgerController {

    private final LedgerService ledgerService;

    @Operation(
            summary = "Add a transaction",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Deposit Example",
                                    value = """
                                                {
                                                  "customerId": "a3b0ec1d-7e70-44e2-87ed-d9d925dbe325",
                                                  "amount": 100.00,
                                                  "type": "DEPOSIT"
                                                }
                                            """
                            )
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Transaction accepted"),
                    @ApiResponse(responseCode = "400", description = "Invalid request or insufficient balance"),
                    @ApiResponse(responseCode = "500", description = "Unexpected server error")
            }
    )
    @PostMapping("/transactions")
    public ResponseEntity<Void> addTransaction(
            @RequestBody @Valid TransactionRequest transactionRequest) {
        log.info("Adding transaction: {}", transactionRequest);
        ledgerService.addTransaction(transactionRequest);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Get all transactions for a customer",
            responses = {
                    @ApiResponse(responseCode = "200", description = "List of transactions")
            }
    )
    @GetMapping("/{customerId}/transactions")
    public ResponseEntity<Deque<Transaction>> getTransactions(
            @Parameter(
                    description = "Customer ID",
                    example = "a3b0ec1d-7e70-44e2-87ed-d9d925dbe325"
            )
            @PathVariable UUID customerId) {
        log.info("Retrieving transactions for customerId: {}", customerId);
        return ResponseEntity.ok(ledgerService.getTransactions(customerId));
    }

    @Operation(
            summary = "Get current balance for a customer",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Current balance")
            }
    )
    @GetMapping("/{customerId}/balance")
    public ResponseEntity<Balance> getBalance(
            @Parameter(
                    description = "Customer ID",
                    example = "a3b0ec1d-7e70-44e2-87ed-d9d925dbe325"
            )
            @PathVariable UUID customerId) {
        log.info("Retrieving balance for customerId: {}", customerId);
        return ResponseEntity.ok(ledgerService.getBalance(customerId));
    }
}