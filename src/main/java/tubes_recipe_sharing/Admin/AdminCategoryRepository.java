package tubes_recipe_sharing.Admin;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class AdminCategoryRepository {

    private static final RowMapper<CategorySummary> CATEGORY_MAPPER = (rs, rowNum) -> new CategorySummary(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getInt("recipe_count")
    );

    private final JdbcTemplate jdbcTemplate;

    public AdminCategoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Cari kategori berdasarkan nama, urut A-Z.
    // keyword null/"" berarti tampilkan semua (pencarian case-insensitive).
    public List<CategorySummary> search(String keyword) {
        String term = keyword == null ? "" : keyword.trim().toLowerCase();
        String pattern = "%" + term + "%";

        String sql = """
                SELECT c.id, c.name, COUNT(rc.recipe_id) AS recipe_count
                FROM categories c
                LEFT JOIN recipe_categories rc ON rc.category_id = c.id
                WHERE LOWER(c.name) LIKE ?
                GROUP BY c.id
                ORDER BY LOWER(c.name) ASC
                """;

        return jdbcTemplate.query(sql, CATEGORY_MAPPER, pattern);
    }

    // Kategori dengan jumlah resep terbanyak untuk bagian "Kategori Terpopuler".
    public List<CategorySummary> findTopWithRecipeCount(int limit) {
        String sql = """
                SELECT c.id, c.name, COUNT(rc.recipe_id) AS recipe_count
                FROM categories c
                LEFT JOIN recipe_categories rc ON rc.category_id = c.id
                GROUP BY c.id
                ORDER BY recipe_count DESC, LOWER(c.name) ASC
                LIMIT ?
                """;

        return jdbcTemplate.query(sql, CATEGORY_MAPPER, limit);
    }

    // Cek apakah nama kategori sudah dipakai (tidak membedakan huruf besar/kecil).
    public boolean existsByName(String name) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM categories WHERE LOWER(name) = LOWER(?)",
                Integer.class,
                name
        );
        return count != null && count > 0;
    }

    // Simpan kategori baru ke tabel categories.
    public void save(String name) {
        jdbcTemplate.update("INSERT INTO categories (name) VALUES (?)", name);
    }

    // Hapus kategori TANPA menghapus resep.
    // Relasi di recipe_categories dilepas lebih dulu secara eksplisit,
    // sehingga resep tetap utuh walaupun constraint FK di database berubah.
    @Transactional
    public int deleteById(Integer id) {
        jdbcTemplate.update("DELETE FROM recipe_categories WHERE category_id = ?", id);
        return jdbcTemplate.update("DELETE FROM categories WHERE id = ?", id);
    }
}
