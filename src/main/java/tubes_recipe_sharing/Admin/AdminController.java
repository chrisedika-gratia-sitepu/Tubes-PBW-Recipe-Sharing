package tubes_recipe_sharing.Admin;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;
import tubes_recipe_sharing.User.User;

@Controller
@RequestMapping("/admin")
public class AdminController {

    // Hanya role admin yang boleh membuka halaman admin.
    // Mengembalikan null jika boleh lanjut, atau URL redirect jika tidak.
    private String guard(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        if (!"admin".equalsIgnoreCase(user.getRole())) {
            return "redirect:/dashboard";
        }
        return null;
    }

    // Halaman manajemen pengguna (templates/admin/dashboard-pengguna.html)
    @GetMapping("/dashboard-pengguna")
    public String dashboardPengguna(HttpSession session) {
        String redirect = guard(session);
        if (redirect != null) {
            return redirect;
        }
        return "admin/dashboard-pengguna";
    }

    // Halaman manajemen kategori (templates/admin/dashboard-kategori.html)
    @GetMapping("/dashboard-kategori")
    public String dashboardKategori(HttpSession session) {
        String redirect = guard(session);
        if (redirect != null) {
            return redirect;
        }
        return "admin/dashboard-kategori";
    }
}
