package com.example.ordereasy.services;

import com.example.ordereasy.DTO.AtualizarStatusDTO;
import com.example.ordereasy.DTO.ItemPedidoRequestDTO;
import com.example.ordereasy.DTO.PedidoRequestDTO;
import com.example.ordereasy.DTO.PedidoResponseDTO;
import com.example.ordereasy.exceptions.PedidoNaoEncontradoException;
import com.example.ordereasy.model.ItemPedido;
import com.example.ordereasy.model.Pedido;
import com.example.ordereasy.model.StatusPedido;
import com.example.ordereasy.repositories.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ProdutoService produtoService;

    public PedidoResponseDTO criar(PedidoRequestDTO dto) {
        Pedido pedido = new Pedido();
        pedido.setNomeCliente(dto.nomeCliente());
        pedido.setTelefone(dto.telefone());
        pedido.setDataRetirada(dto.dataRetirada());
        pedido.setObservacao(dto.observacao());
        pedido.setStatus(StatusPedido.PENDENTE);

        List<ItemPedido> itens = new ArrayList<>();
        for (ItemPedidoRequestDTO itemDto : dto.itens()) {
            ItemPedido item = new ItemPedido();
            item.setPedido(pedido);
            item.setProduto(produtoService.buscarEntidadePorId(itemDto.produtoId()));
            item.setQuantidade(itemDto.quantidade());
            itens.add(item);
        }
        pedido.setItens(itens);

        pedidoRepository.save(pedido);
        return new PedidoResponseDTO(pedido);
    }

    public Page<PedidoResponseDTO> listarTodos(Pageable pageable) {
        return pedidoRepository.findAllByOrderByDataCriacaoDesc(pageable)
                .map(PedidoResponseDTO::new);
    }

    public Page<PedidoResponseDTO> listarPorStatus(StatusPedido status, Pageable pageable) {
        return pedidoRepository.findByStatus(status, pageable)
                .map(PedidoResponseDTO::new);
    }

    public PedidoResponseDTO atualizarStatus(Long id, AtualizarStatusDTO dto) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new PedidoNaoEncontradoException("Pedido não encontrado"));
        pedido.setStatus(dto.status());
        pedidoRepository.save(pedido);
        return new PedidoResponseDTO(pedido);
    }
}