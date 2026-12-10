package tubes_recipe_sharing.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// @Repository menandakan class ini bertugas untuk komunikasi antara Java dan database PostgreSQL
@Repository
public class JdbcUserRepository implements UserRepository {

    private final JdbcTemplate jdbcTemplate;

    // constructor untuk menerima JdbcTemplate dari Spring
    public JdbcUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // simpan data pengguna baru ke tabel users
    @Override
    public void save(User user) {
        // Query untuk memasukkan data pengguna baru (kolom id diisi otomatis oleh database)
        String sql = "INSERT INTO users (username, full_name, password_hash, role) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, user.getUsername(), user.getFullName(), user.getPasswordHash(), user.getRole());
    }

    // mencari pengguna berdasarkan username (untuk validasi duplikat saat register dan saat login)
    @Override
    public Optional<User> findByUsername(String username) {
        // Kolom username bertipe CITEXT (case-insensitive) di PostgreSQL, tetapi parameter
        // dari JDBC dikirim sebagai VARCHAR sehingga perbandingan biasa jadi case-sensitive.
        // Gunakan LOWER() agar login tetap tidak membedakan huruf besar/kecil.
        String sql = "SELECT * FROM users WHERE LOWER(username) = LOWER(?)";

        // menjalankan query dan mengubah hasilnya menjadi objek User lewat mapRowToUser
        List<User> results = jdbcTemplate.query(
            sql,
            this::mapRowToUser,
            username
        );

        // jika pengguna tidak ditemukan kembalikan Optional.empty(), jika ditemukan ambil data pertama
        return results.isEmpty()
            ? Optional.empty()
            : Optional.of(results.get(0));
    }

    // mengubah satu baris hasil query database menjadi objek User
    private User mapRowToUser(ResultSet resultSet, int rowNum) throws SQLException {
        return new User(
            resultSet.getInt("id"),
            resultSet.getString("username"),
            resultSet.getString("full_name"),
            resultSet.getString("password_hash"),
            resultSet.getString("role")
        );
    }
}