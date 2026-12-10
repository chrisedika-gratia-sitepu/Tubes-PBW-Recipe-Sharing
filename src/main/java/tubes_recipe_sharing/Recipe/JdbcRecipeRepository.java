package tubes_recipe_sharing.Recipe;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcRecipeRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 1. Mapper untuk mengubah baris tabel categories menjadi objek Category
    private final RowMapper<Category> categoryRowMapper = (rs, rowNum) -> new Category(
            rs.getInt("id"),
            rs.getString("name")
    );

    // 2. Mapper untuk mengubah hasil JOIN recipes + categories menjadi objek Recipe
    private final RowMapper<Recipe> recipeRowMapper = (rs, rowNum) -> {
        Recipe recipe = new Recipe();
        recipe.setId(rs.getInt("id"));
        recipe.setUserId(rs.getInt("user_id"));
        recipe.setTitle(rs.getString("title"));
        recipe.setDescription(rs.getString("description"));
        recipe.setInstructions(rs.getString("instructions"));
        // Samakan format path foto agar selalu diawali "/" (data lama ada yang menyimpan "uploads/...")
        String photoPath = rs.getString("photo_path");
        if (photoPath != null && !photoPath.startsWith("/") && !photoPath.contains("://")) {
            photoPath = "/" + photoPath;
        }
        recipe.setPhotoPath(photoPath);

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            recipe.setCreatedAt(createdAt.toLocalDateTime());
        }

        // Ambil category_id & category_name (bisa null jika belum punya kategori)
        int categoryId = rs.getInt("category_id");
        if (!rs.wasNull()) {
            recipe.setCategoryId(categoryId);
        }
        recipe.setCategoryName(rs.getString("category_name"));

        return recipe;
    };

    // Mapper resep + nama pembuat (dipakai query yang menyertakan JOIN ke tabel users)
    private final RowMapper<Recipe> recipeWithAuthorMapper = (rs, rowNum) -> {
        Recipe recipe = recipeRowMapper.mapRow(rs, rowNum);
        recipe.setAuthorName(rs.getString("author_name"));
        return recipe;
    };

    // Query dasar resep + nama pembuat + kategori.
    // LEFT JOIN LATERAL + string_agg membuat resep yang punya lebih dari satu kategori
    // tetap muncul SATU baris (kategori digabung), bukan berulang seperti JOIN biasa.
    private static final String RECIPE_SELECT = """
            SELECT r.id, r.user_id, r.title, r.description, r.instructions, r.photo_path, r.created_at,
                   c.category_id, c.category_name,
                   u.full_name AS author_name
            FROM recipes r
            JOIN users u ON r.user_id = u.id
            LEFT JOIN LATERAL (
                SELECT MIN(cat.id) AS category_id,
                       string_agg(cat.name, ', ' ORDER BY cat.name) AS category_name
                FROM recipe_categories rc
                JOIN categories cat ON rc.category_id = cat.id
                WHERE rc.recipe_id = r.id
            ) c ON TRUE
            """;

    // Mengambil semua daftar kategori untuk dropdown form
    public List<Category> findAllCategories() {
        String sql = "SELECT id, name FROM categories ORDER BY name ASC";
        return jdbcTemplate.query(sql, categoryRowMapper);
    }

    // READ: Mengambil semua resep milik user tertentu (untuk Dashboard Pengguna)
    public List<Recipe> findByUserId(Integer userId) {
        String sql = RECIPE_SELECT + " WHERE r.user_id = ? ORDER BY r.created_at DESC, r.id DESC";
        return jdbcTemplate.query(sql, recipeWithAuthorMapper, userId);
    }

    // READ ONE: Mengambil 1 resep milik user tertentu (untuk form Edit)
    public Optional<Recipe> findByIdAndUserId(Integer recipeId, Integer userId) {
        String sql = RECIPE_SELECT + " WHERE r.id = ? AND r.user_id = ?";
        List<Recipe> results = jdbcTemplate.query(sql, recipeWithAuthorMapper, recipeId, userId);
        return results.stream().findFirst();
    }

    // CREATE: Menyimpan resep baru ke tabel recipes + relasinya ke recipe_categories
    public void save(Recipe recipe) {
        String insertRecipeSql = """
                INSERT INTO recipes (user_id, title, description, instructions, photo_path)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;

        Integer newRecipeId = jdbcTemplate.queryForObject(
                insertRecipeSql,
                Integer.class,
                recipe.getUserId(),
                recipe.getTitle(),
                recipe.getDescription(),
                recipe.getInstructions(),
                recipe.getPhotoPath()
        );

        if (newRecipeId != null && recipe.getCategoryId() != null) {
            String insertCategorySql = "INSERT INTO recipe_categories (recipe_id, category_id) VALUES (?, ?)";
            jdbcTemplate.update(insertCategorySql, newRecipeId, recipe.getCategoryId());
        }
    }

    // UPDATE: Memperbarui data resep & kategorinya (hanya jika milik user tersebut)
    public void update(Recipe recipe) {
        String updateRecipeSql = """
                UPDATE recipes
                SET title = ?, description = ?, instructions = ?, photo_path = ?
                WHERE id = ? AND user_id = ?
                """;

        int updatedRows = jdbcTemplate.update(
                updateRecipeSql,
                recipe.getTitle(),
                recipe.getDescription(),
                recipe.getInstructions(),
                recipe.getPhotoPath(),
                recipe.getId(),
                recipe.getUserId()
        );

        // Jika resep berhasil diupdate, perbarui juga relasi kategorinya
        if (updatedRows > 0 && recipe.getCategoryId() != null) {
            jdbcTemplate.update("DELETE FROM recipe_categories WHERE recipe_id = ?", recipe.getId());
            jdbcTemplate.update(
                    "INSERT INTO recipe_categories (recipe_id, category_id) VALUES (?, ?)",
                    recipe.getId(),
                    recipe.getCategoryId()
            );
        }
    }

    // DELETE: Menghapus resep milik user tersebut (relasi di recipe_categories otomatis ikut terhapus karena ON DELETE CASCADE)
    public void deleteByIdAndUserId(Integer recipeId, Integer userId) {
        String sql = "DELETE FROM recipes WHERE id = ? AND user_id = ?";
        jdbcTemplate.update(sql, recipeId, userId);
    }

        // READ ALL (Untuk Beranda): Ambil resep terbaru beserta nama pembuat & kategorinya
    public List<Recipe> findLatestRecipes(int limit) {
        String sql = RECIPE_SELECT + " ORDER BY r.created_at DESC, r.id DESC LIMIT ?";
        return jdbcTemplate.query(sql, recipeWithAuthorMapper, limit);
    }

    // READ ALL (Untuk Halaman "Lihat Semua Resep")
    public List<Recipe> findAllRecipes() {
        String sql = RECIPE_SELECT + " ORDER BY r.created_at DESC, r.id DESC";
        return jdbcTemplate.query(sql, recipeWithAuthorMapper);
    }

    // READ PUBLIC ONE (Untuk Halaman Detail Resep): Ambil 1 resep beserta nama pembuat & kategorinya
    public Optional<Recipe> findPublicById(Integer recipeId) {
        String sql = RECIPE_SELECT + " WHERE r.id = ?";
        List<Recipe> results = jdbcTemplate.query(sql, recipeWithAuthorMapper, recipeId);
        return results.stream().findFirst();
    }
}