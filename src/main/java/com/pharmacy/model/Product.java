package com.pharmacy.model;

public class Product {
    private int id;
    private String name;
    private int categoryId;
    private String categoryName;
    private String manufacturer;
    private String composition;
    private int expirationDays;
    private double price;
    private int criticalQuantity;
    private int totalQuantity;

    // Конструкторы, геттеры и сеттеры
    public Product() {}

    public Product(int id, String name, String categoryName, String manufacturer,
                   String composition, int expirationDays, double price, int totalQuantity) {
        this.id = id;
        this.name = name;
        this.categoryName = categoryName;
        this.manufacturer = manufacturer;
        this.composition = composition;
        this.expirationDays = expirationDays;
        this.price = price;
        this.totalQuantity = totalQuantity;
    }

    // Геттеры
    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategoryName() { return categoryName; }
    public String getManufacturer() { return manufacturer; }
    public String getComposition() { return composition; }
    public int getExpirationDays() { return expirationDays; }
    public double getPrice() { return price; }
    public int getTotalQuantity() { return totalQuantity; }

    // Сеттеры
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public void setComposition(String composition) { this.composition = composition; }
    public void setExpirationDays(int expirationDays) { this.expirationDays = expirationDays; }
    public void setPrice(double price) { this.price = price; }
    public void setTotalQuantity(int totalQuantity) { this.totalQuantity = totalQuantity; }
}