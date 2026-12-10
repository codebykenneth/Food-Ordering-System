import java.util.Scanner;

public class OrderingApp implements Discountable {
    private static final double DISCOUNT_RATE = 0.10;
    private final Scanner scanner = new Scanner(System.in);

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

    public static void main(String[] args) {
        new OrderingApp().run();
    }

    private void run() {
        try (scanner) {
            boolean running = true;
            while (running) {
                displayMainMenu();
                int choice = readInt("Enter your choice: ");
                switch (choice) {
                    case 1 -> displayMenu();
                    case 2 -> placeOrder();
                    case 0 -> {
                        running = false;
                        System.out.println("Thank you for using the Food Ordering System!");
                    }
                    default -> System.out.println("Invalid menu option. Please choose 0, 1, or 2.");
                }
            }
        }
    }

    private void displayMainMenu() {
        System.out.println("\n========================================");
        System.out.println("          FOOD ORDERING SYSTEM");
        System.out.println("========================================");
        System.out.println("[1] View Menu");
        System.out.println("[2] Place Order");
        System.out.println("[0] Exit");
    }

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

    private void completeOrder(int[] quantities, boolean qualifies) {
        double subtotal = 0.0;
        for (int i = 0; i < quantities.length; i++) {
            if (quantities[i] > 0)
                subtotal += menuItems[i].computePrice(quantities[i]);
        }

        double discount = 0.0;
        if (qualifies) {
            Discountable discountService = this;
            discount = discountService.applyDiscount(subtotal);
        }

        double total = subtotal - discount;

        for (int i = 0; i < quantities.length; i++) {
            if (quantities[i] > 0) menuItems[i].reduceStock(quantities[i]);
        }
        printReceipt(quantities, subtotal, discount, total);
    }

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

    private int findItemIndex(String code) {
        for (int i = 0; i < menuItems.length; i++) {
            if (menuItems[i].getCode().equalsIgnoreCase(code)) return i;
        }
        return -1;
    }

    @Override
    public double applyDiscount(double amount) {
        return amount * DISCOUNT_RATE;
    }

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

    private boolean readYesNo(String prompt) {
        while (true) {
            String answer = readText(prompt).trim();
            if (answer.equalsIgnoreCase("Y")) return true;
            if (answer.equalsIgnoreCase("N")) return false;
            System.out.println("Please enter Y or N.");
        }
    }
}