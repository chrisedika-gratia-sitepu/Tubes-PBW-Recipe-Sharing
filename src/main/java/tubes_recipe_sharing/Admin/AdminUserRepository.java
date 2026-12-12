package tubes_recipe_sharing.Admin;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class AdminUserRepository {

    private static final RowMapper<UserSummary> USER_MAPPER = (rs, rowNum) -> new UserSummary(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("full_name"),
            rs.getString("role"),
            rs.getInt("recipe_count")
    );

    private final JdbcTemplate jdbcTemplate;

    public AdminUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Ambil pengguna ber-role "user" beserta jumlah resep yang mereka buat.
    // Akun admin tidak ditampilkan. keyword null/"" berarti tampilkan semua.
    public List<UserSummary> search(String keyword) {
        String term = keyword == null ? "" : keyword.trim().toLowerCase();
        String pattern = "%" + term + "%";

        String sql = """
                SELECT u.id, u.username, u.full_name, u.role, COUNT(r.id) AS recipe_count
                FROM users u
                LEFT JOIN recipes r ON r.user_id = u.id
                WHERE LOWER(u.role) = 'user'
                  AND (LOWER(u.username) LIKE ? OR LOWER(u.full_name) LIKE ?)
                GROUP BY u.id
                ORDER BY LOWER(u.full_name) ASC, LOWER(u.username) ASC
                """;

        return jdbcTemplate.query(sql, USER_MAPPER, pattern, pattern);
    }

    // Hapus pengguna. Resep miliknya otomatis ikut terhapus karena FK
    // recipes.user_id memakai ON DELETE CASCADE di database.
    public int deleteById(Integer id) {
        return jdbcTemplate.update("DELETE FROM users WHERE id = ?", id);
    }
}
