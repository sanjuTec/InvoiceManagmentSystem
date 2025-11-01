package dao;

import model.Item;
import util.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import static app.DBConnection.getConnection;

public class ItemDAO {
    public int save(Item item) throws SQLException {
        String sql = "INSERT INTO items(item_name, item_code, image_path, cost, wholesale_price, retail_price, label_price, credit_price, category_id, status, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)){
            ps.setString(1, item.getItemName());
            ps.setString(2, item.getItemCode());
            ps.setString(3, item.getImagePath());
            ps.setDouble(4, item.getCost());
            ps.setDouble(5, item.getWholesalePrice());
            ps.setDouble(6, item.getRetailPrice());
            ps.setDouble(7, item.getLabelPrice());
            ps.setDouble(8, item.getCreditPrice());
            ps.setInt(9, item.getCategoryId());
            ps.setString(10, item.getStatus());
            ps.setTimestamp(11, new java.sql.Timestamp(System.currentTimeMillis()));
            return ps.executeUpdate();
        }
    }

    public List<Item> findAll() throws SQLException{
        List<Item> list = new ArrayList<>();
        String sql = "SELECT * FROM items";
        try(Connection c = getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Item item = new Item();
                item.setId(rs.getInt("id"));
                item.setItemName(rs.getString("item_name"));
                item.setItemCode(rs.getString("item_code"));
                item.setImagePath(rs.getString("image_path"));
                item.setCost(rs.getDouble("cost"));
                item.setWholesalePrice(rs.getDouble("wholesale_price"));
                item.setRetailPrice(rs.getDouble("retail_price"));
                item.setLabelPrice(rs.getDouble("label_price"));
                item.setCreditPrice(rs.getDouble("credit_price"));

                int catId = rs.getInt("category_id");
                Category cat = Category.formId(catId);
                item.setCategoryName(cat != null ? cat.getName():"Unknown");

                item.setStatus(rs.getString("status"));
                item.setDate(rs.getTimestamp("created_at"));
                list.add(item);
            }
        }
        return list;
    }

    public List<Item> findAllActive() throws SQLException {
        List<Item> list = new ArrayList<>();
        String sql = "SELECT * FROM items WHERE is_deleted = 0";

        try (Connection c = getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Item item = new Item();
                item.setId(rs.getInt("id"));
                item.setItemName(rs.getString("item_name"));
                item.setItemCode(rs.getString("item_code"));
                item.setImagePath(rs.getString("image_path"));
                item.setCost(rs.getDouble("cost"));
                item.setWholesalePrice(rs.getDouble("wholesale_price"));
                item.setRetailPrice(rs.getDouble("retail_price"));
                item.setLabelPrice(rs.getDouble("label_price"));
                item.setCreditPrice(rs.getDouble("credit_price"));

                int catId = rs.getInt("category_id");
                Category cat = Category.formId(catId);
                item.setCategoryName(cat != null ? cat.getName() : "Unknown");
                item.setStatus(rs.getString("status"));
                item.setDate(rs.getTimestamp("created_at"));
                item.setDeleted(rs.getBoolean("is_deleted"));

                list.add(item);
            }
        }
        return list;
    }

    public int softDeleteByCode(String itemCode) throws SQLException {
        String sql = "UPDATE items SET is_deleted = 1 WHERE item_code = ?";
        try (Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, itemCode);
            return ps.executeUpdate();
        }
    }

    public Item findByCode(String code) throws SQLException {
        String sql = "SELECT * FROM items  WHERE item_code=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Item item = new Item();
                    item.setItemCode(rs.getString("item_code"));
                    item.setItemName(rs.getString("item_name"));

                    int catId =rs.getInt("category_id");
                    Category cat = Category.formId(catId);
                    item.setCategoryName(cat != null ? cat.getName():"Unknown");

                    item.setCost(rs.getDouble("cost"));
                    item.setWholesalePrice(rs.getDouble("wholesale_price"));
                    item.setRetailPrice(rs.getDouble("retail_price"));
                    item.setLabelPrice(rs.getDouble("label_price"));
                    item.setCreditPrice(rs.getDouble("credit_price"));
                    item.setStatus(rs.getString("status"));
                    item.setImagePath(rs.getString("image_path"));
                    item.setDate(rs.getTimestamp("created_at"));
                    return item;
                }
            }
        }
        return null;
    }

    public void update(Item item) throws SQLException {
        String sql = "UPDATE items SET item_name=?, category_id=?, cost=?, wholesale_price=?, retail_price=?, " +
                "label_price=?, credit_price=?, status=?, image_path=?,created_at=? WHERE item_code=?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, item.getItemName());
            ps.setInt(2, item.getCategoryId());
            ps.setDouble(3, item.getCost());
            ps.setDouble(4, item.getWholesalePrice());
            ps.setDouble(5, item.getRetailPrice());
            ps.setDouble(6, item.getLabelPrice());
            ps.setDouble(7, item.getCreditPrice());
            ps.setString(8, item.getStatus());
            ps.setString(9, item.getImagePath());
            ps.setTimestamp(10, new java.sql.Timestamp(System.currentTimeMillis()));
            ps.setString(11, item.getItemCode());

            System.out.println("=== Debug: Updating Item ===");
            System.out.println("Item Name      : " + item.getItemName());
            System.out.println("Category ID    : " + item.getCategoryId());
            System.out.println("Cost           : " + item.getCost());
            System.out.println("Wholesale Price: " + item.getWholesalePrice());
            System.out.println("Retail Price   : " + item.getRetailPrice());
            System.out.println("Label Price    : " + item.getLabelPrice());
            System.out.println("Credit Price   : " + item.getCreditPrice());
            System.out.println("Status         : " + item.getStatus());
            System.out.println("Image Path     : " + item.getImagePath());
            System.out.println("Updated Time   : " + new java.sql.Timestamp(System.currentTimeMillis()));
            System.out.println("Item Code (WHERE): " + item.getItemCode());
            System.out.println("===================================");
            ps.executeUpdate();
        }
    }

    public int deleteByCode(String itemCode) throws SQLException{
        String sql = "DELETE FROM items WHERE item_code =?";
        try(Connection c = getConnection(); PreparedStatement ps = c.prepareStatement(sql)){
            ps.setString(1,itemCode);
            return  ps.executeUpdate();
        }
    }

    public List<Item> search(String keyword) throws SQLException {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT i.*, c.name AS category_name FROM items i " +
                "JOIN categories c ON i.category_id = c.id " +
                "WHERE i.item_name LIKE ? OR i.item_code LIKE ? OR c.name LIKE ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String likeValue = "%" + keyword + "%";
            ps.setString(1, likeValue);
            ps.setString(2, likeValue);
            ps.setString(3, likeValue);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Item item = new Item();

                item.setId(rs.getInt("id"));
                item.setItemCode(rs.getString("item_code"));
                item.setItemName(rs.getString("item_name"));
                item.setCategoryId(rs.getInt("category_id"));
                item.setCategoryName(rs.getString("category_name"));
                item.setCost(rs.getDouble("cost"));
                item.setWholesalePrice(rs.getDouble("wholesale_price"));
                item.setRetailPrice(rs.getDouble("retail_price"));
                item.setLabelPrice(rs.getDouble("label_price"));
                item.setCreditPrice(rs.getDouble("credit_price"));
                item.setStatus(rs.getString("status"));
                item.setImagePath(rs.getString("image_path"));
                item.setDate(rs.getTimestamp("created_at"));

                items.add(item);
            }
        }

        return items;
    }

}
