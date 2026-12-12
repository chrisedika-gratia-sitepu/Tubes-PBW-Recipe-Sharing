package tubes_recipe_sharing.Home;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import tubes_recipe_sharing.Recipe.JdbcRecipeRepository;
import tubes_recipe_sharing.Recipe.Recipe;
import tubes_recipe_sharing.User.User;

import java.util.ArrayList;
import java.util.List;

@Controller
public class LihatSemuaController {

    // Jumlah resep yang ditampilkan per halaman (3 kolom x 2 baris kartu)
    private static final int PAGE_SIZE = 6;

    @Autowired
    private JdbcRecipeRepository recipeRepository;

    // Halaman "Lihat Semua Resep": menampilkan seluruh resep dari database,
    // lengkap dengan filter kategori, pencarian kata kunci, dan paginasi.
    @GetMapping("/recipes")
    public String lihatSemua(
            @RequestParam(value = "kategori", required = false) Integer kategori,
            @RequestParam(value = "cari-resep", required = false) String cariResep,
            @RequestParam(value = "page", defaultValue = "1") int page,
            HttpServletRequest request,
            Model model) {

        // getSession(false): jangan buat session baru hanya untuk membaca user.
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");

        // Hitung total resep yang cocok dengan filter untuk menentukan jumlah halaman
        int totalResep = recipeRepository.countRecipes(kategori, cariResep);
        //Memilih Method max dan ceil itu untuk membulatkan ke atas
        int totalPages = Math.max(1, (int) Math.ceil(totalResep / (double) PAGE_SIZE));

        // Memastikan nomor halaman selalu valid (tidak kurang dari 1 / melebihi halaman terakhir)
        int currentPage = Math.max(1, Math.min(page, totalPages));

        // Ambil hanya resep pada halaman yang sedang dibuka
        List<Recipe> recipes = recipeRepository.findRecipesPage(kategori, cariResep, currentPage, PAGE_SIZE);

        model.addAttribute("user", user);
        model.addAttribute("categories", recipeRepository.findAllCategories());
        model.addAttribute("recipes", recipes);
        model.addAttribute("selectedKategori", kategori);
        model.addAttribute("kataKunci", cariResep);
        model.addAttribute("jumlahResep", totalResep);

        // Data paginasi yang dipakai template
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageItems", buildPageItems(currentPage, totalPages));

        return "lihat-semua";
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
}
