package com.tinyledger.component.steps;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tinyledger.component.model.TransactionRow;
import com.tinyledger.exception.LedgerError;
import com.tinyledger.model.*;
import io.cucumber.java.DataTableType;
import io.cucumber.java.en.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@ContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LedgerStepDefinitions {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate = new RestTemplate();
    @LocalServerPort
    private int port;
    private UUID customerId;
    private ResponseEntity<String> errorResponse = null;

    @Given("a customer with ID {string}")
    public void a_customer_with_id(String customerIdStr) {
        customerId = UUID.fromString(customerIdStr);
    }

    @When("the customer adds a {string} transaction of amount {double}")
    public void theCustomerAddsATransaction(String type, double amount) throws Exception {
        TransactionRequest request = new TransactionRequest(customerId, BigDecimal.valueOf(amount), TransactionType.valueOf(type));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(request), headers);
        try {
            restTemplate.postForEntity(getApiUrl() + "transactions", entity, Void.class);
        } catch (HttpClientErrorException e) {
            errorResponse = new ResponseEntity<>(e.getResponseBodyAsString(), e.getStatusCode());
        }
    }

    @Then("the balance should be {double}")
    public void theBalanceShouldBe(double expectedBalance) {
        ResponseEntity<Balance> response = restTemplate.getForEntity(
                getApiUrl() + customerId + "/balance",
                Balance.class
        );
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(BigDecimal.valueOf(expectedBalance), response.getBody().balance());
    }

    @And("the transaction history should include {int} transaction:")
    @And("the transaction history should include {int} transactions:")
    public void theTransactionHistoryShouldInclude(int expectedCount, List<TransactionRow> expectedRows) {
        ResponseEntity<List<Transaction>> transactionsResponse = restTemplate.exchange(
                getApiUrl() + customerId + "/transactions",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                });

        assertEquals(HttpStatus.OK, transactionsResponse.getStatusCode());
        List<Transaction> transactions = transactionsResponse.getBody();
        assertNotNull(transactions);
        assertEquals(expectedCount, transactions.size());

        for (TransactionRow row : expectedRows) {
            Transaction actual = transactions.get(row.index());
            assertEquals(row.type(), actual.type(), "Type mismatch at index " + row.index());
            assertEquals(0, row.amount().compareTo(actual.amount()), "Amount mismatch at index " + row.index());
        }
    }

    @Then("the response status should be {int}")
    public void the_response_status_should_be(int expectedStatusCode) {
        assertNotNull(errorResponse, "Expected an error response but got none");
        assertEquals(expectedStatusCode, errorResponse.getStatusCode().value());
    }

    @Then("the error message should contain {string}")
    public void the_error_message_should_contain(String expectedMessageFragment) throws Exception {
        assertNotNull(errorResponse, "Expected an error response but got none");
        LedgerError error = objectMapper.readValue(errorResponse.getBody(), LedgerError.class);

        assertTrue(error.message().contains(expectedMessageFragment),
                "Expected message to contain: " + expectedMessageFragment + ", but was: " + error.message());
    }

    @DataTableType
    public TransactionRow mapTransactionRow(Map<String, String> row) {
        return new TransactionRow(
                Integer.parseInt(row.get("index")),
                TransactionType.valueOf(row.get("type")),
                new BigDecimal(row.get("amount")));
    }

    private String getApiUrl() {
        return "http://localhost:" + port + "/api/ledger/";
    }
}