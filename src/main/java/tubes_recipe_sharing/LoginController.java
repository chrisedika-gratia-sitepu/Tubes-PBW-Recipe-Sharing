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
        // jika user sudah login sebelumnya, langsung arahkan ke dashboard
        if (session.getAttribute("user") != null) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    // memproses data form saat tombol Login ditekan (POST /login)
    @PostMapping("/login")
    public String login(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        // validasi sisi server: pastikan username dan password tidak kosong
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            redirectAttributes.addFlashAttribute("status", "failed");
            return "redirect:/login";
        }

        // mencocokkan kredensial pengguna lewat UserService
        User user = userService.login(username, password);

        if (user != null) {
            // hapus passwordHash dari objek sebelum masuk session demi keamanan
            user.setPasswordHash(null);

            // simpan data pengguna yang login ke dalam session
            session.setAttribute("user", user);

            // arahkan ke dashboard (di dashboard nanti bisa dibedakan tampilan ADMIN vs USER)
            return "redirect:/dashboard";
        } else {
            // jika gagal, kirim status error sementara dan kembalikan ke halaman login
            redirectAttributes.addFlashAttribute("status", "failed");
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