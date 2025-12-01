package com.proje.ecommerce.service;

import com.proje.ecommerce.model.Cart;
import com.proje.ecommerce.model.CartItem;
import com.proje.ecommerce.model.Product;
import com.proje.ecommerce.repository.CartItemRepository;
import com.proje.ecommerce.repository.CartRepository;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductService productService;

    // Test amaçlı, uygulamadaki tek sepetin ID'si
    private static final Long SINGLE_CART_ID = 1L;

    public CartService(CartRepository cartRepository, CartItemRepository cartItemRepository, ProductService productService) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productService = productService;
    }

    /**
     * Uygulama başladığında veritabanında tek bir sepetin varlığını garantiler.
     */
    @PostConstruct
    public void ensureSingleCartExists() {
        if (cartRepository.count() == 0) {
            Cart cart = new Cart();
            cartRepository.save(cart);
        }
    }

    // ---- Sepet Erişim Metotları ----

    // Kalıcı sepet nesnesini veritabanından çeker
    public Cart getOrCreateSingleCart() {
        // PostConstruct'ta oluşturulduğu için güvenle çağırabiliriz.
        return cartRepository.findById(SINGLE_CART_ID).orElseGet(() -> {
            Cart newCart = new Cart();
            newCart.setId(SINGLE_CART_ID); // Test amaçlı sabit ID
            return cartRepository.save(newCart);
        });
    }

    // Kalıcı sepetin tüm ürünlerini veritabanından çeker
    public List<CartItem> getCartItems() {
        Cart cart = getOrCreateSingleCart();
        return cartItemRepository.findAllByCart(cart);
    }

    // Sepet toplam fiyatını hesaplar
    public double getTotalPrice() {
        return getCartItems().stream().mapToDouble(CartItem::getTotalPrice).sum();
    }

    public Optional<CartItem> findItemInCart(Long productId) {
        return cartItemRepository.findByCartAndProductId(getOrCreateSingleCart(), productId);
    }

    // ---- Sepet İşlem Metotları ----

    @Transactional
    public void addProductToCart(Product product, int quantity) {
        Cart cart = getOrCreateSingleCart();
        Optional<CartItem> existingItemOpt = findItemInCart(product.getId());

        if (existingItemOpt.isPresent()) {
            CartItem item = existingItemOpt.get();
            item.setQuantity(item.getQuantity() + quantity);
            cartItemRepository.save(item);
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            cartItemRepository.save(newItem);
        }
    }

    @Transactional
    public int removeItemFromCart(Long productId) {
        Cart cart = getOrCreateSingleCart();
        Optional<CartItem> itemOpt = findItemInCart(productId);

        if (itemOpt.isPresent()) {
            CartItem item = itemOpt.get();
            int quantityToReturn = item.getQuantity();
            cartItemRepository.delete(item);
            return quantityToReturn;
        }
        return 0;
    }

    @Transactional
    public void increaseQuantity(Long productId) {
        findItemInCart(productId).ifPresent(item -> {
            item.setQuantity(item.getQuantity() + 1);
            cartItemRepository.save(item);
        });
    }

    @Transactional
    public int decreaseQuantity(Long productId) {
        Optional<CartItem> itemOpt = findItemInCart(productId);
        int quantityToReturn = 0;

        if (itemOpt.isPresent()) {
            CartItem item = itemOpt.get();
            if (item.getQuantity() > 1) {
                item.setQuantity(item.getQuantity() - 1);
                cartItemRepository.save(item);
                quantityToReturn = 1;
            } else {
                cartItemRepository.delete(item); // 1'den 0'a düşerse sil
                quantityToReturn = 1;
            }
        }
        return quantityToReturn;
    }

    @Transactional
    public List<CartItem> clearCart() {
        Cart cart = getOrCreateSingleCart();
        List<CartItem> items = getCartItems();
        cartItemRepository.deleteByCart(cart);
        return items;
    }
}