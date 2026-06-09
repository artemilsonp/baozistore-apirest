package com.baozi.store.demo.controller;

import com.baozi.store.demo.model.Pedido;
import com.baozi.store.demo.model.Cliente;
import com.baozi.store.demo.model.Produto;
import com.baozi.store.demo.repository.PedidoRepository;
import com.baozi.store.demo.repository.ClienteRepository;
import com.baozi.store.demo.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "*")
public class PedidoController {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    // POST - Criar pedido
    @PostMapping
    public ResponseEntity<Pedido> criarPedido(@RequestBody Pedido pedido) {
        try {
            // Verificar se cliente existe
            if (!clienteRepository.existsById(pedido.getClienteId())) {
                return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
            }
            
            // Verificar se produto existe
            java.util.Optional<Produto> produtoOpt = produtoRepository.findById(pedido.getProdutoId());
            if (produtoOpt.isEmpty()) {
                return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
            }
            
            // Calcular valor total
            Produto produto = produtoOpt.get();
            BigDecimal valorTotal = produto.getPreco().multiply(BigDecimal.valueOf(pedido.getQuantidade()));
            pedido.setValorTotal(valorTotal);
            
            Pedido novoPedido = pedidoRepository.save(pedido);
            
            // Adicionar informações adicionais para resposta
            Cliente cliente = clienteRepository.findById(pedido.getClienteId()).get();
            novoPedido.setNomeCliente(cliente.getNome());
            novoPedido.setNomeProduto(produto.getNome());
            
            return new ResponseEntity<>(novoPedido, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // GET /{id} - Consultar por ID
    @GetMapping("/{id}")
    public ResponseEntity<Pedido> getPedidoPorId(@PathVariable Long id) {
        java.util.Optional<Pedido> pedidoOpt = pedidoRepository.findById(id);
        if (pedidoOpt.isPresent()) {
            Pedido pedido = pedidoOpt.get();
            // Adicionar informações de cliente e produto
            clienteRepository.findById(pedido.getClienteId()).ifPresent(cliente -> 
                pedido.setNomeCliente(cliente.getNome()));
            produtoRepository.findById(pedido.getProdutoId()).ifPresent(produto -> 
                pedido.setNomeProduto(produto.getNome()));
            return new ResponseEntity<>(pedido, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // GET - Listar todos
    @GetMapping
    public ResponseEntity<List<Pedido>> listarTodosPedidos() {
        try {
            List<Pedido> pedidos = pedidoRepository.findAll();
            if (pedidos.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            
            // Enriquecer pedidos com nomes
            List<Pedido> pedidosEnriquecidos = pedidos.stream().map(pedido -> {
                clienteRepository.findById(pedido.getClienteId()).ifPresent(cliente -> 
                    pedido.setNomeCliente(cliente.getNome()));
                produtoRepository.findById(pedido.getProdutoId()).ifPresent(produto -> 
                    pedido.setNomeProduto(produto.getNome()));
                return pedido;
            }).collect(Collectors.toList());
            
            return new ResponseEntity<>(pedidosEnriquecidos, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // DELETE /{id} - Apagar
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deletarPedido(@PathVariable Long id) {
        try {
            if (pedidoRepository.existsById(id)) {
                pedidoRepository.deleteById(id);
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // GET por cliente - Listar pedidos de um cliente específico
    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<Pedido>> listarPedidosPorCliente(@PathVariable Long clienteId) {
        try {
            List<Pedido> pedidos = pedidoRepository.findByClienteId(clienteId);
            if (pedidos.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(pedidos, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
