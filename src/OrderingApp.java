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

}
