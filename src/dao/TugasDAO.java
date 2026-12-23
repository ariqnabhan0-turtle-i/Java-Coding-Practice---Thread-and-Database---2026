package dao;

import model.Tugas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TugasDAO {
    @FunctionalInterface
    private interface ParamSetter {
        void set(PreparedStatement ps) throws SQLException;
    }

    public void buatTabelJikaBelumAda() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS tugas ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "nama VARCHAR(255) NOT NULL, "
                + "selesai TINYINT DEFAULT 0)";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement()) {
            st.execute(sql);
        }
    }

    public List<Tugas> getAll() throws SQLException {
        List<Tugas> daftar = new ArrayList<>();
        String sql = "SELECT id, nama, selesai FROM tugas ORDER BY id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Tugas(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getInt("selesai") == 1));
            }
        }
        return daftar;
    }

    public void insert(String nama) throws SQLException {
        eksekusiDenganTransaksi(
                "INSERT INTO tugas (nama, selesai) VALUES (?, 0)",
                ps -> ps.setString(1, nama));
    }

    public void updateNama(int id, String namaBaru) throws SQLException {
        eksekusiDenganTransaksi(
                "UPDATE tugas SET nama = ? WHERE id = ?",
                ps -> {
                    ps.setString(1, namaBaru);
                    ps.setInt(2, id);
                });
    }

    public void tandaiSelesai(int id) throws SQLException {
        eksekusiDenganTransaksi(
                "UPDATE tugas SET selesai = 1 WHERE id = ?",
                ps -> ps.setInt(1, id));
    }

    public void delete(int id) throws SQLException {
        eksekusiDenganTransaksi(
                "DELETE FROM tugas WHERE id = ?",
                ps -> ps.setInt(1, id));
    }

    private void eksekusiDenganTransaksi(String sql, ParamSetter setter) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                setter.set(ps);
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
