package cafemanagement;

public class OrderItem {
    private String name;
    private double price;
    private int    quantity;

    public OrderItem(String name, double price, int quantity) {
        this.name     = name;
        this.price    = price;
        this.quantity = quantity;
    }

    public String getName()     { return name;            }
    public double getPrice()    { return price;           }
    public int    getQuantity() { return quantity;        }
    public double getSubtotal() { return price * quantity;}

    @Override
    public String toString() {
        return name + " x" + quantity + " = Rs." + String.format("%.2f", getSubtotal());
    }
}
