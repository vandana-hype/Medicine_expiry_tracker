public class Medicine {
    private int id;
    private String name;
    private String manufacturer;
    private String batchNo;
    private String expiryDate; // yyyy-MM-dd
    private int quantity;
    private double price;

    public Medicine(int id, String name, String manufacturer, String batchNo, String expiryDate, int quantity, double price) {
        this.id = id;
        this.name = name;
        this.manufacturer = manufacturer;
        this.batchNo = batchNo;
        this.expiryDate = expiryDate;
        this.quantity = quantity;
        this.price = price;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getManufacturer() { return manufacturer; }
    public String getBatchNo() { return batchNo; }
    public String getExpiryDate() { return expiryDate; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
}
