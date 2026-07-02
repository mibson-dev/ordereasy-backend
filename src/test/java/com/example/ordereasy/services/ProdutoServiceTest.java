package com.example.ordereasy.services;

import com.example.ordereasy.DTO.ProdutoRequestDTO;
import com.example.ordereasy.DTO.ProdutoResponseDTO;
import com.example.ordereasy.exceptions.ProdutoNaoEncontradoException;
import com.example.ordereasy.model.Produto;
import com.example.ordereasy.repositories.ProdutoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private ProdutoService produtoService;

    @Test
    void deveCriarProdutoComSucesso() {
        // Arrange
        ProdutoRequestDTO dto = new ProdutoRequestDTO(
                "Brownie de Chocolate", "Recheado", 12.90, "", true
        );

        Produto produtoSalvo = new Produto(1L, "Brownie de Chocolate", "Recheado", 12.90, "", true);
        when(produtoRepository.save(any(Produto.class))).thenReturn(produtoSalvo);

        // Act
        ProdutoResponseDTO resultado = produtoService.criar(dto);

        // Assert
        assertNotNull(resultado);
        assertEquals("Brownie de Chocolate", resultado.nome());
        assertEquals(12.90, resultado.preco());
        verify(produtoRepository, times(1)).save(any(Produto.class));
    }

    @Test
    void deveListarSomenteDisponiveisParaPublico() {
        // Arrange
        Produto produto = new Produto(1L, "Brownie", "desc", 12.90, "", true);
        Page<Produto> pagina = new PageImpl<>(List.of(produto));
        Pageable pageable = PageRequest.of(0, 10);

        when(produtoRepository.findByDisponivel(true, pageable)).thenReturn(pagina);

        // Act
        Page<ProdutoResponseDTO> resultado = produtoService.listarDisponiveis(pageable);

        // Assert
        assertEquals(1, resultado.getTotalElements());
        assertTrue(resultado.getContent().get(0).disponivel());
        verify(produtoRepository, times(1)).findByDisponivel(true, pageable);
    }

    @Test
    void deveLancarExcecaoQuandoProdutoNaoEncontrado() {
        // Arrange
        when(produtoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ProdutoNaoEncontradoException.class, () -> {
            produtoService.buscarEntidadePorId(99L);
        });
    }

    @Test
    void deveDeletarProdutoExistente() {
        // Arrange
        Produto produto = new Produto(1L, "Brownie", "desc", 12.90, "", true);
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        doNothing().when(produtoRepository).delete(produto);

        // Act
        produtoService.deletar(1L);

        // Assert
        verify(produtoRepository, times(1)).delete(produto);
    }
}