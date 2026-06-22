package dao;

import model.OperationLog;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OperationLogDAO {

    public boolean insert(OperationLog log) {
        String sql = "INSERT INTO operation_logs (account_id, operation, details, ip_address) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, log.getAccountId());
            ps.setString(2, log.getOperation());
            ps.setString(3, log.getDetails());
            ps.setString(4, log.getIpAddress());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<OperationLog> findByAccountId(String accountId) {
        List<OperationLog> list = new ArrayList<>();
        String sql = "SELECT * FROM operation_logs WHERE account_id = ? ORDER BY operation_time DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(extractLog(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<OperationLog> findAll() {
        List<OperationLog> list = new ArrayList<>();
        String sql = "SELECT * FROM operation_logs ORDER BY operation_time DESC LIMIT 100";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(extractLog(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private OperationLog extractLog(ResultSet rs) throws SQLException {
        OperationLog log = new OperationLog();
        log.setId(rs.getInt("id"));
        log.setAccountId(rs.getString("account_id"));
        log.setOperation(rs.getString("operation"));
        log.setDetails(rs.getString("details"));
        log.setIpAddress(rs.getString("ip_address"));
        log.setOperationTime(rs.getString("operation_time"));
        return log;
    }
}
