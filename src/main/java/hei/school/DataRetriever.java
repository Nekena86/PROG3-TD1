package hei.school;


import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class DataRetriever {
    private final DBConnection dbConnection;

    public DataRetriever(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    public List<Category> getAllCategories() {
        List<Category> result = new ArrayList<>();

        String sql = "SELECT id, name FROM product_category ORDER BY id";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Category c = new Category(rs.getInt("id"), rs.getString("name"));
                result.add(c);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur getAllCategories", e);
        }
        return result;
    }

    public List<Product> getProductList(int page, int size) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;

        List<Product> result = new ArrayList<>();
        String sql = "SELECT id, name, price, creation_datetime FROM product ORDER BY id LIMIT ? OFFSET ?";

        int offset = (page - 1) * size;

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, size);
            ps.setInt(2, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product p = mapRowToProduct(rs);
                    result.add(p);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur getProductList", e);
        }

        return result;
    }

    public List<Product> getProductsByCriteria(String productName,
                                               String categoryName,
                                               Instant creationMin,
                                               Instant creationMax) {
        return getProductsByCriteria(productName, categoryName, creationMin, creationMax, -1, -1);
    }


    public List<Product> getProductsByCriteria(String productName,
                                               String categoryName,
                                               Instant creationMin,
                                               Instant creationMax,
                                               int page,
                                               int size) {
        List<Product> result = new ArrayList<>();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT DISTINCT p.id, p.name, p.price, p.creation_datetime ")
                .append("FROM product p ")
                .append("LEFT JOIN product_category pc ON pc.product_id = p.id ")
                .append("WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (productName != null && !productName.isBlank()) {
            sql.append("AND p.name ILIKE ? ");
            params.add("%" + productName + "%");
        }

        if (categoryName != null && !categoryName.isBlank()) {
            sql.append("AND pc.name ILIKE ? ");
            params.add("%" + categoryName + "%");
        }

        if (creationMin != null) {
            sql.append("AND p.creation_datetime >= ? ");
            params.add(Timestamp.from(creationMin));
        }

        if (creationMax != null) {
            sql.append("AND p.creation_datetime <= ? ");
            params.add(Timestamp.from(creationMax));
        }

        sql.append("ORDER BY p.id ");

        boolean doPagination = (page > 0 && size > 0);
        if (doPagination) {
            sql.append("LIMIT ? OFFSET ? ");
        }

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            // set params
            int idx = 1;
            for (Object o : params) {
                if (o instanceof String) {
                    ps.setString(idx++, (String) o);
                } else if (o instanceof Timestamp) {
                    ps.setTimestamp(idx++, (Timestamp) o);
                } else {
                    ps.setObject(idx++, o);
                }
            }

            if (doPagination) {
                ps.setInt(idx++, size);
                ps.setInt(idx, (page - 1) * size);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRowToProduct(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur getProductsByCriteria", e);
        }

        return result;
    }

    private Product mapRowToProduct(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        double price = rs.getDouble("price");
        Timestamp ts = rs.getTimestamp("creation_datetime");
        Instant creation = ts != null ? ts.toInstant() : null;
        return new Product(id, name, price, creation);
    }
}