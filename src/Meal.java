public class Meal extends MenuItem {
    public Meal(String code, String name, double price, int stock) {
        super(code, name, price, stock); // Pass values to the parent constructor.
    }

    @Override
    public String getCategory() {
        return "Meal";
    }

    @Override
    public double computePrice(int quantity) {
        return getPrice() * quantity;
    }
}
