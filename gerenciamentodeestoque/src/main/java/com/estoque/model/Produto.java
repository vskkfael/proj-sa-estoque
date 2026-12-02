package com.estoque.model;

import java.time.LocalDateTime;

public class Produto {
    Integer idProduto;
    Integer idCategoria;
    Integer idMovimentacao;
    String tpMovimentacao;
    LocalDateTime dtMovimentacao;
    String nmCategoria;
    Integer idFornecedor;
    String razaoSocial;
    String nmProduto;
    Integer estoqueMin;
    Integer estoqueAtual;
    String situacao;

    public Produto(){

    }

    public Produto(Integer idProduto, Integer idCategoria, Integer idFornecedor, String nmProduto, int estoqueMin) {
        this.idProduto = idProduto;
        this.idCategoria = idCategoria;
        this.idFornecedor = idFornecedor;
        this.nmProduto = nmProduto;
        this.estoqueMin = estoqueMin;
    }
    
    public Produto(Integer idCategoria, Integer idFornecedor, String nmProduto, int estoqueMin) {
        this.idCategoria = idCategoria;
        this.idFornecedor = idFornecedor;
        this.nmProduto = nmProduto;
        this.estoqueMin = estoqueMin;
    }
    
    // Getters e Setters
    public Integer getIdProduto() {
        return idProduto;
    }

    public void setIdProduto(Integer idProduto) {
        this.idProduto = idProduto;
    }

    public Integer getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Integer idCategoria) {
        this.idCategoria = idCategoria;
    }

    public Integer getIdFornecedor() {
        return idFornecedor;
    }

    public void setIdFornecedor(Integer idFornecedor) {
        this.idFornecedor = idFornecedor;
    }

    public String getNmProduto() {
        return nmProduto;
    }

    public void setNmProduto(String nmProduto) {
        this.nmProduto = nmProduto;
    }

    public Integer getEstoqueMin() {
        return estoqueMin;
    }

    public void setEstoqueMin(Integer estoqueMin) {
        this.estoqueMin = estoqueMin;
    }   

    public String getSituacao() {
        return situacao;
    }

    public void setSituacao(String situacao) {
        this.situacao = situacao;
    }

    public String getNmCategoria() {
        return nmCategoria;
    }

    public void setNmCategoria(String nmCategoria) {
        this.nmCategoria = nmCategoria;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public Integer getEstoqueAtual() {
        return estoqueAtual;
    }

    public void setEstoqueAtual(Integer estoqueAtual) {
        this.estoqueAtual = estoqueAtual;
    }

    public LocalDateTime getDtMovimentacao() {
        return dtMovimentacao;
    }

    public void setDtMovimentacao(LocalDateTime dtMovimentacao) {
        this.dtMovimentacao = dtMovimentacao;
    }

    
     
    public Integer getIdMovimentacao() {
        return idMovimentacao;
    }

    public void setIdMovimentacao(Integer idMovimentacao) {
        this.idMovimentacao = idMovimentacao;
    }

    public String getTpMovimentacao() {
        return tpMovimentacao;
    }

    public void setTpMovimentacao(String tpMovimentacao) {
        this.tpMovimentacao = tpMovimentacao;
    }

    @Override
    public String toString() {
        return String.format("ID: %-2d | Categoria: %-5.60s |  Fornecedor: %-5.60s | Produto: %-5.80s | Quantidade: %-2d | Situação: %-5.15s", idProduto, nmCategoria, razaoSocial, nmProduto, estoqueMin, situacao);
    }
}
