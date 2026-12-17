package shop;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Cart {
    private static final Map<String, Double> CATALOG = Map.of(
            "Pen", 2.0,
            "Notebook", 5.0,
            "Backpack", 40.0,
            "Headphones", 60.0
    );

    private final Map<String, Integer> items = new HashMap<>();
    private String discountCode = null;

    public void addItem(String item, int quantity) {
        if (!CATALOG.containsKey(item)) {
            throw new IllegalArgumentException("Unknown item: " + item);
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        int newQty = items.getOrDefault(item, 0) + quantity;
        if (newQty > 10) {
            throw new IllegalArgumentException("Maximum 10 of any one item allowed");
        }
        items.put(item, newQty);
    }

    public void removeItem(String item) {
        items.remove(item);
    }

    public int getQuantity(String item) {
        return items.getOrDefault(item, 0);
    }

    public boolean containsItem(String item) {
        return items.containsKey(item);
    }

    public void applyDiscountCode(String code) {
        if ("SAVE10".equals(code)) {
            this.discountCode = code;
        } else if ("SAVE20".equals(code)) {
            if (getSubtotal() < 100.0) {
                throw new IllegalArgumentException("SAVE20 requires a subtotal of $100 or more");
            }
            this.discountCode = code;
        } else {
            throw new IllegalArgumentException("Invalid code");
        }
    }

    public double getSubtotal() {
        double sum = 0.0;
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            sum += CATALOG.get(entry.getKey()) * entry.getValue();
        }
        return sum;
    }

    public double getDiscountedSubtotal() {
        double subtotal = getSubtotal();
        if ("SAVE10".equals(discountCode)) {
            return subtotal * 0.90;
        } else if ("SAVE20".equals(discountCode) && subtotal >= 100.0) {
            return subtotal * 0.80;
        }
        return subtotal;
    }

    public double getShippingCost() {
        double discounted = getDiscountedSubtotal();
        if (discounted == 0.0) {
            return 0.0;
        }
        return discounted >= 50.0 ? 0.0 : 5.0;
    }

    public double getFinalTotal() {
        return getDiscountedSubtotal() + getShippingCost();
    }

    public void clear() {
        items.clear();
        discountCode = null;
    }

    public Map<String, Integer> getItems() {
        return Collections.unmodifiableMap(items);
    }
}