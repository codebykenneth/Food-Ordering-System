import java.util.Scanner;

/**
 * STEP 5: MAIN APPLICATION
 * I created this class to connect the menu, ordering process, calculations,
 * discount, stock update, input validation and receipt.
 *
 * INTERFACE: implements Discountable means this class provides the
 * applyDiscount() method required by the interface.
 */
public class OrderingApp implements Discountable {
    private static final double DISCOUNT_RATE = 0.10;
    private final Scanner scanner = new Scanner(System.in);

    /**
     * STEP 6: PRELOADED MENU ARRAY
     * I use MenuItem[] to store 8 items. It can store Meal and Drink objects
     * because both inherit from MenuItem. This is also polymorphism.
     */
    private final MenuItem[] menuItems = {
        new Meal("M01", "Burger", 50.00, 20),
        new Meal("M02", "Fried Chicken", 85.00, 15),
        new Meal("M03", "Siomai Rice", 60.00, 20),
        new Meal("M04", "Spaghetti", 55.00, 12),
        new Meal("M05", "Fries", 40.00, 15),
        new Drink("D01", "Iced Tea", 25.00, 30),
        new Drink("D02", "Bottled Water", 20.00, 25),
        new Drink("D03", "Soft Drink", 30.00, 20)
    };

    // STEP 7: Java starts the application in main().
    public static void main(String[] args) {
        new OrderingApp().run();
    }

    // A loop keeps returning the user to the main menu after each action.
    private void run() {
        boolean running = true;
        while (running) {
            displayMainMenu();
            int choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1: displayMenu(); break;
                case 2: placeOrder(); break;
                case 0:
                    running = false;
                    System.out.println("Thank you for using the Food Ordering System!");
                    break;
                default:
                    System.out.println("Invalid menu option. Please choose 0, 1, or 2.");
            }
        }
        scanner.close();
    }

    // STEP 8: Required main menu: View Menu, Place Order and Exit.
    private void displayMainMenu() {
        System.out.println("\n========================================");
        System.out.println("          FOOD ORDERING SYSTEM");
        System.out.println("========================================");
        System.out.println("[1] View Menu");
        System.out.println("[2] Place Order");
        System.out.println("[0] Exit");
    }

    // STEP 9: Display code, name, category, price and remaining stock.
    private void displayMenu() {
        System.out.printf("%-6s %-20s %-10s %12s %8s%n",
                "Code", "Item", "Category", "Price (PHP)", "Stock");
        for (MenuItem item : menuItems) {
            // Java calls the correct getCategory() for each actual item type.
            System.out.printf("%-6s %-20s %-10s %12.2f %8d%n",
                    item.getCode(), item.getName(), item.getCategory(),
                    item.getPrice(), item.getStock());
        }
    }

    /**
     * STEP 10: PLACE AN ORDER
     * quantities[] stores the number ordered for each menu item. Its index
     * matches the same item's index in menuItems, allowing several items
     * in one order.
     */
    private void placeOrder() {
        int[] quantities = new int[menuItems.length];
        boolean hasItems = false;
        displayMenu();
        System.out.println("Enter item codes. Enter 0 when finished.");

        while (true) {
            String code = readText("Item code (or 0 to finish): ").trim();
            if (code.equals("0")) break;

            int index = findItemIndex(code);
            if (index == -1) {
                System.out.println("Item code not found. Please try again.");
                continue;
            }

            MenuItem selected = menuItems[index];
            int quantity = readInt("Quantity for " + selected.getName() + ": ");
            if (quantity < 1) {
                System.out.println("Quantity must be at least 1.");
                continue;
            }

            int combined = quantities[index] + quantity;
            if (combined > selected.getStock()) {
                System.out.println("Not enough stock. Available: " + selected.getStock());
                continue;
            }

            quantities[index] = combined;
            hasItems = true;
            System.out.println(selected.getName() + " added.");
        }

        if (!hasItems) {
            System.out.println("Your order is empty. No transaction was made.");
            return;
        }

        printOrderPreview(quantities);
        String confirm = readText("Confirm this order? (Y/N): ").trim();
        if (!confirm.equalsIgnoreCase("Y")) {
            // A canceled order does not change stock.
            System.out.println("Order canceled. Stock has not been changed.");
            return;
        }

        boolean qualifies = readYesNo("Does the customer qualify for a 10% discount? (Y/N): ");
        completeOrder(quantities, qualifies);
    }

    // Show the customer the selected items and line prices before confirmation.
    private void printOrderPreview(int[] quantities) {
        System.out.println("\nORDER SUMMARY");
        for (int i = 0; i < quantities.length; i++) {
            if (quantities[i] > 0) {
                System.out.printf("%-20s %5d %12.2f%n",
                        menuItems[i].getName(), quantities[i],
                        menuItems[i].computePrice(quantities[i]));
            }
        }
    }

    /**
     * STEP 11: CALCULATE TOTAL, DISCOUNT AND STOCK
     * computePrice() is called through MenuItem references. The Meal or Drink
     * implementation runs automatically: this demonstrates polymorphism.
     */
    private void completeOrder(int[] quantities, boolean qualifies) {
        double subtotal = 0.0;
        for (int i = 0; i < quantities.length; i++) {
            if (quantities[i] > 0)
                subtotal += menuItems[i].computePrice(quantities[i]);
        }

        double discount = 0.0;
        if (qualifies) {
            // STEP 12: Call the discount through a Discountable reference.
            Discountable discountService = this;
            discount = discountService.applyDiscount(subtotal);
        }

        double total = subtotal - discount;

        // Stock is reduced only after the customer confirms the order.
        for (int i = 0; i < quantities.length; i++) {
            if (quantities[i] > 0) menuItems[i].reduceStock(quantities[i]);
        }
        printReceipt(quantities, subtotal, discount, total);
    }

    // STEP 13: Receipt shows each item, quantity, line total and final totals.
    private void printReceipt(int[] quantities, double subtotal,
                              double discount, double total) {
        System.out.println("\n================ FOOD RECEIPT ================");
        for (int i = 0; i < quantities.length; i++) {
            if (quantities[i] > 0) {
                System.out.printf("%-20s %5d %12.2f%n",
                        menuItems[i].getName(), quantities[i],
                        menuItems[i].computePrice(quantities[i]));
            }
        }
        System.out.printf("Subtotal:       PHP %10.2f%n", subtotal);
        System.out.printf("Discount:       PHP %10.2f%n", discount);
        System.out.printf("TOTAL:          PHP %10.2f%n", total);
        System.out.println("===============================================");
    }

    // Search the menu and return its index, or -1 when the code is unknown.
    private int findItemIndex(String code) {
        for (int i = 0; i < menuItems.length; i++) {
            if (menuItems[i].getCode().equalsIgnoreCase(code)) return i;
        }
        return -1;
    }

    // STEP 14: Implement the interface's 10% discount calculation.
    @Override
    public double applyDiscount(double amount) {
        return amount * DISCOUNT_RATE;
    }

    /**
     * INPUT VALIDATION:
     * try-catch prevents letters from crashing the program when a number
     * is expected. The loop asks again until a valid integer is entered.
     */
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    private String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    // Accept only Y or N for the discount question.
    private boolean readYesNo(String prompt) {
        while (true) {
            String answer = readText(prompt).trim();
            if (answer.equalsIgnoreCase("Y")) return true;
            if (answer.equalsIgnoreCase("N")) return false;
            System.out.println("Please enter Y or N.");
        }
    }
}
