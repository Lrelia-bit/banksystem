package dao;

import model.Account;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public Account findById(String accountId) {
        String sql = "SELECT * FROM accounts WHERE account_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return extractAccount(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Account> findAll() {
        List<Account> list = new ArrayList<>();
        String sql = "SELECT * FROM accounts WHERE is_admin = 0 ORDER BY create_time DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(extractAccount(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insert(Account account) {
        String sql = "INSERT INTO accounts (account_id, password, name, balance, account_type, is_admin, is_frozen, is_locked, failed_attempts, daily_limit) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, account.getAccountId());
            ps.setString(2, account.getPassword());
            ps.setString(3, account.getName());
            ps.setDouble(4, account.getBalance());
            ps.setString(5, account.getAccountType());
            ps.setBoolean(6, account.isAdmin());
            ps.setBoolean(7, account.isFrozen());
            ps.setBoolean(8, account.isLocked());
            ps.setInt(9, account.getFailedAttempts());
            ps.setDouble(10, account.getDailyLimit());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Account account) {
        String sql = "UPDATE accounts SET password = ?, name = ?, balance = ?, account_type = ?, is_frozen = ?, is_locked = ?, failed_attempts = ?, daily_limit = ? WHERE account_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, account.getPassword());
            ps.setString(2, account.getName());
            ps.setDouble(3, account.getBalance());
            ps.setString(4, account.getAccountType());
            ps.setBoolean(5, account.isFrozen());
            ps.setBoolean(6, account.isLocked());
            ps.setInt(7, account.getFailedAttempts());
            ps.setDouble(8, account.getDailyLimit());
            ps.setString(9, account.getAccountId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateBalance(String accountId, double newBalance) {
        String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, newBalance);
            ps.setString(2, accountId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(String accountId) {
        String sql = "DELETE FROM accounts WHERE account_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateFailedAttempts(String accountId, int attempts, boolean locked) {
        String sql = "UPDATE accounts SET failed_attempts = ?, is_locked = ? WHERE account_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attempts);
            ps.setBoolean(2, locked);
            ps.setString(3, accountId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean resetFailedAttempts(String accountId) {
        String sql = "UPDATE accounts SET failed_attempts = 0, is_locked = 0 WHERE account_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean freezeAccount(String accountId, boolean frozen) {
        String sql = "UPDATE accounts SET is_frozen = ? WHERE account_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, frozen);
            ps.setString(2, accountId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateDailyLimit(String accountId, double dailyLimit) {
        String sql = "UPDATE accounts SET daily_limit = ? WHERE account_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, dailyLimit);
            ps.setString(2, accountId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int getAccountCount() {
        String sql = "SELECT COUNT(*) FROM accounts WHERE is_admin = 0";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public double getTotalBalance() {
        String sql = "SELECT COALESCE(SUM(balance), 0) FROM accounts WHERE is_admin = 0";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Account extractAccount(ResultSet rs) throws SQLException {
        Account account = new Account();
        account.setAccountId(rs.getString("account_id"));
        account.setPassword(rs.getString("password"));
        account.setName(rs.getString("name"));
        account.setBalance(rs.getDouble("balance"));
        account.setAccountType(rs.getString("account_type"));
        account.setAdmin(rs.getBoolean("is_admin"));
        account.setFrozen(rs.getBoolean("is_frozen"));
        account.setLocked(rs.getBoolean("is_locked"));
        account.setFailedAttempts(rs.getInt("failed_attempts"));
        account.setDailyLimit(rs.getDouble("daily_limit"));
        account.setCreateTime(rs.getString("create_time"));
        return account;
    }
}
