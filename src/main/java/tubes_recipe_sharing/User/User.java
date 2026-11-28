package tubes_recipe_sharing.User;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
// Class ini digunakan untuk menampung data pengguna (baik dari form maupun dari database)
public class User {

    // (diisi otomatis oleh database PostgreSQL)
    private Integer id;

    // username untuk login
    @NotBlank(message = "Username tidak boleh kosong")
    @Size(min = 4, max = 50,
          message = "Username harus antara 4 hingga 50 karakter")
    private String username;

    // nama lengkap pengguna
    @NotBlank(message = "Nama lengkap tidak boleh kosong")
    @Size(max = 100,
          message = "Nama maksimal 100 karakter")
    private String fullName;

    // password teks biasa saat input form register
    @NotBlank(message = "Password tidak boleh kosong")
    @Size(min = 4, max = 60,
          message = "Password harus antara 4 hingga 60 karakter")
    private String password;

    // konfirmasi password saat input form register
    @NotBlank(message = "Konfirmasi password tidak boleh kosong")
    private String confirmPassword;

    // simpan hasil hash password dari database (BCrypt)
    private String passwordHash;

    // role pengguna, yaitu ADMIN atau USER
    private String role;

    // constructor 5 parameter untuk mapping hasil query dari JdbcUserRepository
    public User(Integer id, String username, String fullName, String passwordHash, String role) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.passwordHash = passwordHash;
        this.role = role;
    }
}