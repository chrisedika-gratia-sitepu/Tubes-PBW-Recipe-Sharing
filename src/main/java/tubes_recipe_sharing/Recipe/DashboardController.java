package tubes_recipe_sharing.Recipe;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import tubes_recipe_sharing.User.User;

// @Controller menandakan kelas ini menangani permintaan HTTP dari browser dan mengembalikan nama template HTML
@Controller
// @RequestMapping("/dashboard") membuat semua endpoint di kelas ini otomatis diawali dengan /dashboard
@RequestMapping("/dashboard")
public class DashboardController {

    // Menyuntikkan (Dependency Injection) JdbcRecipeRepository untuk mengakses tabel recipes & categories
    @Autowired
    private JdbcRecipeRepository recipeRepository;

    // Lokasi folder fisik di root proyek untuk menyimpan file foto masakan yang di-upload pengguna
    private static final String UPLOAD_DIR = "uploads/recipes";

    // Method bantu (helper) untuk mengambil data pengguna yang sedang login dari HttpSession
    private User getLoggedInUser(HttpSession session) {
        return (User) session.getAttribute("user");
    }

    // Method bantu untuk memvalidasi & menyimpan file foto ke folder lokal, lalu mengembalikan URL aksesnya
    private String savePhoto(MultipartFile photoFile) throws IOException {
        // Jika pengguna tidak memilih file foto (misal saat edit tanpa ganti foto), kembalikan null
        if (photoFile == null || photoFile.isEmpty()) {
            return null;
        }

        // Buat folder uploads/recipes secara otomatis jika belum tersedia di direktori proyek
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Ambil ekstensi asli file (contoh: .jpg, .png) dari nama file yang di-upload
        String originalFilename = photoFile.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // Buat nama file acak unik dengan UUID agar tidak saling menimpa jika dua user meng-upload nama file sama
        String uniqueFileName = UUID.randomUUID().toString() + extension;
        Path filePath = uploadPath.resolve(uniqueFileName);

        // Salin aliran byte foto ke lokasi tujuan di server
        Files.copy(photoFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Kembalikan path URL publik (sesuai mapping di WebConfig.java) untuk disimpan ke kolom photo_path database
        return "/uploads/recipes/" + uniqueFileName;
    }

    // =========================================================================
    // 1. HALAMAN UTAMA DASHBOARD PENGGUNA (GET /dashboard)
    // =========================================================================
    @GetMapping
    public String dashboard(HttpSession session, Model model) {
        // Cek apakah pengguna sudah login; jika belum, paksa pindah ke halaman /login
        User user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        // Ambil daftar resep khusus milik pengguna yang sedang login saja (filter berdasarkan user.getId())
        List<Recipe> myRecipes = recipeRepository.findByUserId(user.getId());
        // Ambil seluruh pilihan kategori dari tabel categories untuk ditampilkan di dropdown form
        List<Category> categories = recipeRepository.findAllCategories();

        // Kirim semua data yang dibutuhkan tampilan ke template dashboard.html melalui objek Model
        model.addAttribute("user", user);
        model.addAttribute("recipes", myRecipes);
        model.addAttribute("categories", categories);
        model.addAttribute("editRecipe", null); // null menandakan form berada dalam mode "Tambah Resep Baru"

        return "dashboard"; // Render file templates/dashboard.html
    }

    // =========================================================================
    // 2. PROSES TAMBAH RESEP BARU (POST /dashboard/recipes)
    // =========================================================================
    @PostMapping("/recipes")
    public String createRecipe(
            @RequestParam String title,                                         // Input judul resep dari form
            @RequestParam String description,                                   // Input deskripsi singkat (maks 100 karakter)
            @RequestParam String instructions,                                  // Input bahan & langkah pembuatan
            @RequestParam(required = false) Integer categoryId,                 // ID kategori yang dipilih user
            @RequestParam(value = "photo", required = false) MultipartFile photo, // File gambar dari <input type="file">
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        // Pastikan sesi login masih aktif sebelum memproses penyimpanan data
        User user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        try {
            // Simpan file foto ke disk dan dapatkan path URL-nya.
            // Kolom photo_path di database NOT NULL, jadi jika user tidak upload foto
            // gunakan gambar default agar resep tetap bisa disimpan.
            String photoPath = savePhoto(photo);
            if (photoPath == null) {
                photoPath = "/images/contoh-makan.jpeg";
            }

            // Bungkus seluruh input form ke dalam objek model Recipe
            Recipe recipe = new Recipe();
            recipe.setUserId(user.getId()); // Ikatkan kepemilikan resep ke ID user yang sedang login
            recipe.setTitle(title.trim());
            recipe.setDescription(description.trim());
            recipe.setInstructions(instructions.trim());
            recipe.setCategoryId(categoryId);
            recipe.setPhotoPath(photoPath);

            // Simpan ke tabel recipes sekaligus tabel relasi recipe_categories
            recipeRepository.save(recipe);

            // Kirim pesan notifikasi sukses sementara (flash attribute) untuk ditampilkan setelah redirect
            redirectAttributes.addFlashAttribute("successMessage", "Resep berhasil ditambahkan!");
        } catch (Exception e) {
            // Tangkap error (misal gagal simpan file atau database) dan kirim pesan gagal ke halaman
            redirectAttributes.addFlashAttribute("errorMessage", "Gagal menyimpan resep: " + e.getMessage());
        }

        // Gunakan pola Post-Redirect-Get (PRG) agar data tidak tersimpan ganda saat halaman di-refresh
        return "redirect:/dashboard";
    }

    // =========================================================================
    // 3. BUKA MODE EDIT RESEP MILIK SENDIRI (GET /dashboard/recipes/edit/{id})
    // =========================================================================
    @GetMapping("/recipes/edit/{id}")
    public String editRecipeForm(
            @PathVariable Integer id, // Mengambil angka ID resep dari URL (misal /edit/5)
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        User user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        // Cari resep berdasarkan ID resep DAN ID user (mencegah user mengedit resep milik orang lain)
        Optional<Recipe> recipeOpt = recipeRepository.findByIdAndUserId(id, user.getId());
        if (recipeOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Resep tidak ditemukan atau bukan milik Anda.");
            return "redirect:/dashboard";
        }

        // Kirim data user, daftar resep, kategori, serta data resep yang akan diedit ke dashboard.html
        model.addAttribute("user", user);
        model.addAttribute("recipes", recipeRepository.findByUserId(user.getId()));
        model.addAttribute("categories", recipeRepository.findAllCategories());
        model.addAttribute("editRecipe", recipeOpt.get()); // Form akan otomatis terisi data resep lama

        return "dashboard";
    }

    // =========================================================================
    // 4. PROSES SIMPAN PERUBAHAN RESEP (POST /dashboard/recipes/update/{id})
    // =========================================================================
    @PostMapping("/recipes/update/{id}")
    public String updateRecipe(
            @PathVariable Integer id,
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String instructions,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(value = "photo", required = false) MultipartFile photo,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        // Verifikasi ulang kepemilikan resep sebelum memperbarui data di database
        Optional<Recipe> existingOpt = recipeRepository.findByIdAndUserId(id, user.getId());
        if (existingOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Akses ditolak.");
            return "redirect:/dashboard";
        }

        try {
            Recipe existing = existingOpt.get();
            // Cek apakah pengguna meng-upload foto baru
            String newPhotoPath = savePhoto(photo);

            // Perbarui nilai field dengan input terbaru dari form
            existing.setTitle(title.trim());
            existing.setDescription(description.trim());
            existing.setInstructions(instructions.trim());
            existing.setCategoryId(categoryId);

            // Jika pengguna meng-upload foto baru, ganti photoPath; jika tidak, pertahankan foto lama
            if (newPhotoPath != null) {
                existing.setPhotoPath(newPhotoPath);
            }

            // Jalankan query UPDATE ke tabel recipes dan perbarui relasi kategorinya
            recipeRepository.update(existing);
            redirectAttributes.addFlashAttribute("successMessage", "Resep berhasil diperbarui!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Gagal memperbarui resep: " + e.getMessage());
        }

        return "redirect:/dashboard";
    }

    // =========================================================================
    // 5. PROSES HAPUS RESEP MILIK SENDIRI (POST /dashboard/recipes/delete/{id})
    // =========================================================================
    @PostMapping("/recipes/delete/{id}")
    public String deleteRecipe(
            @PathVariable Integer id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        // Hapus resep hanya jika ID resep dan ID pemiliknya (user_id) cocok
        recipeRepository.deleteByIdAndUserId(id, user.getId());
        redirectAttributes.addFlashAttribute("successMessage", "Resep berhasil dihapus.");
        return "redirect:/dashboard";
    }
}