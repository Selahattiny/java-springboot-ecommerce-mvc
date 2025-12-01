package com.proje.ecommerce.repository;

import com.proje.ecommerce.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Product nesnesini (Product) ve birincil anahtar tipini (Long) belirtiyoruz.
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    // Spring Data JPA, findAll(), findById(), save() gibi metotları otomatik sağlar.
}