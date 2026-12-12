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

    // Mengambil semua daftar kategori untuk form
    public List<Category> findAllCategories() {
        String sql = "SELECT id, name FROM categories ORDER BY name ASC";
        return jdbcTemplate.query(sql, categoryRowMapper);
    }

    // Helper: Mengambil daftar ID kategori milik satu resep (untuk auto-centang checkbox saat Edit)
    public List<Integer> findCategoryIdsByRecipeId(Integer recipeId) {
        String sql = "SELECT category_id FROM recipe_categories WHERE recipe_id = ? ORDER BY category_id ASC";
        return jdbcTemplate.queryForList(sql, Integer.class, recipeId);
    }

    // READ: Mengambil semua resep milik user tertentu (untuk Dashboard Pengguna).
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
            recipe.setCategoryIds(findCategoryIdsByRecipeId(recipe.getId()));
            return recipe;
        }, userId);
    }

    // SEARCH (Dashboard Pengguna): Mencari resep milik user tertentu berdasarkan judul atau deskripsi
    public List<Recipe> searchByUserIdAndKeyword(Integer userId, String keyword) {
        String sql = """
                SELECT r.id, r.user_id, r.title, r.description, r.instructions, r.photo_path, r.created_at,
                       STRING_AGG(DISTINCT c.name, ', ' ORDER BY c.name) AS category_name
                FROM recipes r
                LEFT JOIN recipe_categories rc ON r.id = rc.recipe_id
                LEFT JOIN categories c ON rc.category_id = c.id
                WHERE r.user_id = ?
                  AND (r.title ILIKE ? OR r.description ILIKE ?)
                GROUP BY r.id
                ORDER BY r.created_at DESC
                """;

        String pattern = "%" + keyword.trim() + "%";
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
            recipe.setCategoryIds(findCategoryIdsByRecipeId(recipe.getId()));
            return recipe;
        }, userId, pattern, pattern);
    }

    // READ ONE: Mengambil 1 resep milik user tertentu (untuk form Edit) lengkap dengan daftar categoryIds
    public Optional<Recipe> findByIdAndUserId(Integer recipeId, Integer userId) {
        String sql = """
                SELECT r.id, r.user_id, r.title, r.description, r.instructions, r.photo_path, r.created_at,
                       STRING_AGG(DISTINCT c.name, ', ' ORDER BY c.name) AS category_name
                FROM recipes r
                LEFT JOIN recipe_categories rc ON r.id = rc.recipe_id
                LEFT JOIN categories c ON rc.category_id = c.id
                WHERE r.id = ? AND r.user_id = ?
                GROUP BY r.id
                """;
        List<Recipe> results = jdbcTemplate.query(sql, (rs, rowNum) -> {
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
            recipe.setCategoryIds(findCategoryIdsByRecipeId(recipe.getId()));
            return recipe;
        }, recipeId, userId);

        return results.stream().findFirst();
    }

    // CREATE: Menyimpan resep baru ke tabel recipes + banyak relasi ke recipe_categories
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

        if (newRecipeId != null) {
            saveRecipeCategories(newRecipeId, recipe);
        }
    }

    // UPDATE: Memperbarui data resep & banyak kategorinya (hanya jika milik user tersebut)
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

        if (updatedRows > 0) {
            jdbcTemplate.update("DELETE FROM recipe_categories WHERE recipe_id = ?", recipe.getId());
            saveRecipeCategories(recipe.getId(), recipe);
        }
    }

    // Helper: Menyimpan daftar kategori (multi-kategori) ke tabel recipe_categories
    private void saveRecipeCategories(Integer recipeId, Recipe recipe) {
        String insertCategorySql = "INSERT INTO recipe_categories (recipe_id, category_id) VALUES (?, ?)";

        if (recipe.getCategoryIds() != null && !recipe.getCategoryIds().isEmpty()) {
            for (Integer catId : recipe.getCategoryIds()) {
                if (catId != null) {
                    jdbcTemplate.update(insertCategorySql, recipeId, catId);
                }
            }
        } else if (recipe.getCategoryId() != null) {
            jdbcTemplate.update(insertCategorySql, recipeId, recipe.getCategoryId());
        }
    }

    // DELETE: Menghapus resep milik user tersebut
    public void deleteByIdAndUserId(Integer recipeId, Integer userId) {
        String sql = "DELETE FROM recipes WHERE id = ? AND user_id = ?";
        jdbcTemplate.update(sql, recipeId, userId);
    }

    // READ ALL (Untuk Beranda): Ambil resep terbaru beserta nama pembuat & kategorinya
    public List<Recipe> findLatestRecipes(int limit) {
        return findRecipes(null, null, limit);
    }

    // READ dengan filter (Untuk Beranda)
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

    // COUNT: jumlah total resep yang cocok dengan filter
    public int countRecipes(Integer categoryId, String keyword) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM recipes r");
        List<Object> params = new ArrayList<>();

        appendRecipeFilters(sql, categoryId, keyword, params);

        Integer total = jdbcTemplate.queryForObject(sql.toString(), Integer.class, params.toArray());
        return total == null ? 0 : total;
    }

    private void appendRecipeFilters(StringBuilder sql, Integer categoryId, String keyword, List<Object> params) {
        List<String> conditions = new ArrayList<>();

        if (categoryId != null) {
            conditions.add("EXISTS (SELECT 1 FROM recipe_categories rc_filter WHERE rc_filter.recipe_id = r.id AND rc_filter.category_id = ?)");
            params.add(categoryId);
        }
        // Jika kewyord tidak null dan memastikan isinya bukan kosong atau hanya spasi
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

    // READ PUBLIC ONE (Untuk Halaman Detail Resep)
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