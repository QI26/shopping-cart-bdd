package steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.ParameterType;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import shop.Cart;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class CartSteps {
    private final World world;

    public CartSteps(World world) {
        this.world = world;
    }

    @ParameterType("\\$?([0-9]+\\.[0-9]{2})")
    public Double money(String amount) {
        return Double.parseDouble(amount.replace("$", ""));
    }

    @Given("the cart is empty")
    public void theCartIsEmpty() {
        world.cart = new Cart();
        world.caughtException = null;
    }

    @When("the customer adds {int} {string} to the cart")
    public void theCustomerAddsToTheCart(int qty, String item) {
        world.cart.addItem(item, qty);
    }

    @When("the customer tries to add {int} {string} to the cart")
    public void theCustomerTriesToAddToTheCart(int qty, String item) {
        try {
            world.cart.addItem(item, qty);
        } catch (Exception e) {
            world.caughtException = e;
        }
    }

    @When("the customer adds these items:")
    public void theCustomerAddsTheseItems(DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps(String.class, String.class);

        for (Map<String, String> row : rows) {
            String item = row.get("item");
            int qty = Integer.parseInt(row.get("quantity"));
            world.cart.addItem(item, qty);
        }
    }

    @When("the customer removes {string} from the cart")
    public void theCustomerRemovesFromTheCart(String item) {
        world.cart.removeItem(item);
    }

    @When("the customer applies discount code {string}")
    public void theCustomerAppliesDiscountCode(String code) {
        try {
            world.cart.applyDiscountCode(code);
        } catch (Exception e) {
            world.caughtException = e;
        }
    }

    @Then("the cart should contain {int} {string}")
    public void theCartShouldContain(int expectedQty, String item) {
        assertEquals(expectedQty, world.cart.getQuantity(item));
    }

    @Then("the cart should not contain {string}")
    public void theCartShouldNotContain(String item) {
        assertFalse(world.cart.containsItem(item));
    }

    @Then("the subtotal should be \"{money}\"")
    public void theSubtotalShouldBe(Double expected) {
        assertEquals(expected, world.cart.getSubtotal(), 0.001);
    }

    @Then("the discounted subtotal should be \"{money}\"")
    public void theDiscountedSubtotalShouldBe(Double expected) {
        assertEquals(expected, world.cart.getDiscountedSubtotal(), 0.001);
    }

    @Then("the shipping cost should be \"{money}\"")
    public void theShippingCostShouldBe(Double expected) {
        assertEquals(expected, world.cart.getShippingCost(), 0.001);
    }

    @Then("the final total should be \"{money}\"")
    public void theFinalTotalShouldBe(Double expected) {
        assertEquals(expected, world.cart.getFinalTotal(), 0.001);
    }

    @Then("an error message {string} should be shown")
    public void anErrorMessageShouldBeShown(String expectedMessage) {
        assertNotNull(world.caughtException, "Expected an exception to be thrown");
        assertEquals(expectedMessage, world.caughtException.getMessage());
    }
}
