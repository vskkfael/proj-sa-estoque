package com.estoque.view;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

import com.estoque.controller.ProdutoController;
import com.estoque.model.Produto;

public class ProdutoView {
    private final ProdutoController controller;
    private final FornecedorView fornecedorView;
    private final CategoriaView categoriaView;
    private final Scanner scanner;

    public ProdutoView() {
        this.controller = new ProdutoController();
        this.categoriaView = new CategoriaView();
        this.fornecedorView = new FornecedorView();
        this.scanner = new Scanner(System.in, "UTF-8");
    }

    // Menu de Entrada do ProdutoView
    public void exibirMenu(){
    int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n========== GERENCIADOR DE PRODUTOS ==========");
                System.out.println("1 - Cadastrar Produtos");
                System.out.println("2 - Listar Produtos");
                System.out.println("3 - Atualizar Produtos");
                System.out.println("4 - Excluir Produto");
                System.out.println("5 - Buscar por Nome");
            System.out.println("========== MÉTODOS ==========");
                System.out.println("6 - Adicionar Quantidades");
                System.out.println("7 - Remover Quantidades");
                System.out.println("0 - Sair");
                System.out.print("Escolha uma opção: ");
        
        try {
                opcao = Integer.parseInt(scanner.nextLine());
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> listar();
                    case 3 -> atualizar();
                    case 4 -> excluir();
                    case 5 -> buscarPorNome();

                    case 6 -> adicionarQtd();
                    case 7 -> removerQtd();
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

   // Create - Cadastro de Produtos
   public void cadastrar() throws SQLException {
        System.out.println("\n--- Cadastrar Produto ---");

        categoriaView.listar(); // Mostra as Categorias para Didático
        System.out.print("\nCategoria: ");
        int categoria = Integer.parseInt(scanner.nextLine());

        fornecedorView.listar(); // Mostra os Fornecedores para Didático
        System.out.print("\nFornecedor: ");
        int fornecedor = Integer.parseInt(scanner.nextLine());

        System.out.print("\nProduto: ");
        String produto = scanner.nextLine();

        System.out.print("Quantidade: ");
        int quantidade = Integer.parseInt(scanner.nextLine());

        // Método para cadastro de produtos
        controller.cadastrarProduto(categoria, fornecedor, produto, quantidade);
        System.out.println("\nProduto cadastrado com sucesso!");
   }

   // Read - Listagem de Produtos Criados
   public void listar() throws SQLException {
        System.out.println("\n--- Lista de Produtos ---");
        List<Produto> produto = controller.listarProduto();

        // Condicional para confirmar se há algo na lista ou não (caso há 'exiba')
        if (produto.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
        } else {
            produto.forEach(System.out::println);
        }
   }

   // Update - Atualização de Produto Existente
   public void atualizar() throws SQLException {
        System.out.println("\n--- Atualizar Produto ---");

        int id;
        try {
            System.out.print("Informe o ID do produto a atualizar: ");
            id = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) { // Verifica se são números válidos
            System.out.println("ID inválido. Digite apenas números.");
            return;
        }

        Produto produtoExistente = controller.buscarPorId(id);

        categoriaView.listar(); // Mostra as Categorias para Didático

        System.out.print("Nova Categoria (" + produtoExistente.getIdCategoria() + " - " + produtoExistente.getNmCategoria() + "): ");
        String entrada = scanner.nextLine().trim();
        int categoria = entrada.isEmpty() ? produtoExistente.getIdCategoria() : Integer.parseInt(entrada);

        fornecedorView.listar(); // Mostra os Fornecedores para Didático

        System.out.print("Novo Fornecedor (" + produtoExistente.getIdFornecedor() + " - " + produtoExistente.getRazaoSocial() + "): ");
        entrada = scanner.nextLine().trim();
        int fornecedor = entrada.isEmpty() ? produtoExistente.getIdFornecedor() : Integer.parseInt(entrada);

        listar(); // Mostra os Produtos para Didático

        System.out.print("Novo Produto (" + produtoExistente.getNmProduto() + "): ");
        entrada = scanner.nextLine().trim();
        String produto = entrada.isEmpty() ? produtoExistente.getNmProduto() : entrada;

        System.out.print("Nova Quantidade (" + produtoExistente.getEstoqueMin() + "): ");
        entrada = scanner.nextLine().trim();
        int estoqueMin = entrada.isEmpty() ? produtoExistente.getEstoqueMin() : Integer.parseInt(entrada);


        // Atualiza os produtos com as novas informações
        boolean sucesso = controller.atualizarProduto(id, fornecedor, categoria, produto, estoqueMin);

        // Condicional para confirmar cadastro ou informar erro
        if(sucesso) {
            System.out.println("Produto atualizado com sucesso!");
        } else {
            System.out.println("Erro ao atualizar o fornecedor!");
        }
   }

   // Delete - Excluir Produto Existente
   public void excluir() throws SQLException {
        System.out.println("\n--- Excluir Produto---");
        System.out.print("Informe o ID do produto a excluir: ");
        int id = Integer.parseInt(scanner.nextLine());

        // Método que faz a exclusão do produto
        boolean sucesso = controller.excluirProduto(id);
        if(sucesso) {
            System.out.println("Produto excluído com sucesso!");
        } else {
            System.out.println("Produto não encontrado ou erro ao excluir");
        }
    }

    // Busca o Produto através do nome
    public void buscarPorNome() throws SQLException {
    System.out.println("\n--- Buscar por Produto---");
    System.out.print("Informe o nome que deseja consultar: ");
    String produtoString = scanner.nextLine();

    // Armazena a lista de produto que possui o nome da variável produtoString
    List<Produto> sucessoBusca = controller.buscarPorProduto(produtoString);

        // Condicional para verificar se há algum produto com o nome informado
        if(sucessoBusca == null){
            System.out.println("Produto informado não existe!");
        } else { // Exibe todos os Produtos existentes com o nome informado pelo Usuário
            sucessoBusca.forEach(System.out::println);
        }
        
        // Busca pelo Produto
        controller.buscarPorProduto(produtoString);
    }

    // Remove quantidade do estoque
    public void removerQtd() throws SQLException {
        System.out.println("\n--- Remover Quantidade ---");
        System.out.print("Produto: ");
        int id = Integer.parseInt(scanner.nextLine());

        System.out.print("Quantidade à ser removida: ");
        int qtRemove = Integer.parseInt(scanner.nextLine());

        // Instância o Produto com o ID informado pelo Usuário para poupar tempo
        Produto produto = new Produto();
        produto.setIdProduto(id);

        // Método para remover a quantidade do Produto
        boolean sucesso = controller.removerQtd(produto, qtRemove);

        // Condicional para informar se foi executado com êxito
        if(sucesso) {
            System.out.println("Quantidade removida com sucesso!");
        } else {
            System.out.println("Erro ao remover quantidade desejada.");
        }
    }

    // Adiciona quantidade ao Produto
    public void adicionarQtd() throws SQLException {
        System.out.println("\n--- Adicionar Quantidade ---");
        System.out.print("Produto: ");
        int id = Integer.parseInt(scanner.nextLine());

        System.out.print("Quantidade à adicionar: ");
        int qtAdicionar = Integer.parseInt(scanner.nextLine());

        // Instância o Produto com ID informado para melhorar procura
        Produto produto = new Produto();
        produto.setIdProduto(id);

        // Método que adiciona quantidade ao Produto
        boolean sucesso = controller.adicionarQtd(produto, qtAdicionar);

        // Condicional para informar se foi executado com êxito
        if(sucesso) {
            System.out.println("Quantidade adicionada com sucesso!");
        } else {
            System.out.println("Erro ao adicionar quantidade desejada.");
        }
    }
}
