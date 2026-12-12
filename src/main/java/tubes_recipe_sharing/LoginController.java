package tubes_recipe_sharing;

import tubes_recipe_sharing.User.User;
import tubes_recipe_sharing.User.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    // menyuntikkan UserService untuk memproses autentikasi pengguna
    @Autowired
    private UserService userService;

    // menampilkan halaman login (GET /login)
    @GetMapping("/login")
    public String loginView(HttpSession session) {
        // jika user sudah login sebelumnya, langsung arahkan sesuai role
        User loggedIn = (User) session.getAttribute("user");
        if (loggedIn != null) {
            return redirectByRole(loggedIn);
        }
        return "login";
    }

    // Admin diarahkan ke halaman admin, user biasa ke dashboard pengguna
    private String redirectByRole(User user) {
        if (user != null && "admin".equalsIgnoreCase(user.getRole())) {
            return "redirect:/admin/dashboard-pengguna";
        }
        return "redirect:/dashboard";
    }

    // memproses data form saat tombol Login ditekan (POST /login)
    @PostMapping("/login")
    public String login(
            @RequestParam String username,
            @RequestParam String password,
            //Menyimpan informasi pengguna selama sesi login berlangsung
            HttpSession session,
            // Mencek status gagal login atau tidak
            RedirectAttributes redirectAttributes) {

        // rapikan input username (spasi di awal/akhir tidak dihitung)
        String usernameInput = username == null ? null : username.trim();

        // validasi sisi server: pastikan username dan password tidak kosong
        if (usernameInput == null || usernameInput.isBlank() || password == null || password.isBlank()) {
            redirectAttributes.addFlashAttribute("status", "failed");
            redirectAttributes.addFlashAttribute("username", usernameInput);
            return "redirect:/login";
        }

        // BCrypt hanya mendukung password maksimal 72 byte; tolak lebih dari itu agar tidak error 500
        if (password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            redirectAttributes.addFlashAttribute("status", "failed");
            redirectAttributes.addFlashAttribute("username", usernameInput);
            return "redirect:/login";
        }

        // mencocokkan kredensial pengguna dengan tabel users di database (username CITEXT = case-insensitive)
        User user = userService.login(usernameInput, password);

        if (user != null) {
            // hapus passwordHash dari objek sebelum masuk session demi keamanan
            user.setPasswordHash(null);

            // simpan data pengguna yang login ke dalam session
            session.setAttribute("user", user);

            // admin -> halaman admin, user biasa -> dashboard pengguna
            return redirectByRole(user);
        } else {
            // jika gagal, kirim status error sementara dan kembalikan ke halaman login
            redirectAttributes.addFlashAttribute("status", "failed");
            redirectAttributes.addFlashAttribute("username", usernameInput);
            return "redirect:/login";
        }
    }

 

    // menghapus sesi pengguna saat keluar (GET /logout)
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // hapus seluruh data session
        return "redirect:/";  // kembalikan ke halaman utama (homepage)
    }
}