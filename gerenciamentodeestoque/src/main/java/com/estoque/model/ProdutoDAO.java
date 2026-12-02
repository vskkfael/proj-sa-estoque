package com.estoque.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.estoque.util.ConnectionFactory;

public class ProdutoDAO {
    public static void salvar(Produto produto) throws SQLException {
        String sql = "INSERT INTO TB_SGE_PRODUTO(id_categoria, id_fornecedor, nm_produto, qt_estoque_min) VALUES (?, ?, ?, ?)";

        String sqlMove = "INSERT INTO TB_SGE_MOVIMENTACAO(id_produto, qt_movimentacao, qt_estoque_atual) VALUES (?, ?, ?)";


        try(Connection conn = ConnectionFactory.getConnection()){
            conn.setAutoCommit(false);

            try{

                try(PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
                    stmt.setInt(1, produto.getIdCategoria());
                    stmt.setInt(2, produto.getIdFornecedor());
                    stmt.setString(3, produto.getNmProduto());
                    stmt.setInt(4, produto.getEstoqueMin());
                    stmt.executeUpdate();

                        try(ResultSet rs = stmt.getGeneratedKeys()){
                            if(rs.next()){
                                produto.setIdProduto(rs.getInt(1));
                            }
                        }
                }
                        try(PreparedStatement stmt = conn.prepareStatement(sqlMove)){
                            stmt.setInt(1, produto.getIdProduto());
                            stmt.setInt(2, produto.getEstoqueMin());
                            produto.setEstoqueAtual(produto.getEstoqueMin());
                            stmt.setInt(3, produto.getEstoqueAtual());
                            stmt.executeUpdate();
                        }

                    conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
            
    }

    public List<Produto> listarTodos() {
    List<Produto> produtos = new ArrayList<>();

    String sql = "SELECT * FROM vw_produto_situacao ORDER BY nm_produto";

                try (Connection conn = ConnectionFactory.getConnection();
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        Produto p = new Produto();
                            p.setIdProduto(rs.getInt("id_produto"));
                            p.setIdCategoria(rs.getInt("id_categoria"));
                            p.setNmCategoria(rs.getString("nm_categoria"));
                            p.setIdFornecedor(rs.getInt("id_fornecedor"));
                            p.setRazaoSocial(rs.getString("razao_social"));
                            p.setNmProduto(rs.getString("nm_produto"));
                            p.setEstoqueMin(rs.getInt("estoque_atual"));
                            p.setSituacao(rs.getString("situacao"));
                        produtos.add(p);

                    }

                } catch (SQLException e) {
                    e.printStackTrace();
                }

                return produtos;
}

    public boolean atualizar(Produto produto) throws SQLException {
        String sql = "UPDATE tb_sge_produto SET id_categoria = ?, id_fornecedor = ?, nm_produto = ?, qt_estoque_min = ? WHERE id_produto = ?";

        try(Connection conn = ConnectionFactory.getConnection()) {
                try(PreparedStatement stmt = conn.prepareStatement(sql)){
                    stmt.setInt(1, produto.getIdCategoria());
                    stmt.setInt(2, produto.getIdFornecedor());
                    stmt.setString(3, produto.getNmProduto());
                    stmt.setInt(4, produto.getEstoqueMin());
                    stmt.setInt(5, produto.getIdProduto());
                    return stmt.executeUpdate() > 0;
                }
        }
    }

    public boolean excluir(int id) throws SQLException {
    String sqlQtd  = "SELECT qt_estoque_min FROM tb_sge_produto WHERE id_produto = ?";
    
    String sqlMove = "INSERT INTO TB_SGE_MOVIMENTACAO(id_produto, tp_movimentacao, qt_movimentacao) VALUES (?, 'S', ?)";

    String sqlDel  = "DELETE FROM tb_sge_produto WHERE id_produto = ?";

    try (Connection conn = ConnectionFactory.getConnection()) {
        conn.setAutoCommit(false);
        try {
            int quantidade;
            try (PreparedStatement stmt = conn.prepareStatement(sqlQtd)) {
                stmt.setInt(1, id);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;              // produto não existe
                    }
                    quantidade = rs.getInt("qt_estoque_min");
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(sqlMove)) {
                stmt.setInt(1, id);
                stmt.setInt(2, quantidade);
                stmt.executeUpdate();
            }

            boolean apagou;
            try (PreparedStatement stmt = conn.prepareStatement(sqlDel)) {
                stmt.setInt(1, id);
                apagou = stmt.executeUpdate() > 0;
            }

            conn.commit();
            return apagou;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    }
}
           
    public List<Produto> buscarPorProduto(String nome) throws SQLException {
        List<Produto> produto = new ArrayList<>();
        
        String sql = "SELECT * FROM vw_move_produto WHERE nm_produto LIKE ? GROUP BY nm_produto";

        try(Connection conn = ConnectionFactory.getConnection()) {
            try {
                conn.setAutoCommit(false);
                try(PreparedStatement stmt = conn.prepareStatement(sql)){
                    stmt.setString(1, "%" + nome + "%");

                    try (ResultSet rs = stmt.executeQuery()) {
                         while (rs.next()) {
                            Produto p = new Produto();
                            p.setIdMovimentacao(rs.getInt("id_movimentacao"));
                            p.setRazaoSocial(rs.getString("razao_social"));
                            p.setIdProduto(rs.getInt("id_produto"));
                            p.setNmCategoria(rs.getString("nm_categoria"));
                            p.setNmProduto(rs.getString("nm_produto"));
                            p.setEstoqueMin(rs.getInt("qt_movimentacao"));
                            p.setDtMovimentacao(rs.getObject("dt_movimentacao" , LocalDateTime.class));
                            p.setEstoqueAtual(rs.getInt("qt_estoque_atual"));
                            p.setSituacao(rs.getString("situacao"));
                            produto.add(p);
                        }
                    }
                }

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
        
        return produto;
    }

    public boolean adicionarQtd(Produto produto, int quantidade) throws SQLException {
        if (quantidade <= 0) {
            throw new SQLException("A quantidade deve ser maior que zero.");
        }

        String sqlSaldo  = "SELECT qt_estoque_min FROM tb_sge_produto WHERE id_produto = ? FOR UPDATE";

        String sqlMove   = "INSERT INTO tb_sge_movimentacao(id_produto, qt_movimentacao, qt_estoque_atual) VALUES (?, ?, ?)";
        
        String sqlUpdate = "UPDATE tb_sge_produto SET qt_estoque_min = ? WHERE id_produto = ?";

        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int estoqueBanco;
                try (PreparedStatement stmt = conn.prepareStatement(sqlSaldo)) {
                    stmt.setInt(1, produto.getIdProduto());
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;                  // produto não existe
                        }
                        estoqueBanco = rs.getInt("qt_estoque_min");
                    }
                }

                int novoEstoque = estoqueBanco + quantidade;

                try (PreparedStatement stmt = conn.prepareStatement(sqlMove)) {
                    stmt.setInt(1, produto.getIdProduto());
                    stmt.setInt(2, quantidade);            // quanto entrou
                    stmt.setInt(3, novoEstoque);           // saldo depois da entrada
                    stmt.executeUpdate();
                }

                boolean update;
                try (PreparedStatement stmt = conn.prepareStatement(sqlUpdate)) {
                    stmt.setInt(1, novoEstoque);
                    stmt.setInt(2, produto.getIdProduto());
                    update = stmt.executeUpdate() > 0;
                }

                conn.commit();
                return update;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public boolean removerQtd(Produto produto, int quantidade) throws SQLException {
        if (quantidade <= 0) {
        throw new SQLException("A quantidade deve ser maior que zero.");
        }

        String sqlSaldo  = "SELECT qt_estoque_min FROM tb_sge_produto WHERE id_produto = ? FOR UPDATE";

        String sqlMove   = "INSERT INTO tb_sge_movimentacao(id_produto, tp_movimentacao, qt_movimentacao, qt_estoque_atual) VALUES (?, 'S', ?, ?)";

        String sqlUpdate = "UPDATE tb_sge_produto SET qt_estoque_min = ? WHERE id_produto = ?";

            try (Connection conn = ConnectionFactory.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    int estoqueBanco;
                    try (PreparedStatement stmt = conn.prepareStatement(sqlSaldo)) {
                        stmt.setInt(1, produto.getIdProduto());
                        try (ResultSet rs = stmt.executeQuery()) {
                            if (!rs.next()) {
                                conn.rollback();
                                return false;                  // produto não existe
                            }
                            estoqueBanco = rs.getInt("qt_estoque_min");
                        }
                    }

                    if (quantidade > estoqueBanco) {
                        throw new SQLException("Estoque insuficiente. Disponível: " + estoqueBanco);
                    }
                    int novoEstoque = estoqueBanco - quantidade;

                    try (PreparedStatement stmt = conn.prepareStatement(sqlMove)) {
                        stmt.setInt(1, produto.getIdProduto());
                        stmt.setInt(2, quantidade);            // quanto saiu
                        stmt.setInt(3, novoEstoque);           // saldo depois da saída
                        stmt.executeUpdate();
                    }

                    boolean update;
                    try (PreparedStatement stmt = conn.prepareStatement(sqlUpdate)) {
                        stmt.setInt(1, novoEstoque);
                        stmt.setInt(2, produto.getIdProduto());
                        update = stmt.executeUpdate() > 0;
                    }

                    conn.commit();
                    return update;
                } catch (SQLException e) {
                    conn.rollback();
                    throw e;
                }
            }
        }

        public Produto buscarPorID(int id) throws SQLException {
        Produto p = null;
        
        String sql = "SELECT * FROM vw_produto_situacao WHERE id_produto = ?";

        try(Connection conn = ConnectionFactory.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    p = new Produto();
                    p.setIdProduto(rs.getInt("id_produto"));
                    p.setIdCategoria(rs.getInt("id_categoria"));
                    p.setNmCategoria(rs.getString("nm_categoria"));
                    p.setIdFornecedor(rs.getInt("id_fornecedor"));
                    p.setRazaoSocial(rs.getString("razao_social"));
                    p.setNmProduto(rs.getString("nm_produto"));
                    p.setEstoqueMin(rs.getInt("estoque_atual"));
                    p.setSituacao(rs.getString("situacao"));
                }
            }

        }
        return p;
    }
}
