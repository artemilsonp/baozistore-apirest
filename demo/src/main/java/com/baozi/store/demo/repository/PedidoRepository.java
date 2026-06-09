package com.baozi.store.demo.repository;

import com.baozi.store.demo.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    
    List<Pedido> findByClienteId(Long clienteId);
    
    List<Pedido> findByProdutoId(Long produtoId);
    
    @Query("SELECT p FROM Pedido p WHERE p.clienteId = :clienteId ORDER BY p.dataPedido DESC")
    List<Pedido> findUltimosPedidosPorCliente(@Param("clienteId") Long clienteId);
}