package com.proje.ecommerce.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity // !!! YENİ EKLEME: Bu sınıfın bir veritabanı tablosunu temsil ettiğini belirtir.
public class Product {

    @Id // !!! YENİ EKLEME: id alanının birincil anahtar olduğunu belirtir.
    @GeneratedValue(strategy = GenerationType.IDENTITY) // !!! YENİ EKLEME: ID'nin otomatik artacağını belirtir.
    private Long id;
    private String name;
    private double price;
    private int stockQuantity;
    private String imageUrl;

    // JPA için zorunlu olan boş constructor (yapıcı metot)
    public Product() {
    }

    // Constructor (ID olmadan güncellendi)
    public Product(String name, double price, int stockQuantity, String imageUrl) {
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.imageUrl = imageUrl;
    }

    // Getter ve Setter Metotları (Değişmedi, ama burada tam liste)
    public Long getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStockQuantity() { return stockQuantity; }
    public String getImageUrl() { return imageUrl; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }
    public void setId(Long id) { this.id = id; } // ID setter'ı eklendi
    public void setName(String name) { this.name = name; } // Diğer setter'lar eklendi
    public void setPrice(double price) { this.price = price; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}