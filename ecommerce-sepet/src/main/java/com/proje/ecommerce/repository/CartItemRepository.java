package com.proje.ecommerce.repository;

import com.proje.ecommerce.model.Cart;
import com.proje.ecommerce.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    // Sepet ID'sine göre tüm ürünleri getiren özel metot
    List<CartItem> findAllByCart(Cart cart);

    // Sepet ID'sine ve Ürün ID'sine göre tek bir ürünü getiren özel metot
    Optional<CartItem> findByCartAndProductId(Cart cart, Long productId);

    // Sepete göre tüm ürünleri silmek için
    void deleteByCart(Cart cart);
}