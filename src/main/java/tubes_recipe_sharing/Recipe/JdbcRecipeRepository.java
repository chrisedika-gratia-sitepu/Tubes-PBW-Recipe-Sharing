package tubes_recipe_sharing.Recipe;

import java.sql.Timestamp;
import java.util.ArrayList;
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
        recipe.setPhotoPath(rs.getString("photo_path"));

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

    // Mengambil semua daftar kategori untuk dropdown form
    public List<Category> findAllCategories() {
        String sql = "SELECT id, name FROM categories ORDER BY name ASC";
        return jdbcTemplate.query(sql, categoryRowMapper);
    }

    // READ: Mengambil semua resep milik user tertentu (untuk Dashboard Pengguna).
    // Kategori digabung (STRING_AGG) agar satu resep tidak tampil sebagai beberapa kartu
    // ketika resep tersebut punya lebih dari satu kategori.
    public List<Recipe> findByUserId(Integer userId) {
        String sql = """
                SELECT r.id, r.user_id, r.title, r.description, r.instructions, r.photo_path, r.created_at,
                       STRING_AGG(DISTINCT c.name, ', ' ORDER BY c.name) AS category_name
                FROM recipes r
                LEFT JOIN recipe_categories rc ON r.id = rc.recipe_id
                LEFT JOIN categories c ON rc.category_id = c.id
                WHERE r.user_id = ?
                GROUP BY r.id
                ORDER BY r.created_at DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Recipe recipe = new Recipe();
            recipe.setId(rs.getInt("id"));
            recipe.setUserId(rs.getInt("user_id"));
            recipe.setTitle(rs.getString("title"));
            recipe.setDescription(rs.getString("description"));
            recipe.setInstructions(rs.getString("instructions"));
            recipe.setPhotoPath(rs.getString("photo_path"));

            Timestamp createdAt = rs.getTimestamp("created_at");
            if (createdAt != null) {
                recipe.setCreatedAt(createdAt.toLocalDateTime());
            }

            recipe.setCategoryName(rs.getString("category_name"));
            return recipe;
        }, userId);
    }

    // READ ONE: Mengambil 1 resep milik user tertentu (untuk form Edit)
    public Optional<Recipe> findByIdAndUserId(Integer recipeId, Integer userId) {
        String sql = """
                SELECT r.id, r.user_id, r.title, r.description, r.instructions, r.photo_path, r.created_at,
                       c.id AS category_id, c.name AS category_name
                FROM recipes r
                LEFT JOIN recipe_categories rc ON r.id = rc.recipe_id
                LEFT JOIN categories c ON rc.category_id = c.id
                WHERE r.id = ? AND r.user_id = ?
                """;
        List<Recipe> results = jdbcTemplate.query(sql, recipeRowMapper, recipeId, userId);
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

        // Jika resep berhasil diupdate, sinkronkan relasi kategorinya.
        // Relasi lama selalu dilepas; kategori baru dimasukkan jika ada.
        if (updatedRows > 0) {
            jdbcTemplate.update("DELETE FROM recipe_categories WHERE recipe_id = ?", recipe.getId());

            if (recipe.getCategoryId() != null) {
                jdbcTemplate.update(
                        "INSERT INTO recipe_categories (recipe_id, category_id) VALUES (?, ?)",
                        recipe.getId(),
                        recipe.getCategoryId()
                );
            }
        }
    }

    // DELETE: Menghapus resep milik user tersebut (relasi di recipe_categories otomatis ikut terhapus karena ON DELETE CASCADE)
    public void deleteByIdAndUserId(Integer recipeId, Integer userId) {
        String sql = "DELETE FROM recipes WHERE id = ? AND user_id = ?";
        jdbcTemplate.update(sql, recipeId, userId);
    }

        // READ ALL (Untuk Beranda): Ambil resep terbaru beserta nama pembuat & kategorinya
    public List<Recipe> findLatestRecipes(int limit) {
        return findRecipes(null, null, limit);
    }

    // READ dengan filter (Untuk Beranda): filter berdasarkan kategori dan/atau kata kunci judul/deskripsi.
    // Kategori digabung (STRING_AGG) agar resep dengan banyak kategori tidak tampil sebagai kartu ganda.
    public List<Recipe> findRecipes(Integer categoryId, String keyword, int limit) {
        return queryRecipes(categoryId, keyword, limit);
    }

    // READ semua resep tanpa batas (Untuk halaman Lihat Semua)
    public List<Recipe> findRecipes(Integer categoryId, String keyword) {
        return queryRecipes(categoryId, keyword, null);
    }

    // READ satu halaman resep (Untuk paginasi halaman Lihat Semua)
    public List<Recipe> findRecipesPage(Integer categoryId, String keyword, int page, int pageSize) {
        int safePage = Math.max(1, page);
        int offset = (safePage - 1) * pageSize;
        return queryRecipes(categoryId, keyword, pageSize, offset);
    }

    // COUNT: jumlah total resep yang cocok dengan filter (untuk menghitung jumlah halaman)
    public int countRecipes(Integer categoryId, String keyword) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM recipes r");
        List<Object> params = new ArrayList<>();

        appendRecipeFilters(sql, categoryId, keyword, params);

        Integer total = jdbcTemplate.queryForObject(sql.toString(), Integer.class, params.toArray());
        return total == null ? 0 : total;
    }

    // Menambahkan kondisi filter kategori & kata kunci ke query (dipakai list maupun count)
    private void appendRecipeFilters(StringBuilder sql, Integer categoryId, String keyword, List<Object> params) {
        List<String> conditions = new ArrayList<>();

        if (categoryId != null) {
            conditions.add("EXISTS (SELECT 1 FROM recipe_categories rc_filter WHERE rc_filter.recipe_id = r.id AND rc_filter.category_id = ?)");
            params.add(categoryId);
        }

        if (keyword != null && !keyword.isBlank()) {
            conditions.add("(LOWER(r.title) LIKE ? OR LOWER(r.description) LIKE ?)");
            String like = "%" + keyword.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
        }

        if (!conditions.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", conditions));
        }
    }

    private List<Recipe> queryRecipes(Integer categoryId, String keyword, Integer limit) {
        return queryRecipes(categoryId, keyword, limit, null);
    }

    private List<Recipe> queryRecipes(Integer categoryId, String keyword, Integer limit, Integer offset) {
        StringBuilder sql = new StringBuilder("""
                SELECT r.id, r.user_id, r.title, r.description, r.instructions, r.photo_path, r.created_at,
                    MAX(u.full_name) AS author_name,
                    STRING_AGG(DISTINCT c.name, ', ' ORDER BY c.name) AS category_name
                FROM recipes r
                JOIN users u ON r.user_id = u.id
                LEFT JOIN recipe_categories rc ON r.id = rc.recipe_id
                LEFT JOIN categories c ON rc.category_id = c.id
                """);

        List<Object> params = new ArrayList<>();

        appendRecipeFilters(sql, categoryId, keyword, params);

        sql.append(" GROUP BY r.id ORDER BY r.created_at DESC");

        if (limit != null) {
            sql.append(" LIMIT ?");
            params.add(limit);

            if (offset != null) {
                sql.append(" OFFSET ?");
                params.add(offset);
            }
        }

        return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> {
            Recipe recipe = new Recipe();
            recipe.setId(rs.getInt("id"));
            recipe.setUserId(rs.getInt("user_id"));
            recipe.setTitle(rs.getString("title"));
            recipe.setDescription(rs.getString("description"));
            recipe.setInstructions(rs.getString("instructions"));
            recipe.setPhotoPath(rs.getString("photo_path"));

            Timestamp createdAt = rs.getTimestamp("created_at");
            if (createdAt != null) {
                recipe.setCreatedAt(createdAt.toLocalDateTime());
            }

            recipe.setAuthorName(rs.getString("author_name"));
            recipe.setCategoryName(rs.getString("category_name"));
            return recipe;
        }, params.toArray());
    }
    // READ PUBLIC ONE (Untuk Halaman Detail Resep): Ambil 1 resep beserta nama pembuat & kategorinya
    public Optional<Recipe> findPublicById(Integer recipeId) {
        String sql = """
                SELECT r.id, r.user_id, r.title, r.description, r.instructions, r.photo_path, r.created_at,
                    c.id AS category_id, c.name AS category_name,
                    u.full_name AS author_name
                FROM recipes r
                JOIN users u ON r.user_id = u.id
                LEFT JOIN recipe_categories rc ON r.id = rc.recipe_id
                LEFT JOIN categories c ON rc.category_id = c.id
                WHERE r.id = ?
                """;
        List<Recipe> results = jdbcTemplate.query(sql, (rs, rowNum) -> {
            Recipe recipe = recipeRowMapper.mapRow(rs, rowNum);
            recipe.setAuthorName(rs.getString("author_name"));
            return recipe;
        }, recipeId);
        return results.stream().findFirst();
    }
}