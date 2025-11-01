package dao;

import app.DBConnection;
import model.Invoice;
import model.InvoiceItem;
import model.Item;

import javax.swing.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAO {

    // Save invoice and its items in a transaction
    public void saveInvoice(Invoice invoice) throws SQLException {
        String insertInvoiceSql = "INSERT INTO invoices (invoice_number, billing_type, subtotal, discount, grand_total, status) VALUES (?, ?, ?, ?, ?, ?)";
        String insertItemSql = "INSERT INTO invoice_items (invoice_id, item_id, quantity, price, total) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psInvoice = conn.prepareStatement(insertInvoiceSql, Statement.RETURN_GENERATED_KEYS)) {
                psInvoice.setString(1, invoice.getInvoiceNumber());
                psInvoice.setString(2, invoice.getBillingType());
                psInvoice.setDouble(3, invoice.getSubtotal());
                psInvoice.setDouble(4, invoice.getDiscount());
                psInvoice.setDouble(5, invoice.getGrandTotal());
                psInvoice.setString(6, invoice.getStatus());
                psInvoice.executeUpdate();

                try (ResultSet rs = psInvoice.getGeneratedKeys()) {
                    if (rs.next()) {
                        int invoiceId = rs.getInt(1);
                        invoice.setId(invoiceId);

                        try (PreparedStatement psItem = conn.prepareStatement(insertItemSql)) {
                            for (InvoiceItem item : invoice.getItems()) {
                                psItem.setInt(1, invoiceId);
                                psItem.setInt(2, item.getItemId());
                                psItem.setInt(3, item.getQuantity());
                                psItem.setDouble(4, item.getPrice());
                                psItem.setDouble(5, item.getTotal());
                                psItem.addBatch();
                            }
                            psItem.executeBatch();
                        }
                        conn.commit();
                    } else {
                        conn.rollback();
                        throw new SQLException("Failed to obtain invoice id.");
                    }
                }
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Get all invoices
    public List<Invoice> getAllInvoices() throws SQLException {
        List<Invoice> list = new ArrayList<>();
        String sql = "SELECT id, invoice_number, invoice_date, billing_type, subtotal, discount, grand_total, status " +
                "FROM invoices ORDER BY invoice_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Invoice inv = new Invoice();
                inv.setId(rs.getInt("id"));
                inv.setInvoiceNumber(rs.getString("invoice_number"));
                inv.setInvoiceDate(rs.getTimestamp("invoice_date"));
                inv.setBillingType(rs.getString("billing_type"));
                inv.setSubtotal(rs.getDouble("subtotal"));
                inv.setDiscount(rs.getDouble("discount"));
                inv.setGrandTotal(rs.getDouble("grand_total"));
                inv.setStatus(rs.getString("status"));
                list.add(inv);
            }
        }
        return list;
    }

    // Get invoice with items by invoice number
    public Invoice getInvoiceWithItems(String invoiceNumber) {
        Invoice invoice = null;

        String invoiceQuery = "SELECT * FROM invoices WHERE invoice_number = ?";
        String itemQuery = "SELECT ii.id AS invoice_item_id, ii.item_id, ii.quantity, ii.price, ii.total, i.item_name " +
                "FROM invoice_items ii " +
                "JOIN items i ON ii.item_id = i.id " +
                "WHERE ii.invoice_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(invoiceQuery)) {

            pst.setString(1, invoiceNumber);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    invoice = new Invoice();
                    invoice.setId(rs.getInt("id"));
                    invoice.setInvoiceNumber(rs.getString("invoice_number"));
                    invoice.setInvoiceDate(rs.getTimestamp("invoice_date"));
                    invoice.setBillingType(rs.getString("billing_type"));
                    invoice.setSubtotal(rs.getDouble("subtotal"));
                    invoice.setDiscount(rs.getDouble("discount"));
                    invoice.setGrandTotal(rs.getDouble("grand_total"));
                    invoice.setStatus(rs.getString("status"));

                    try (PreparedStatement pst2 = conn.prepareStatement(itemQuery)) {
                        pst2.setInt(1, invoice.getId());
                        try (ResultSet rs2 = pst2.executeQuery()) {
                            List<InvoiceItem> items = new ArrayList<>();
                            while (rs2.next()) {
                                InvoiceItem item = new InvoiceItem();
                                item.setItemId(rs2.getInt("item_id"));
                                item.setItemName(rs2.getString("item_name"));
                                item.setQuantity(rs2.getInt("quantity"));
                                item.setPrice(rs2.getDouble("price"));
                                item.setTotal(rs2.getDouble("total"));
                                items.add(item);
                            }
                            invoice.setItems(items);
                        }
                    }
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error fetching invoice: " + ex.getMessage());
        }

        return invoice;
    }


    // Cancel invoice
    public boolean cancelInvoice(String invoiceNumber) throws SQLException {
        String sql = "UPDATE invoices SET status = 'CANCELED' WHERE invoice_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, invoiceNumber);
            int updated = ps.executeUpdate();
            return updated > 0;
        }
    }

    // Search invoices by number and date range
    public List<Invoice> searchInvoices(String invoiceNumber, java.util.Date startDate, java.util.Date endDate) throws SQLException {
        List<Invoice> list = new ArrayList<>();
        String sql = "SELECT id, invoice_number, invoice_date, billing_type, subtotal, discount, grand_total, status FROM invoices WHERE 1=1";

        if (invoiceNumber != null && !invoiceNumber.isEmpty()) {
            sql += " AND invoice_number LIKE ?";
        }
        if (startDate != null) {
            sql += " AND invoice_date >= ?";
        }
        if (endDate != null) {
            sql += " AND invoice_date <= ?";
        }
        sql += " ORDER BY invoice_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int paramIndex = 1;
            if (invoiceNumber != null && !invoiceNumber.isEmpty()) {
                ps.setString(paramIndex++, "%" + invoiceNumber + "%");
            }
            if (startDate != null) {
                ps.setTimestamp(paramIndex++, new Timestamp(startDate.getTime()));
            }
            if (endDate != null) {
                ps.setTimestamp(paramIndex++, new Timestamp(endDate.getTime()));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Invoice inv = new Invoice();
                    inv.setId(rs.getInt("id"));
                    inv.setInvoiceNumber(rs.getString("invoice_number"));
                    inv.setInvoiceDate(rs.getTimestamp("invoice_date"));
                    inv.setBillingType(rs.getString("billing_type"));
                    inv.setSubtotal(rs.getDouble("subtotal"));
                    inv.setDiscount(rs.getDouble("discount"));
                    inv.setGrandTotal(rs.getDouble("grand_total"));
                    inv.setStatus(rs.getString("status"));
                    list.add(inv);
                }
            }
        }
        return list;
    }
}
