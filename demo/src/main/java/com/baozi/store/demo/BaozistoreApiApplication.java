package com.baozi.store.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BaozistoreApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(BaozistoreApiApplication.class, args);
        System.out.println("=== Baozí Store API iniciada com sucesso! ===");
        System.out.println("Endpoints disponíveis:");
        System.out.println("  - Clientes: http://localhost:8080/api/clientes");
        System.out.println("  - Produtos: http://localhost:8080/api/produtos");
        System.out.println("  - Pedidos:  http://localhost:8080/api/pedidos");
    }
}
