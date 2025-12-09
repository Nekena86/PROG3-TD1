package hei.school;

import java.time.Instant;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        DBConnection dbConn = new DBConnection(
                "jdbc:postgresql://localhost:5432/product_management_db",
                "product_manager_user",
                "123456"
        );


        DataRetriever retriever = new DataRetriever(dbConn);


        System.out.println("=== Toutes les catégories ===");
        List<Category> categories = retriever.getAllCategories();
        categories.forEach(System.out::println);

        System.out.println("\n=== Produits page 1, size 3 ===");
        retriever.getProductList(1, 3).forEach(System.out::println);

        System.out.println("\n=== Produits filtrés (name contains 'Phone', category 'Electronics') ===");
        retriever.getProductsByCriteria("Phone", "Electronics", null, null)
                .forEach(System.out::println);

        System.out.println("\n=== Produits filtrés + pagination (page 1 size 2, created in 2025) ===");
        Instant min = Instant.parse("2025-01-01T00:00:00Z");
        Instant max = Instant.parse("2025-12-31T23:59:59Z");
        retriever.getProductsByCriteria(null, null, min, max, 1, 2).forEach(System.out::println);
    }
}