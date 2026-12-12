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

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private JdbcRecipeRepository recipeRepository;

    private static final String UPLOAD_DIR = "uploads/recipes";

    private User getLoggedInUser(HttpSession session) {
        return (User) session.getAttribute("user");
    }

    // Validasi input sisi server sesuai spesifikasi tugas besar
    private String validateRecipeInput(String title, String description, String instructions, List<Integer> categoryIds) {
        if (title == null || title.trim().isEmpty()) {
            return "Judul resep wajib diisi.";
        }
        if (title.trim().length() > 200) {
            return "Judul resep maksimal 200 karakter.";
        }
        if (categoryIds == null || categoryIds.isEmpty()) {
            return "Pilih minimal satu kategori masakan.";
        }
        if (description == null || description.trim().isEmpty()) {
            return "Deskripsi singkat wajib diisi.";
        }
        if (description.trim().length() > 100) {
            return "Deskripsi singkat maksimal 100 karakter.";
        }
        if (instructions == null || instructions.trim().isEmpty()) {
            return "Bahan-bahan & langkah pembuatan wajib diisi.";
        }
        return null; // null berarti semua input valid
    }

    private String savePhoto(MultipartFile photoFile) throws IOException {
        if (photoFile == null || photoFile.isEmpty()) {
            return null;
        }

        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = photoFile.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String uniqueFileName = UUID.randomUUID().toString() + extension;
        Path filePath = uploadPath.resolve(uniqueFileName);

        Files.copy(photoFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return "/uploads/recipes/" + uniqueFileName;
    }

    
    //HALAMAN UTAMA DASHBOARD PENGGUNA + PENCARIAN (GET /dashboard)
   
    @GetMapping
    public String dashboard(
            @RequestParam(required = false) String keyword,
            HttpSession session,
            Model model) {

        User user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        // Jika ada kata kunci pencarian, cari di resep milik user; jika kosong, tampilkan semua resep user
        List<Recipe> myRecipes;
        if (keyword != null && !keyword.trim().isEmpty()) {
            myRecipes = recipeRepository.searchByUserIdAndKeyword(user.getId(), keyword);
        } else {
            myRecipes = recipeRepository.findByUserId(user.getId());
        }

        List<Category> categories = recipeRepository.findAllCategories();

        model.addAttribute("user", user);
        model.addAttribute("recipes", myRecipes);
        model.addAttribute("categories", categories);
        model.addAttribute("keyword", keyword);
        model.addAttribute("editRecipe", null);

        return "dashboard";
    }

  
    //PROSES TAMBAH RESEP BARU MULTI-KATEGORI (POST /dashboard/recipes)
    
    @PostMapping("/recipes")
    public String createRecipe(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String instructions,
            @RequestParam(value = "categoryIds", required = false) List<Integer> categoryIds,
            @RequestParam(value = "photo", required = false) MultipartFile photo,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        // Jalankan validasi sisi server
        String validationError = validateRecipeInput(title, description, instructions, categoryIds);
        if (validationError != null) {
            redirectAttributes.addFlashAttribute("errorMessage", validationError);
            return "redirect:/dashboard";
        }

        try {
            String photoPath = savePhoto(photo);
            if (photoPath == null) {
                photoPath = "/images/contoh-makan.jpeg";
            }

            Recipe recipe = new Recipe();
            recipe.setUserId(user.getId());
            recipe.setTitle(title.trim());
            recipe.setDescription(description.trim());
            recipe.setInstructions(instructions.trim());
            recipe.setCategoryIds(categoryIds);
            recipe.setPhotoPath(photoPath);

            recipeRepository.save(recipe);

            redirectAttributes.addFlashAttribute("successMessage", "Resep berhasil ditambahkan!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Gagal menyimpan resep: " + e.getMessage());
        }

        return "redirect:/dashboard";
    }

  
    //BUKA MODE EDIT RESEP MILIK SENDIRI (GET /dashboard/recipes/edit/{id})
   
    @GetMapping("/recipes/edit/{id}")
    public String editRecipeForm(
            @PathVariable Integer id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        User user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        Optional<Recipe> recipeOpt = recipeRepository.findByIdAndUserId(id, user.getId());
        if (recipeOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Resep tidak ditemukan atau bukan milik Anda.");
            return "redirect:/dashboard";
        }

        model.addAttribute("user", user);
        model.addAttribute("recipes", recipeRepository.findByUserId(user.getId()));
        model.addAttribute("categories", recipeRepository.findAllCategories());
        model.addAttribute("keyword", null);
        model.addAttribute("editRecipe", recipeOpt.get());

        return "dashboard";
    }

   
    //4. PROSES SIMPAN PERUBAHAN RESEP MULTI-KATEGORI (POST /dashboard/recipes/update/{id})
   
    @PostMapping("/recipes/update/{id}")
    public String updateRecipe(
            @PathVariable Integer id,
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String instructions,
            @RequestParam(value = "categoryIds", required = false) List<Integer> categoryIds,
            @RequestParam(value = "photo", required = false) MultipartFile photo,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        Optional<Recipe> existingOpt = recipeRepository.findByIdAndUserId(id, user.getId());
        if (existingOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Akses ditolak.");
            return "redirect:/dashboard";
        }

        // Jalankan validasi sisi server saat update
        String validationError = validateRecipeInput(title, description, instructions, categoryIds);
        if (validationError != null) {
            redirectAttributes.addFlashAttribute("errorMessage", validationError);
            return "redirect:/dashboard/recipes/edit/" + id;
        }

        try {
            Recipe existing = existingOpt.get();
            String newPhotoPath = savePhoto(photo);

            existing.setTitle(title.trim());
            existing.setDescription(description.trim());
            existing.setInstructions(instructions.trim());
            existing.setCategoryIds(categoryIds);

            if (newPhotoPath != null) {
                existing.setPhotoPath(newPhotoPath);
            }

            recipeRepository.update(existing);
            redirectAttributes.addFlashAttribute("successMessage", "Resep berhasil diperbarui!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Gagal memperbarui resep: " + e.getMessage());
        }

        return "redirect:/dashboard";
    }

    
    //PROSES HAPUS RESEP MILIK SENDIRI (POST /dashboard/recipes/delete/{id})
  
    @PostMapping("/recipes/delete/{id}")
    public String deleteRecipe(
            @PathVariable Integer id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        recipeRepository.deleteByIdAndUserId(id, user.getId());
        redirectAttributes.addFlashAttribute("successMessage", "Resep berhasil dihapus.");
        return "redirect:/dashboard";
    }
}