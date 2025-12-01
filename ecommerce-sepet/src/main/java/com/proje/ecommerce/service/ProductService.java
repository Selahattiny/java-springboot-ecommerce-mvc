package com.proje.ecommerce.service;

import com.proje.ecommerce.model.Product;
import com.proje.ecommerce.repository.ProductRepository;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Constructor: Örnek ürünleri GÖRSEL URL'leri ile birlikte ekliyoruz.
    @PostConstruct
    public void initializeData() {
        if (productRepository.count() == 0) {
            productRepository.saveAll(List.of(
                    new Product("Laptop", 15000.00, 10, "/images/laptop.jpg"),
                    new Product("Klavye", 800.00, 50, "/images/klavye.jpg"),
                    new Product("Mouse", 450.00, 75, "/images/mouse.jpg"),
                    new Product("Monitör", 6200.00, 20, "/images/monitor.jpg"),
                    new Product("Webcam", 750.00, 30, "/images/webcam.jpg"),
                    new Product("Hoparlör", 1200.00, 45, "/images/hoparlor.jpg"),
                    new Product("Kulaklık", 550.00, 60, "/images/kulaklik.jpg"),
                    new Product("Router", 2100.00, 15, "/images/router.jpg")
            ));
        }
    }

    public List<Product> findAll() { return productRepository.findAll(); }

    public Optional<Product> findById(Long id) { return productRepository.findById(id); }

    public boolean checkStock(Long id, int requestedQuantity) {
        return findById(id)
                .map(product -> product.getStockQuantity() >= requestedQuantity)
                .orElse(false);
    }

    // !!! HATA GİDERME: save() çağrısı eklendi !!!
    public void decreaseStock(Long id, int quantityToDecrease) {
        findById(id).ifPresent(product -> {
            int newStock = product.getStockQuantity() - quantityToDecrease;
            if (newStock >= 0) {
                product.setStockQuantity(newStock);
                productRepository.save(product); // Değişikliği DB'ye kaydet!
            }
        });
    }

    public void increaseStock(Long id, int quantityToIncrease) {
        findById(id).ifPresent(product -> {
            int newStock = product.getStockQuantity() + quantityToIncrease;
            product.setStockQuantity(newStock);
            productRepository.save(product); // Değişikliği DB'ye kaydet!
        });
    }
}