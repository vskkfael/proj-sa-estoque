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

public class MovimentacaoDAO {
    public static void salvar(Movimentacao movimentacao) throws SQLException {
        String sql = "INSERT INTO tb_sge_movimentacao(id_produto, tp_movimentacao, qt_movimentacao, dt_movimentacao) VALUES (?, ?, ?, ?)";

        try(Connection conn = ConnectionFactory.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
                stmt.setInt(1, movimentacao.getIdProduto());
                stmt.setString(2, movimentacao.getTpMovimentacao());
                stmt.setInt(3, movimentacao.getQtMovimentacao());
                stmt.setObject(4, movimentacao.getDtMovimentacao());

                stmt.executeUpdate();

                try(ResultSet rs = stmt.getGeneratedKeys()){
                    if(rs.next()){
                        movimentacao.getIdMovimentacao();
                    }
                }
            }
    }

    public List<Movimentacao> listarTodos() throws SQLException {
    List<Movimentacao> movimentacao = new ArrayList<>();

    String sql = "SELECT * FROM vw_move_produto";

                try (Connection conn = ConnectionFactory.getConnection();
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        Movimentacao m = new Movimentacao();
                        m.setIdMovimentacao(rs.getInt("id_movimentacao"));
                        m.setIdProduto(rs.getInt("id_produto"));
                        m.setNmProduto(rs.getString("nm_produto"));
                        m.setTpMovimentacao(rs.getString("tp_movimentacao"));
                        m.setQtMovimentacao(rs.getInt("qt_movimentacao"));
                        m.setValorTotal(rs.getInt("qt_estoque_atual"));
                        m.setDtMovimentacao(rs.getObject("dt_movimentacao", LocalDateTime.class));
                        movimentacao.add(m);
                    }

                } catch (SQLException e) {
                    e.printStackTrace();
                }

                return movimentacao;
}

    public boolean atualizar(Movimentacao movimentacao) throws SQLException {
        String sql = "UPDATE tb_sge_movimentacao SET id_produto = ?, tp_movimentacao = ?, qt_movimentacao = ?, dt_movimentacao = ? WHERE id_movimentacao = ?";

        try(Connection conn = ConnectionFactory.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)){
                stmt.setInt(1, movimentacao.getIdProduto());
                stmt.setString(2, movimentacao.getTpMovimentacao());
                stmt.setInt(3, movimentacao.getQtMovimentacao());
                stmt.setObject(4, movimentacao.getDtMovimentacao());

                return stmt.executeUpdate() > 0;
        }
    }

    public boolean excluir(int id) throws SQLException {
        String sql = "DELETE FROM tb_sge_movimentacao WHERE id_movimentacao = ?";

        try(Connection conn = ConnectionFactory.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)){
                stmt.setInt(1, id);
                return stmt.executeUpdate() > 0;
            }
    }

    public Movimentacao buscarPorID(int id) throws SQLException {
        Movimentacao m = null;
        
        String sql = "SELECT * FROM vw_buscar_id WHERE nm_produto = ?";

        try(Connection conn = ConnectionFactory.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    m = new Movimentacao();
                    m.setIdMovimentacao(rs.getInt("id_movimentacao"));
                    m.setIdProduto(rs.getInt("id_produto"));
                    m.setNmProduto(rs.getString("nm_produto"));
                    m.setTpMovimentacao(rs.getString("tp_movimentacao"));
                    m.setQtMovimentacao(rs.getInt("qt_movimentacao"));
                    m.setDtMovimentacao(rs.getObject("dt_movimentacao", LocalDateTime.class));
                    m.setValorTotal(rs.getInt("qt_estoque_atual"));
                }
            }

        }
        return m;
    }

    public List<Produto> buscarPorProduto(String nome) throws SQLException {
        List<Produto> produto = new ArrayList<>();
        
        String sql = "SELECT * FROM vw_move_produto WHERE nm_produto LIKE ? ";

        try(Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, "%" + nome + "%");

                    try (ResultSet rs = stmt.executeQuery()) {
                        while (rs.next()) {
                            Produto p = new Produto();
                            p.setIdMovimentacao(rs.getInt("id_movimentacao"));
                            p.setRazaoSocial(rs.getString("razao_social"));
                            p.setIdProduto(rs.getInt("id_produto"));
                            p.setNmCategoria(rs.getString("nm_categoria"));
                            p.setNmProduto(rs.getString("nm_produto"));
                            p.setTpMovimentacao(rs.getString("tp_movimentacao"));
                            p.setEstoqueMin(rs.getInt("qt_movimentacao"));
                            p.setDtMovimentacao(rs.getObject("dt_movimentacao" , LocalDateTime.class));
                            p.setEstoqueAtual(rs.getInt("qt_estoque_atual"));
                            p.setSituacao(rs.getString("situacao"));
                            produto.add(p);
                        }
                    }
                }
                
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
            return produto;
        }
    }
}
