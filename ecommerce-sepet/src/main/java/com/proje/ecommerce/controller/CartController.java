package com.proje.ecommerce.controller;

import com.proje.ecommerce.model.CartItem;
import com.proje.ecommerce.service.CartService;
import com.proje.ecommerce.service.ProductService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final ProductService productService;
    private final CartService cartService;

    public CartController(ProductService productService, CartService cartService) {
        this.productService = productService;
        this.cartService = cartService;
    }

    @GetMapping
    public String viewCart(Model model) {
        List<CartItem> items = cartService.getCartItems();
        model.addAttribute("cartItems", items);
        model.addAttribute("totalPrice", cartService.getTotalPrice());
        return "cart";
    }

    // --- ÜRÜN EKLEME (ADD) ---
    @PostMapping("/add")
    public String addToCart(@RequestParam Long productId,
                            RedirectAttributes redirectAttributes) {

        int quantityToAdd = 1;
        Optional<CartItem> existingItemOpt = cartService.findItemInCart(productId);
        int currentQuantityInCart = existingItemOpt.map(CartItem::getQuantity).orElse(0);

        if (productService.checkStock(productId, currentQuantityInCart + quantityToAdd)) {

            productService.findById(productId).ifPresent(product -> {
                cartService.addProductToCart(product, quantityToAdd);
                // !!! HATA GİDERME: Stok azaltma çağrısı burada yapılmalı !!!
                productService.decreaseStock(productId, quantityToAdd);
                redirectAttributes.addFlashAttribute("message", product.getName() + " sepete eklendi.");
            });

        } else {
            redirectAttributes.addFlashAttribute("error", "Ürünün stoğu yetersiz! Maksimum miktara ulaştınız.");
        }

        return "redirect:/products";
    }

    // --- MİKTAR ARTIRMA (INCREASE) ---
    @PostMapping("/increase")
    public String increaseItemQuantity(@RequestParam Long productId,
                                       RedirectAttributes redirectAttributes) {

        Optional<CartItem> itemOpt = cartService.findItemInCart(productId);
        int currentQuantity = itemOpt.map(CartItem::getQuantity).orElse(0);

        if (productService.checkStock(productId, currentQuantity + 1)) {
            cartService.increaseQuantity(productId);
            productService.decreaseStock(productId, 1);
        } else {
            redirectAttributes.addFlashAttribute("error", "Stok limitine ulaşıldı, daha fazla eklenemez.");
        }

        return "redirect:/cart";
    }

    // --- MİKTAR AZALTMA (DECREASE) ---
    @PostMapping("/decrease")
    public String decreaseItemQuantity(@RequestParam Long productId) {

        int quantityReturned = cartService.decreaseQuantity(productId);

        if (quantityReturned > 0) {
            productService.increaseStock(productId, 1);
        }

        return "redirect:/cart";
    }

    // --- ÜRÜN KALDIRMA (REMOVE) ---
    @PostMapping("/remove")
    public String removeFromCart(@RequestParam Long productId,
                                 RedirectAttributes redirectAttributes) {

        int quantityToReturn = cartService.removeItemFromCart(productId);

        if (quantityToReturn > 0) {
            productService.increaseStock(productId, quantityToReturn);
        }

        redirectAttributes.addFlashAttribute("message", "Ürün sepetten kaldırıldı ve stok güncellendi!");

        return "redirect:/cart";
    }

    // --- SEPETİ TEMİZLE ---
    @Transactional
    @PostMapping("/clear")
    public String clearCart(RedirectAttributes redirectAttributes) {

        List<CartItem> itemsToReturn = cartService.clearCart();

        for (com.proje.ecommerce.model.CartItem item : itemsToReturn) {
            productService.increaseStock(item.getProduct().getId(), item.getQuantity());
        }

        redirectAttributes.addFlashAttribute("message", "Sepetiniz başarıyla temizlendi ve stok güncellendi!");

        return "redirect:/products";
    }
}