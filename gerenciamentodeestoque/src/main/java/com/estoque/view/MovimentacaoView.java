package com.estoque.view;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

import com.estoque.controller.MovimentacaoController;
import com.estoque.model.Movimentacao;

public class MovimentacaoView {

    private final Scanner scanner;
    private final MovimentacaoController controller;

    public MovimentacaoView() {
        this.scanner = new Scanner(System.in, "UTF-8");
        this.controller = new MovimentacaoController();
    }

    public void exibirMenu(){
    int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n========== GERENCIADOR DE MOVIMENTAÇÕES ==========");
                System.out.println("1 - Ver Movimentações");
                System.out.println("2 - Excluir Movimentação");
                System.out.println("3 - Buscar por Nome");
                System.out.println("0 - Sair");
                System.out.print("Escolha uma opção: ");
        
        try {
                opcao = Integer.parseInt(scanner.nextLine());
                switch (opcao) {
                    case 1 -> listar();
                    case 2 -> excluir();
                    case 3 -> buscarPorNome();
                    case 0 -> System.out.println("Saindo do sistema...");
                    default -> System.out.println("Opção inválida! Tente novamente!");
                }
            } catch (NumberFormatException e){
                System.out.println("Erro: Digite apenas números válidos.");
            } catch (Exception e) {
                System.out.println("Erro na operação: " + e.getMessage());
            }
        }
   }

   // Método para cadastro das Movimentações
   public void cadastrar() throws SQLException {
        System.out.println("\n--- Cadastrar Movimentação ---");

        System.out.println("Produto: ");
        int produto = Integer.parseInt(scanner.nextLine());

        System.out.println("Quantidade: ");
        int qtMove = Integer.parseInt(scanner.nextLine());
        
        // Cadastro de movimentação apenas para o Produto e a Quantidade, pois o resto é realizado no Banco de Dados
        controller.cadastrarMovimentacao(produto, qtMove);
        System.out.println("Movimentacao cadastrada com sucesso!");
   }

   // Lista todas a movimentações
   public void listar() throws SQLException {
        System.out.println("\n--- Lista de Movimentações ---");
        List<Movimentacao> move = controller.listarMovimentacao();

        // Condicional para verificar se está vazio ou não
        if (move.isEmpty()) {
            System.out.println("Não há nenhuma movimentação.");
        } else {
            move.forEach(System.out::println);
        }
   }

   // Atualiza a Movimentação
   public void atualizar() throws SQLException {
        System.out.println("\n--- Atualizar Movimentação ---");

        int id;
        try {
            System.out.print("Informe o ID da movimentação a atualizar: ");
            id = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("ID inválido. Digite apenas números.");
            return;
        }

        Movimentacao moveExistente = controller.buscarPorID(id);

        System.out.print("Novo Produto (" + moveExistente.getIdProduto() + " - " + moveExistente.getIdProduto() + "): ");
        String entrada = scanner.nextLine().trim();
        int ProdutoMove = entrada.isEmpty() ? moveExistente.getIdProduto() : Integer.parseInt(entrada);

        System.out.print("Novo Tipo (" + moveExistente.getTpMovimentacao() + " - " + moveExistente.getTpMovimentacao() + "): ");
        entrada = scanner.nextLine().trim();
        String tpMove = entrada.isEmpty() ? moveExistente.getTpMovimentacao() : entrada;
    
        System.out.print("Nova Quantidade (" + moveExistente.getQtMovimentacao() + "): ");
        entrada = scanner.nextLine().trim();
        int QtMove = entrada.isEmpty() ? moveExistente.getQtMovimentacao() : Integer.parseInt(entrada);

        LocalDateTime dtMove = LocalDateTime.now();

        boolean sucesso = controller.atualizarMovimentacao(id, ProdutoMove, tpMove, QtMove, dtMove);
        if(sucesso) {
            System.out.println("Movimentação atualizada com sucesso!");
        } else {
            System.out.println("Erro ao atualizar o fornecedor!");
        }
   }

   public void excluir() throws SQLException {
        System.out.println("\n--- Excluir Movimentação---");
        System.out.print("Informe o ID da movimentação a excluir: ");
        int id = Integer.parseInt(scanner.nextLine());

        boolean sucesso = controller.excluirMovimentacao(id);
        if(sucesso) {
            System.out.println("Movimentação excluída com sucesso!");
        } else {
            System.out.println("Movimentação não registrada ou erro ao excluir");
        }
    }

    public void buscarId(int id) throws SQLException {
    System.out.println("\n--- Buscar por ID---");
    System.out.print("Informe o ID que deseja consultar: ");
    int idBusca = Integer.parseInt(scanner.nextLine());

    Movimentacao sucessoBusca = controller.buscarPorID(idBusca);

        if(sucessoBusca == null){
            System.out.println("ID informado não existe!");
        } else {
            System.out.println(sucessoBusca);
        }
        
        controller.buscarPorID(idBusca);
    }

    public void buscarPorNome() throws SQLException {
    System.out.println("\n--- Buscar por Produto---");
    System.out.print("Informe o produto que deseja consultar: ");
    String produtoString = scanner.nextLine();

    List<Movimentacao> sucessoBusca = controller.buscarPorProduto(produtoString);

        if(sucessoBusca == null){
            System.out.println("Produto informado não existe!");
        } else {
            sucessoBusca.forEach(System.out::println);
        }
    }
}
