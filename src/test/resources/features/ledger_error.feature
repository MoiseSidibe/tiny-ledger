Feature: Ledger API error handling

  Background:
    Given a customer with ID "123e4567-e89b-12d3-a456-426614174001"

  Scenario: Reject withdrawal due to insufficient balance
    When the customer adds a "WITHDRAW" transaction of amount 50.00
    Then the response status should be 400
    And the error message should contain "Insufficient balance"

  Scenario: Reject deposit due to negative amount
    When the customer adds a "DEPOSIT" transaction of amount -50.00
    Then the response status should be 400
    And the error message should contain "amount - must be greater than 0"
