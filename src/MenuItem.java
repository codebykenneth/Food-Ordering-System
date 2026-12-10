public abstract class MenuItem {
    private final String code;
    private final String name;
    private final double price;
    private int stock;

    public MenuItem(String code, String name, double price, int stock) {
        this.code = code;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public void reduceStock(int quantity) {
        if (quantity > 0 && quantity <= stock) {
            stock -= quantity;
        }
    }

    public abstract String getCategory();

    public abstract double computePrice(int quantity);
}
