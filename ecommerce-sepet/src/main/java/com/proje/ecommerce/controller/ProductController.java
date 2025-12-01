package com.proje.ecommerce.controller;

import com.proje.ecommerce.model.Product;
import com.proje.ecommerce.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/")
public class ProductController {

    private final ProductService productService;

    // Constructor Injection (ProductService'i doğru şekilde enjekte eder)
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/products")
    public String listProducts(Model model) {
        List<Product> products = productService.findAll();
        model.addAttribute("products", products);
        return "products";
    }

    // Kök dizine gelen isteği /products'a yönlendirir.
    @GetMapping("/")
    public String redirectToProducts() {
        return "redirect:/products";
    }
}