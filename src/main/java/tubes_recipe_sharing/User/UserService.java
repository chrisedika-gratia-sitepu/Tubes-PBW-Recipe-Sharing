package tubes_recipe_sharing.User;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// @Service menandakan class ini sebagai komponen layanan yang berisi logika bisnis aplikasi
@Service
public class UserService {

    // dependensi untuk mengakses operasi database pada tabel users
    private final UserRepository userRepository;

    // dependensi untuk melakukan hashing dan pencocokan password (BCrypt)
    private final PasswordEncoder passwordEncoder;

    // constructor injection: Spring otomatis menyuntikkan implementasi Repository dan PasswordEncoder
    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // proses pendaftaran pengguna baru; mengembalikan true jika berhasil, false jika gagal
    public boolean register(User request) {

        // 1. validasi sisi server: memastikan password dan konfirmasi password tidak kosong dan sama persis
        if (request.getPassword() == null || !request.getPassword().equals(request.getConfirmPassword())) {
            return false;
        }

        // 2. memeriksa apakah username sudah terdaftar di database
        Optional<User> existingUser =
                userRepository.findByUsername(request.getUsername());

        // jika username sudah ada, batalkan pendaftaran untuk menjaga keunikan username
        if (existingUser.isPresent()) {
            return false;
        }

        // 3. mengubah password teks biasa menjadi bentuk hash BCrypt agar aman disimpan di database
        String hashedPassword =
                passwordEncoder.encode(request.getPassword());

        // 4. membuat objek model User baru untuk dipetakan ke tabel database
        User user = new User();
        user.setUsername(request.getUsername());
        user.setFullName(request.getFullName());
        user.setPasswordHash(hashedPassword);

        // 5. pengguna yang mendaftar lewat form otomatis diberikan role user.
        //    Harus huruf kecil karena database punya CHECK (role IN ('admin', 'user')).
        user.setRole("user");

        // 6. menyimpan data pengguna baru ke database melalui Repository (dibungkus try-catch karena save melempar Exception)
        try {
            userRepository.save(user);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Proses autentikasi login; mengembalikan objek User jika berhasil, atau null jika gagal
    public User login(String username, String password) {

        // 1. Mencari data pengguna di database berdasarkan username yang diinput
        Optional<User> user =
                userRepository.findByUsername(username);

        // 2. Memeriksa apakah pengguna dengan username tersebut ditemukan
        if (user.isPresent()) {

            // Mengambil objek User dari dalam Optional
            User foundUser = user.get();

            // 3. Mencocokkan password input dengan password_hash yang tersimpan di database
            if (passwordEncoder.matches(
                    password,
                    foundUser.getPasswordHash())) {

                // Jika password cocok, kembalikan data lengkap pengguna untuk disimpan di session
                return foundUser;
            }
        }

        // 4. Jika username tidak ditemukan atau password tidak cocok, kembalikan null
        return null;
    }
}