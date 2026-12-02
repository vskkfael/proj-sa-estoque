package com.estoque.controller;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import com.estoque.model.Movimentacao;
import com.estoque.model.MovimentacaoDAO;
import com.estoque.model.Produto;

public class MovimentacaoController {
    private final MovimentacaoDAO movimentacaoDAO;

    public MovimentacaoController() {
        this.movimentacaoDAO = new MovimentacaoDAO();
    }

    public void cadastrarMovimentacao(int idProduto, String tpMovimentacao, int qtMovimentacao, LocalDateTime dtMovimentacao) throws SQLException {
        Movimentacao movimentacao = new Movimentacao(idProduto, tpMovimentacao, qtMovimentacao, dtMovimentacao);
        MovimentacaoDAO.salvar(movimentacao);
    }

    public List<Movimentacao> listarMovimentacao() throws SQLException {
        return movimentacaoDAO.listarTodos();
    }

    public boolean atualizarMovimentacao(int idMovimentacao, int idProduto, String tpMovimentacao, int qtMovimentacao, LocalDateTime dtMovimentacao) throws SQLException {
        Movimentacao movimentacao = new Movimentacao(idMovimentacao, idProduto, tpMovimentacao, qtMovimentacao, dtMovimentacao);
        return movimentacaoDAO.atualizar(movimentacao);
    }

    public boolean excluirMovimentacao(int idMovimentacao) throws SQLException {
        return movimentacaoDAO.excluir(idMovimentacao);
    }

    public Movimentacao buscarPorID(int idMovimentacao) throws SQLException {
        return movimentacaoDAO.buscarPorID(idMovimentacao);
    }

    public List<Movimentacao> buscarPorProduto(String nmProduto) throws SQLException {
        return movimentacaoDAO.buscarPorProduto(nmProduto);
    }
}
