Feature: Ledger API handles transactions and balance correctly

  Background:
    Given a customer with ID "123e4567-e89b-12d3-a456-426614174000"

  Scenario: Multiple transactions update balance and transaction history correctly
    When the customer adds a "DEPOSIT" transaction of amount 200.00
    Then the balance should be 200.00
    And the transaction history should include 1 transaction:
      | index | type    | amount |
      | 0     | DEPOSIT | 200.00 |

    When the customer adds a "WITHDRAW" transaction of amount 50.00
    Then the balance should be 150.00
    And the transaction history should include 2 transactions:
      | index | type     | amount |
      | 0     | WITHDRAW | 50.00  |
      | 1     | DEPOSIT  | 200.00 |

    When the customer adds a "DEPOSIT" transaction of amount 25.50
    Then the balance should be 175.50
    And the transaction history should include 3 transactions:
      | index | type     | amount |
      | 0     | DEPOSIT  | 25.50  |
      | 1     | WITHDRAW | 50.00  |
      | 2     | DEPOSIT  | 200.00 |