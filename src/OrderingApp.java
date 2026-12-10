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

}
