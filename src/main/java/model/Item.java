package model;

import java.sql.Timestamp;

public class Item {
    private int id;
    private String itemName;
    private String itemCode;
    private String imagePath;
    private double cost;
    private double wholesalePrice;
    private double retailPrice;
    private double labelPrice;
    private double creditPrice;
    private int categoryId;
    private String categoryName;
    private Timestamp date;
    private String status;
    private boolean isDeleted;

    public boolean isDeleted() {
        return isDeleted;
    }

    public Timestamp getDate() {
        return date;
    }

    public void setDate(Timestamp date) {
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    public double getWholesalePrice() {
        return wholesalePrice;
    }

    public void setWholesalePrice(double wholesalePrice) {
        this.wholesalePrice = wholesalePrice;
    }

    public double getRetailPrice() {
        return retailPrice;
    }

    public void setRetailPrice(double retailPrice) {
        this.retailPrice = retailPrice;
    }

    public double getLabelPrice() {
        return labelPrice;
    }

    public void setLabelPrice(double labelPrice) {
        this.labelPrice = labelPrice;
    }

    public double getCreditPrice() {
        return creditPrice;
    }

    public void setCreditPrice(double creditPrice) {
        this.creditPrice = creditPrice;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public void setDeleted(boolean isDeleted) {
    }
}
