package model;

public class InvoiceItem {
    private int id;
    private int invoiceId;
    private int itemId;
    private int quantity;
    private double price;
    private double total;
    private String itemName;

    public InvoiceItem() {}


    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public int getInvoiceId() { return invoiceId; }
    public void setInvoiceId(int invoiceId) { this.invoiceId = invoiceId; }

    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
}
