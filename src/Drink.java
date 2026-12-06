
public abstract class Drink extends MenuItem {

    private static final double CONTAINER_FEE_PER_DRINK = 2.00;

    public Drink(String code, String name, double price, int stock) {
        super(code, name, price, stock);
    }

    @Override
    public String getCategory() {
        return "Drink";
    }
}
