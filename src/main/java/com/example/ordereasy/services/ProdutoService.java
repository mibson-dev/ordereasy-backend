package com.example.ordereasy.services;

import com.example.ordereasy.DTO.ProdutoRequestDTO;
import com.example.ordereasy.DTO.ProdutoResponseDTO;
import com.example.ordereasy.exceptions.ProdutoNaoEncontradoException;
import com.example.ordereasy.model.Produto;
import com.example.ordereasy.repositories.ItemPedidoRepository;
import com.example.ordereasy.repositories.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ProdutoService {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private ItemPedidoRepository itemPedidoRepository;

    public ProdutoResponseDTO criar(ProdutoRequestDTO dto) {
        Produto produto = new Produto();
        produto.setNome(dto.nome());
        produto.setDescricao(dto.descricao());
        produto.setPreco(dto.preco());
        produto.setImagemUrl(dto.imagemUrl());
        produto.setDisponivel(dto.disponivel());

        produtoRepository.save(produto);
        return new ProdutoResponseDTO(produto);
    }

    public Page<ProdutoResponseDTO> listarDisponiveis(Pageable pageable) {
        return produtoRepository.findByDisponivel(true, pageable)
                .map(ProdutoResponseDTO::new);
    }

    public Page<ProdutoResponseDTO> listarTodos(Pageable pageable) {
        return produtoRepository.findAll(pageable)
                .map(ProdutoResponseDTO::new);
    }

    public ProdutoResponseDTO atualizar(Long id, ProdutoRequestDTO dto) {
        Produto produto = buscarEntidadePorId(id);
        produto.setNome(dto.nome());
        produto.setDescricao(dto.descricao());
        produto.setPreco(dto.preco());
        produto.setImagemUrl(dto.imagemUrl());
        produto.setDisponivel(dto.disponivel());

        produtoRepository.save(produto);
        return new ProdutoResponseDTO(produto);
    }

    public ProdutoResponseDTO alternarEstado(Long id) {
        Produto produto = buscarEntidadePorId(id);
        produto.setDisponivel(!produto.getDisponivel());
        produtoRepository.save(produto);
        return new ProdutoResponseDTO(produto);
    }

    public void deletar(Long id) {
        Produto produto = buscarEntidadePorId(id);

        boolean temPedidosVinculados = produto.getId() != null &&
                itemPedidoRepository.existsByProdutoId(produto.getId());

        if (temPedidosVinculados) {
            produto.setDisponivel(false);
            produtoRepository.save(produto);
        } else {
            produtoRepository.delete(produto);
        }
    }

    Produto buscarEntidadePorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException("Produto não encontrado"));
    }
}