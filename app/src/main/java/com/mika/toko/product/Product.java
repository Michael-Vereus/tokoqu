package com.mika.toko.product;

public class Product {
    private String kode;
    private String name;
    private String category;
    private double harga;
    private int stock;

    public Product() {}

    public Product(String kode, String name, String category, double harga, int stock) {
        this.kode = kode;
        this.name = name;
        this.category = category;
        this.harga = harga;
        this.stock = stock;
    }

    public String getKode() { return kode; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getHarga() { return harga; }
    public int getStock() { return stock; }

    public void setKode(String kode) { this.kode = kode; }
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setHarga(double harga) { this.harga = harga; }
    public void setStock(int stock) { this.stock = stock; }
}