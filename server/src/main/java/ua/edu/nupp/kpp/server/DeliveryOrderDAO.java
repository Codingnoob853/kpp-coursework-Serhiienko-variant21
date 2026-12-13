package ua.edu.nupp.kpp.server;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DeliveryOrderDAO {

    public void add(DeliveryOrder order) throws SQLException {
        String sql = "INSERT INTO delivery_order (shipment_id, client_id, courier_id, order_date, status, total_cost, planned_hours, delay_minutes, f1, f2, f3, risk_index) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, order.getShipmentId());
            ps.setLong(2, order.getClientId());
            ps.setLong(3, order.getCourierId());
            ps.setString(4, order.getOrderDate());
            ps.setString(5, order.getStatus());
            ps.setDouble(6, order.getTotalCost());
            ps.setDouble(7, order.getPlannedHours());
            ps.setDouble(8, order.getDelayMinutes());
            ps.setDouble(9, order.getF1());
            ps.setDouble(10, order.getF2());
            ps.setDouble(11, order.getF3());
            ps.setDouble(12, order.getRiskIndex());
            ps.executeUpdate();
        }
    }

    public List<DeliveryOrder> getAll() throws SQLException {
        String sql = "SELECT id, shipment_id, client_id, courier_id, order_date, status, total_cost, planned_hours, delay_minutes, f1, f2, f3, risk_index FROM delivery_order ORDER BY id";
        List<DeliveryOrder> orders = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                orders.add(mapRow(rs));
            }
        }
        return orders;
    }

    public void updateStatus(long id, String status) throws SQLException {
        String sql = "UPDATE delivery_order SET status = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    public DeliveryOrder getById(long id) throws SQLException {
        String sql = "SELECT id, shipment_id, client_id, courier_id, order_date, status, total_cost, planned_hours, delay_minutes, f1, f2, f3, risk_index FROM delivery_order WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public void update(DeliveryOrder order) throws SQLException {
        String sql = "UPDATE delivery_order SET shipment_id = ?, client_id = ?, courier_id = ?, order_date = ?, status = ?, total_cost = ?, planned_hours = ?, delay_minutes = ?, f1 = ?, f2 = ?, f3 = ?, risk_index = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, order.getShipmentId());
            ps.setLong(2, order.getClientId());
            ps.setLong(3, order.getCourierId());
            ps.setString(4, order.getOrderDate());
            ps.setString(5, order.getStatus());
            ps.setDouble(6, order.getTotalCost());
            ps.setDouble(7, order.getPlannedHours());
            ps.setDouble(8, order.getDelayMinutes());
            ps.setDouble(9, order.getF1());
            ps.setDouble(10, order.getF2());
            ps.setDouble(11, order.getF3());
            ps.setDouble(12, order.getRiskIndex());
            ps.setLong(13, order.getId());
            ps.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM delivery_order WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private DeliveryOrder mapRow(ResultSet rs) throws SQLException {
        return new DeliveryOrder(
                rs.getLong("id"),
                rs.getLong("client_id"),
                rs.getLong("courier_id"),
                rs.getLong("shipment_id"),
                rs.getString("order_date"),
                rs.getString("status"),
                rs.getDouble("total_cost"),
                rs.getDouble("planned_hours"),
                rs.getDouble("delay_minutes"),
                rs.getDouble("f1"),
                rs.getDouble("f2"),
                rs.getDouble("f3"),
                rs.getDouble("risk_index")
        );
    }
}