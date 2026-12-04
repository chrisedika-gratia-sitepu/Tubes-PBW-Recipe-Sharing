package tubes_recipe_sharing.User;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UserController {

    

    @Autowired
    private UserService userService;

    // tampilkan halaman form register (GET /register) yg dri register html
    @GetMapping("/register")
    public String registerView(Model model) {
        // mengirimkan objek User kosong agar form th:object="${user}" di register.html bisa terikat
        if (!model.containsAttribute("user")) {
            model.addAttribute("user", new User());
        }
        return "register";
    }

    // proses pendaftaran pengguna baru saat tombol Register ditekan (POST /register)
    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("user") User user,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {

        // 1. kosong karakter kurang kembali ke register
        if (bindingResult.hasErrors()) {
            return "register";
        }

        // 2. jalankan logika registrasi melalui UserService
        boolean isSuccess = userService.register(user);

        if (isSuccess) {
            // jika sukses kirim notifikasi berhasil dan arahkan ke halaman login
            redirectAttributes.addFlashAttribute("status", "registered");
            return "redirect:/login";
        } else {
            // kalau gagal (username sudah dipakai atau konfirmasi password tidak cocok)
            model.addAttribute("error", "Registrasi gagal! Username sudah digunakan atau password tidak cocok.");
            return "register";
        }
    }
}