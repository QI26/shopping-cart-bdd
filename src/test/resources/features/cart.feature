Feature: Shopping Cart Management
  As a customer
  I want to add/remove items, apply discount codes, and calculate shipping
  So that I know my final order total accurately.

  Background:
    Given the cart is empty

  @smoke
  Scenario: Add one item to the cart
    When the customer adds 1 "Notebook" to the cart
    Then the cart should contain 1 "Notebook"
    And the subtotal should be "$5.00"

  @regression
  Scenario: Add the same item twice increases quantity
    When the customer adds 2 "Pen" to the cart
    And the customer adds 3 "Pen" to the cart
    Then the cart should contain 5 "Pen"
    And the subtotal should be "$10.00"

  @smoke
  Scenario: Remove an item from the cart
    Given the customer adds 1 "Backpack" to the cart
    When the customer removes "Backpack" from the cart
    Then the cart should not contain "Backpack"
    And the subtotal should be "$0.00"

  @smoke
  Scenario: Empty cart total is $0
    Then the subtotal should be "$0.00"
    And the final total should be "$0.00"

  @regression
  Scenario: Subtotal of mixed items using a Data Table
    When the customer adds these items:
      | item     | quantity |
      | Pen      | 2        |
      | Notebook | 3        |
      | Backpack | 1        |
    Then the subtotal should be "$59.00"

  @regression
  Scenario: Shipping charged when discounted subtotal is under $50
    Given the customer adds 1 "Backpack" to the cart
    Then the shipping cost should be "$5.00"
    And the final total should be "$45.00"

  @regression
  Scenario: Shipping is free when discounted subtotal is $50 or more
    Given the customer adds 1 "Headphones" to the cart
    Then the shipping cost should be "$0.00"
    And the final total should be "$60.00"

  @negative
  Scenario: Adding quantity 0 is rejected
    When the customer tries to add 0 "Pen" to the cart
    Then an error message "Quantity must be at least 1" should be shown

  @negative
  Scenario: Adding an eleventh unit of the same item is rejected
    Given the customer adds 10 "Pen" to the cart
    When the customer tries to add 1 "Pen" to the cart
    Then an error message "Maximum 10 of any one item allowed" should be shown

  @negative
  Scenario: Invalid discount code is rejected
    Given the customer adds 1 "Backpack" to the cart
    When the customer applies discount code "BADCODE"
    Then an error message "Invalid code" should be shown

  @regression
  Scenario Outline: Discount codes and $50 shipping boundary
    Given the customer adds <qty> "<item>" to the cart
    When the customer applies discount code "<code>"
    Then the discounted subtotal should be "<discounted>"
    And the shipping cost should be "<shipping>"
    And the final total should be "<total>"

    Examples:
      | item       | qty | code   | discounted | shipping | total   |
      | Backpack   | 1   | SAVE10 | $36.00     | $5.00    | $41.00  |
      | Headphones | 1   | SAVE10 | $54.00     | $0.00    | $54.00  |
      | Pen        | 10  | SAVE10 | $18.00     | $5.00    | $23.00  |
      | Backpack   | 2   | SAVE20 | $80.00     | $0.00    | $80.00  |
      | Headphones | 2   | SAVE20 | $96.00     | $0.00    | $96.00  |
      | Notebook   | 10  | SAVE10 | $45.00     | $5.00    | $50.00  |