package com.proje.ecommerce.model;

import jakarta.persistence.*;

@Entity
public class Cart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Uygulamanın yeniden başlatılmasında bile aynı sepeti kullanmak için sabit bir ID'ye ihtiyacımız var.
    // Şimdilik sadece tek bir sepetimiz varmış gibi davranacağız.

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}