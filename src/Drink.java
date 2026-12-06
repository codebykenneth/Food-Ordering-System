public abstract class Drink extends MenuItem {

    public Drink(String code, String name, double price, int stock) {
        super(code, name, price, stock);
    }

    @Override
    public String getCategory() {
        return "Drink";
    }
}
