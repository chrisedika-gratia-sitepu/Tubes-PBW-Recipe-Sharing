package tubes_recipe_sharing.Admin;

import java.util.List;
import java.util.Map;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpSession;
import tubes_recipe_sharing.User.User;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminUserRepository adminUserRepository;
    private final AdminCategoryRepository adminCategoryRepository;

    public AdminController(
            AdminUserRepository adminUserRepository,
            AdminCategoryRepository adminCategoryRepository) {
        this.adminUserRepository = adminUserRepository;
        this.adminCategoryRepository = adminCategoryRepository;
    }

    // User yang sedang login jika benar-benar admin, selain itu null.
    private User currentAdmin(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null && "admin".equalsIgnoreCase(user.getRole())) {
            return user;
        }
        return null;
    }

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

    // =====================================================================
    // HALAMAN
    // =====================================================================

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

    // =====================================================================
    // API PENGGUNA
    // =====================================================================

    // API: daftar pengguna dari database beserta jumlah resepnya (dipakai tabel admin)
    @GetMapping("/api/pengguna")
    @ResponseBody
    public ResponseEntity<List<UserSummary>> daftarPengguna(HttpSession session) {
        if (currentAdmin(session) == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(adminUserRepository.findAllWithRecipeCount());
    }

    // API: hapus pengguna. Resep miliknya ikut terhapus lewat ON DELETE CASCADE.
    @DeleteMapping("/api/pengguna/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> hapusPengguna(
            @PathVariable Integer id,
            HttpSession session) {

        User admin = currentAdmin(session);
        if (admin == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Akses ditolak. Hanya admin yang boleh menghapus pengguna."));
        }

        // Jangan sampai admin menghapus akunnya sendiri
        if (admin.getId() != null && admin.getId().equals(id)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Akun yang sedang login tidak bisa dihapus."));
        }

        int deleted = adminUserRepository.deleteById(id);
        if (deleted == 0) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Pengguna tidak ditemukan."));
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Pengguna beserta resepnya berhasil dihapus."
        ));
    }

    // =====================================================================
    // API KATEGORI
    // =====================================================================

    // API: daftar kategori dari database + jumlah resep yang memakainya
    @GetMapping("/api/kategori")
    @ResponseBody
    public ResponseEntity<List<CategorySummary>> daftarKategori(HttpSession session) {
        if (currentAdmin(session) == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(adminCategoryRepository.findAllWithRecipeCount());
    }

    // API: tambah kategori baru dari form admin
    @PostMapping("/api/kategori")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> tambahKategori(
            @RequestBody(required = false) Map<String, String> body,
            HttpSession session) {

        if (currentAdmin(session) == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Akses ditolak. Hanya admin yang boleh menambah kategori."));
        }

        String name = body == null ? null : body.get("name");
        name = name == null ? "" : name.trim();

        if (name.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Nama kategori tidak boleh kosong."));
        }

        if (name.length() > 100) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Nama kategori maksimal 100 karakter."));
        }

        if (adminCategoryRepository.existsByName(name)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Kategori \"" + name + "\" sudah ada."));
        }

        try {
            adminCategoryRepository.save(name);
        } catch (DuplicateKeyException e) {
            // Pengaman jika ada dua request bersamaan dengan nama yang sama
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Kategori \"" + name + "\" sudah ada."));
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Kategori \"" + name + "\" berhasil ditambahkan."
        ));
    }

    // API: hapus kategori. Resep tidak terhapus, hanya relasi kategorinya.
    @DeleteMapping("/api/kategori/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> hapusKategori(
            @PathVariable Integer id,
            HttpSession session) {

        if (currentAdmin(session) == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Akses ditolak. Hanya admin yang boleh menghapus kategori."));
        }

        int deleted = adminCategoryRepository.deleteById(id);
        if (deleted == 0) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Kategori tidak ditemukan."));
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Kategori berhasil dihapus. Resep tidak ikut terhapus."
        ));
    }
}
