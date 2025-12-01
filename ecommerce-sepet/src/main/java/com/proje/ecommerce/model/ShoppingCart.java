package com.proje.ecommerce.model;

import java.util.List;
import java.util.Optional;

// Bu sınıf, persistent mimaride sadece geriye dönük uyumluluk ve basit getterlar için tutulur.
public class ShoppingCart {

    // Bu liste artık kullanılmıyor, DB'den çekiliyor.
    private List<CartItem> items;

    public ShoppingCart() {
    }

    // Bu metotlar artık CartController'da çağrılmıyor, ancak eski kodunuzun temizlenmesi için burada olmalı.
    // addProduct, removeProduct, increaseQuantity, decreaseQuantity vb. metotları buradan kaldırılmıştır.

    // Geriye dönük uyumluluk için temel getterlar:
    public List<CartItem> getItems() {
        return items;
    }

    // Bu sınıf, CartService ile entegre edildiği için kendisi fiyat hesaplamaz.
}