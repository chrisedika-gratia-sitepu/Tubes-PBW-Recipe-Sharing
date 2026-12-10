package tubes_recipe_sharing.Admin;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AdminUserRepository {

    private final JdbcTemplate jdbcTemplate;

    public AdminUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Ambil semua pengguna ber-role "user" beserta jumlah resep yang mereka buat.
    // Akun admin tidak ditampilkan di tabel manajemen pengguna.
    public List<UserSummary> findAllWithRecipeCount() {
        String sql = """
                SELECT u.id, u.username, u.full_name, u.role, COUNT(r.id) AS recipe_count
                FROM users u
                LEFT JOIN recipes r ON r.user_id = u.id
                WHERE LOWER(u.role) = 'user'
                GROUP BY u.id
                ORDER BY u.full_name ASC, u.username ASC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> new UserSummary(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("full_name"),
                rs.getString("role"),
                rs.getInt("recipe_count")
        ));
    }

    // Hapus pengguna. Resep miliknya otomatis ikut terhapus karena FK
    // recipes.user_id memakai ON DELETE CASCADE di database.
    public int deleteById(Integer id) {
        return jdbcTemplate.update("DELETE FROM users WHERE id = ?", id);
    }
}
