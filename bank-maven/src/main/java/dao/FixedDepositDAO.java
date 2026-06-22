package dao;

import model.FixedDeposit;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FixedDepositDAO {

    public boolean insert(FixedDeposit fd) {
        String sql = "INSERT INTO fixed_deposits (account_id, principal, rate, term, interest, maturity_amount, start_date, end_date, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fd.getAccountId());
            ps.setDouble(2, fd.getPrincipal());
            ps.setDouble(3, fd.getRate());
            ps.setInt(4, fd.getTerm());
            ps.setDouble(5, fd.getInterest());
            ps.setDouble(6, fd.getMaturityAmount());
            ps.setString(7, fd.getStartDate());
            ps.setString(8, fd.getEndDate());
            ps.setString(9, fd.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(FixedDeposit fd) {
        String sql = "UPDATE fixed_deposits SET status = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fd.getStatus());
            ps.setInt(2, fd.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<FixedDeposit> findByAccountId(String accountId) {
        List<FixedDeposit> list = new ArrayList<>();
        String sql = "SELECT * FROM fixed_deposits WHERE account_id = ? ORDER BY create_time DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(extractFixedDeposit(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public FixedDeposit findById(int id) {
        String sql = "SELECT * FROM fixed_deposits WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return extractFixedDeposit(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<FixedDeposit> findMatured() {
        List<FixedDeposit> list = new ArrayList<>();
        String sql = "SELECT * FROM fixed_deposits WHERE status = '存期中' AND end_date <= CURDATE()";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(extractFixedDeposit(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private FixedDeposit extractFixedDeposit(ResultSet rs) throws SQLException {
        FixedDeposit fd = new FixedDeposit();
        fd.setId(rs.getInt("id"));
        fd.setAccountId(rs.getString("account_id"));
        fd.setPrincipal(rs.getDouble("principal"));
        fd.setRate(rs.getDouble("rate"));
        fd.setTerm(rs.getInt("term"));
        fd.setInterest(rs.getDouble("interest"));
        fd.setMaturityAmount(rs.getDouble("maturity_amount"));
        fd.setStartDate(rs.getString("start_date"));
        fd.setEndDate(rs.getString("end_date"));
        fd.setStatus(rs.getString("status"));
        fd.setCreateTime(rs.getString("create_time"));
        return fd;
    }
}
