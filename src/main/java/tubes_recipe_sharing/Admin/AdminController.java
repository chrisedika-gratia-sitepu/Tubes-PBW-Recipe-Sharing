package tubes_recipe_sharing.Admin;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import tubes_recipe_sharing.User.User;

/**
 * Controller untuk seluruh halaman admin.
 *
 * Aturan umum:
 * - Semua aksi (cari, tambah, hapus) diproses di server, bukan di JavaScript.
 * - Aksi POST selalu diakhiri redirect (PRG) agar refresh tidak mengirim ulang form.
 * - Hanya user dengan role "admin" yang boleh mengakses halaman di sini.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    // Jumlah kategori yang ditampilkan pada bagian "Kategori Terpopuler".
    private static final int TOP_CATEGORIES = 6;

    // Jumlah baris data per halaman pada tabel admin.
    private static final int PAGE_SIZE = 6;

    // Nilai pilihan pengurutan nama pada form pencarian.
    private static final String SORT_MENAIK = "menaik";
    private static final String SORT_MENURUN = "menurun";

    private final AdminUserRepository adminUserRepository;
    private final AdminCategoryRepository adminCategoryRepository;

    public AdminController(
            AdminUserRepository adminUserRepository,
            AdminCategoryRepository adminCategoryRepository) {
        this.adminUserRepository = adminUserRepository;
        this.adminCategoryRepository = adminCategoryRepository;
    }

    // =====================================================================
    // HELPER: SESI & REDIRECT
    // =====================================================================

    // Ambil user yang sedang login dari session (bisa null).
    private User currentUser(HttpSession session) {
        return (User) session.getAttribute("user");
    }

    // Cek apakah user memiliki role admin.
    private boolean isAdmin(User user) {
        return user != null && "admin".equalsIgnoreCase(user.getRole());
    }

    // Mengembalikan URL redirect jika user tidak berhak, atau null jika boleh lanjut.
    private String guard(HttpSession session) {
        User user = currentUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        if (!isAdmin(user)) {
            return "redirect:/dashboard";
        }
        return null;
    }

    // Redirect ke halaman admin sambil membawa keyword pencarian dan pilihan
    // pengurutan (jika ada). Dipakai oleh form pencarian pengguna & kategori.
    private String redirectDenganKeyword(
            String halaman,
            String keyword,
            String sort,
            RedirectAttributes redirectAttributes) {

        String trimmedKeyword = keyword.trim();
        if (!trimmedKeyword.isEmpty()) {
            redirectAttributes.addAttribute("keyword", trimmedKeyword);
        }

        // Hanya bawa sort=menurun; menaik adalah nilai default sehingga URL tetap bersih.
        if (SORT_MENURUN.equals(sort)) {
            redirectAttributes.addAttribute("sort", SORT_MENURUN);
        }

        return "redirect:" + halaman;
    }

    // Urutkan daftar berdasarkan nama secara A-Z (menaik) atau Z-A (menurun).
    // Pengurutan dilakukan di server (controller) agar tidak bergantung pada JavaScript.
    private <T> void sortByNama(List<T> items, String sort, Function<T, String> nama) {
        Comparator<T> comparator = Comparator.comparing(nama, String.CASE_INSENSITIVE_ORDER);

        if (SORT_MENURUN.equals(sort)) {
            comparator = comparator.reversed();
        }

        items.sort(comparator);
    }

    // Hitung jumlah halaman dari total data (minimal 1 halaman).
    private int totalPages(int totalItems) {
        return Math.max(1, (int) Math.ceil(totalItems / (double) PAGE_SIZE));
    }

    // Pastikan nomor halaman yang diminta tetap valid (tidak kurang dari 1
    // dan tidak melebihi halaman terakhir).
    private int validPage(int page, int totalPages) {
        return Math.max(1, Math.min(page, totalPages));
    }

    // Ambil hanya data pada halaman yang sedang dibuka (6 baris per halaman).
    private <T> List<T> pageOf(List<T> items, int currentPage) {
        int start = (currentPage - 1) * PAGE_SIZE;

        if (start >= items.size()) {
            return List.of();
        }

        int end = Math.min(start + PAGE_SIZE, items.size());
        return items.subList(start, end);
    }

    // Membuat daftar tombol halaman dengan elipsis jika halaman terlalu banyak,
    // contoh: 1 2 3 ... 10 atau 1 ... 4 5 6 ... 10
    private List<Object> buildPageItems(int currentPage, int totalPages) {
        List<Object> items = new ArrayList<>();

        if (totalPages <= 7) {
            for (int i = 1; i <= totalPages; i++) {
                items.add(i);
            }
            return items;
        }

        items.add(1);

        int start = Math.max(2, currentPage - 1);
        int end = Math.min(totalPages - 1, currentPage + 1);

        if (start > 2) {
            items.add("...");
        }

        for (int i = start; i <= end; i++) {
            items.add(i);
        }

        if (end < totalPages - 1) {
            items.add("...");
        }

        items.add(totalPages);
        return items;
    }

    // =====================================================================
    // HALAMAN & PENCARIAN
    // =====================================================================

    // Halaman manajemen pengguna (templates/admin/dashboard-pengguna.html).
    @GetMapping("/dashboard-pengguna")
    public String dashboardPengguna(
            @RequestParam(name = "keyword", required = false, defaultValue = "") String keyword,
            @RequestParam(name = "sort", required = false, defaultValue = SORT_MENAIK) String sort,
            @RequestParam(name = "page", required = false, defaultValue = "1") int page,
            HttpSession session,
            Model model) {

        String redirect = guard(session);
        if (redirect != null) {
            return redirect;
        }

        // Ambil semua data sesuai pencarian, urutkan, lalu potong per halaman.
        List<UserSummary> semuaUser = adminUserRepository.search(keyword);
        sortByNama(semuaUser, sort, UserSummary::fullName);

        int totalPages = totalPages(semuaUser.size());
        int currentPage = validPage(page, totalPages);
        List<UserSummary> users = pageOf(semuaUser, currentPage);

        model.addAttribute("users", users);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageItems", buildPageItems(currentPage, totalPages));

        return "admin/dashboard-pengguna";
    }

    // Form pencarian pengguna.
    @PostMapping("/dashboard-pengguna")
    public String cariPengguna(
            @RequestParam(name = "keyword", required = false, defaultValue = "") String keyword,
            @RequestParam(name = "sort", required = false, defaultValue = SORT_MENAIK) String sort,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        String redirect = guard(session);
        if (redirect != null) {
            return redirect;
        }

        return redirectDenganKeyword("/admin/dashboard-pengguna", keyword, sort, redirectAttributes);
    }

    // Halaman manajemen kategori (templates/admin/dashboard-kategori.html).
    @GetMapping("/dashboard-kategori")
    public String dashboardKategori(
            @RequestParam(name = "keyword", required = false, defaultValue = "") String keyword,
            @RequestParam(name = "sort", required = false, defaultValue = SORT_MENAIK) String sort,
            @RequestParam(name = "page", required = false, defaultValue = "1") int page,
            HttpSession session,
            Model model) {

        String redirect = guard(session);
        if (redirect != null) {
            return redirect;
        }

        // Ambil semua kategori sesuai pencarian, urutkan, lalu potong per halaman.
        List<CategorySummary> semuaKategori = adminCategoryRepository.search(keyword);
        sortByNama(semuaKategori, sort, CategorySummary::name);

        int totalPages = totalPages(semuaKategori.size());
        int currentPage = validPage(page, totalPages);
        List<CategorySummary> categories = pageOf(semuaKategori, currentPage);

        List<CategorySummary> topCategories =
                adminCategoryRepository.findTopWithRecipeCount(TOP_CATEGORIES);

        // Nilai tertinggi dipakai untuk menghitung lebar bar "Kategori Terpopuler".
        int maxRecipeCount = topCategories.stream()
                .mapToInt(CategorySummary::recipeCount)
                .max()
                .orElse(0);

        model.addAttribute("categories", categories);
        model.addAttribute("topCategories", topCategories);
        model.addAttribute("maxRecipeCount", maxRecipeCount);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageItems", buildPageItems(currentPage, totalPages));

        return "admin/dashboard-kategori";
    }

    // Form pencarian kategori
    @PostMapping("/dashboard-kategori")
    public String cariKategori(
            @RequestParam(name = "keyword", required = false, defaultValue = "") String keyword,
            @RequestParam(name = "sort", required = false, defaultValue = SORT_MENAIK) String sort,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        String redirect = guard(session);
        if (redirect != null) {
            return redirect;
        }

        return redirectDenganKeyword("/admin/dashboard-kategori", keyword, sort, redirectAttributes);
    }

    // =====================================================================
    // AKSI PENGGUNA
    // =====================================================================

    // Hapus pengguna lewat form POST.
    @PostMapping("/dashboard-pengguna/hapus/{id}")
    public String hapusPengguna(
            @PathVariable Integer id,
            HttpSession session) {

        String redirect = guard(session);
        if (redirect != null) {
            return redirect;
        }

        // Admin tidak boleh menghapus akunnya sendiri.
        User admin = currentUser(session);
        if (admin != null && admin.getId() != null && admin.getId().equals(id)) {
            return "redirect:/admin/dashboard-pengguna";
        }

        adminUserRepository.deleteById(id);

        return "redirect:/admin/dashboard-pengguna";
    }

    // =====================================================================
    // AKSI KATEGORI
    // =====================================================================

    // Tambah kategori lewat form POST.
    // Validasi nama (kosong, terlalu panjang, duplikat) dilakukan di sini.
    @PostMapping("/dashboard-kategori/tambah")
    public String tambahKategori(
            @RequestParam(name = "name", required = false, defaultValue = "") String name,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        String redirect = guard(session);
        if (redirect != null) {
            return redirect;
        }

        String trimmedName = name.trim();

        if (trimmedName.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nama kategori tidak boleh kosong.");
            return "redirect:/admin/dashboard-kategori";
        }

        if (trimmedName.length() > 100) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nama kategori maksimal 100 karakter.");
            redirectAttributes.addFlashAttribute("name", trimmedName);
            return "redirect:/admin/dashboard-kategori";
        }

        if (adminCategoryRepository.existsByName(trimmedName)) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Kategori \"" + trimmedName + "\" sudah ada.");
            redirectAttributes.addFlashAttribute("name", trimmedName);
            return "redirect:/admin/dashboard-kategori";
        }

        try {
            adminCategoryRepository.save(trimmedName);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Kategori \"" + trimmedName + "\" berhasil ditambahkan.");
        } catch (DuplicateKeyException e) {
            // Pengaman jika ada dua request bersamaan dengan nama yang sama.
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Kategori \"" + trimmedName + "\" sudah ada.");
            redirectAttributes.addFlashAttribute("name", trimmedName);
        }

        return "redirect:/admin/dashboard-kategori";
    }

    // Hapus kategori lewat form POST.
    // Resep tidak ikut terhapus, hanya relasi kategori pada resep yang dilepas.
    @PostMapping("/dashboard-kategori/hapus/{id}")
    public String hapusKategori(
            @PathVariable Integer id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        String redirect = guard(session);
        if (redirect != null) {
            return redirect;
        }

        int deleted = adminCategoryRepository.deleteById(id);
        if (deleted == 0) {
            redirectAttributes.addFlashAttribute("errorMessage", "Kategori tidak ditemukan.");
        } else {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Kategori berhasil dihapus. Resep tidak ikut terhapus.");
        }

        return "redirect:/admin/dashboard-kategori";
    }
}
