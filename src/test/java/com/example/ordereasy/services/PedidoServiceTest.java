package com.example.ordereasy.services;

import com.example.ordereasy.DTO.AtualizarStatusDTO;
import com.example.ordereasy.DTO.ItemPedidoRequestDTO;
import com.example.ordereasy.DTO.PedidoRequestDTO;
import com.example.ordereasy.DTO.PedidoResponseDTO;
import com.example.ordereasy.exceptions.PedidoNaoEncontradoException;
import com.example.ordereasy.model.ItemPedido;
import com.example.ordereasy.model.Pedido;
import com.example.ordereasy.model.Produto;
import com.example.ordereasy.model.StatusPedido;
import com.example.ordereasy.repositories.PedidoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ProdutoService produtoService;

    @InjectMocks
    private PedidoService pedidoService;

    private Produto criarProduto() {
        return new Produto(1L, "Brownie", "desc", 12.90, "", true);
    }

    private Pedido criarPedido() {
        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setNomeCliente("João Silva");
        pedido.setTelefone("71999998888");
        pedido.setDataRetirada(LocalDate.now().plusDays(2));
        pedido.setStatus(StatusPedido.PENDENTE);
        pedido.setDataCriacao(LocalDateTime.now());

        Produto produto = criarProduto();
        ItemPedido item = new ItemPedido(1L, pedido, produto, 2);
        pedido.setItens(new ArrayList<>(List.of(item)));

        return pedido;
    }

    @Test
    void deveCriarPedidoComSucesso() {
        // Arrange
        PedidoRequestDTO dto = new PedidoRequestDTO(
                "João Silva",
                "71999998888",
                LocalDate.now().plusDays(2),
                "Sem nozes",
                List.of(new ItemPedidoRequestDTO(1L, 2))
        );

        Produto produto = criarProduto();
        when(produtoService.buscarEntidadePorId(1L)).thenReturn(produto);
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(i -> {
            Pedido p = i.getArgument(0);
            p.setId(1L);
            return p;
        });

        // Act
        PedidoResponseDTO resultado = pedidoService.criar(dto);

        // Assert
        assertNotNull(resultado);
        assertEquals("João Silva", resultado.nomeCliente());
        assertEquals(StatusPedido.PENDENTE, resultado.status());
        assertEquals(1, resultado.itens().size());
        assertEquals(25.80, resultado.total()); // 12.90 * 2
        verify(pedidoRepository, times(1)).save(any(Pedido.class));
    }

    @Test
    void deveAtualizarStatusDoPedido() {
        // Arrange
        Pedido pedido = criarPedido();
        AtualizarStatusDTO dto = new AtualizarStatusDTO(StatusPedido.ENTREGUE);

        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class))).thenReturn(pedido);

        // Act
        PedidoResponseDTO resultado = pedidoService.atualizarStatus(1L, dto);

        // Assert
        assertEquals(StatusPedido.ENTREGUE, resultado.status());
        verify(pedidoRepository, times(1)).save(pedido);
    }

    @Test
    void deveLancarExcecaoQuandoPedidoNaoEncontrado() {
        // Arrange
        when(pedidoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(PedidoNaoEncontradoException.class, () -> {
            pedidoService.atualizarStatus(99L, new AtualizarStatusDTO(StatusPedido.ENTREGUE));
        });
    }

    @Test
    void deveCalcularTotalCorretamente() {
        // Arrange
        PedidoRequestDTO dto = new PedidoRequestDTO(
                "Maria",
                "71988887777",
                LocalDate.now().plusDays(1),
                null,
                List.of(
                        new ItemPedidoRequestDTO(1L, 3)
                )
        );

        Produto produto = criarProduto(); // preco: 12.90
        when(produtoService.buscarEntidadePorId(1L)).thenReturn(produto);
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        PedidoResponseDTO resultado = pedidoService.criar(dto);

        // Assert
        assertEquals(38.70, resultado.total()); // 12.90 * 3
    }

    @Test
    void deveListarPedidosPorStatus() {
        // Arrange
        Pedido pedido = criarPedido();
        Page<Pedido> pagina = new PageImpl<>(List.of(pedido));
        Pageable pageable = PageRequest.of(0, 10);

        when(pedidoRepository.findByStatus(StatusPedido.PENDENTE, pageable)).thenReturn(pagina);

        // Act
        Page<PedidoResponseDTO> resultado = pedidoService.listarPorStatus(StatusPedido.PENDENTE, pageable);

        // Assert
        assertEquals(1, resultado.getTotalElements());
        assertEquals(StatusPedido.PENDENTE, resultado.getContent().get(0).status());
    }
}