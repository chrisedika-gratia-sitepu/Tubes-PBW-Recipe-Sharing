package tubes_recipe_sharing.Home;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import jakarta.servlet.http.HttpSession;
import tubes_recipe_sharing.Recipe.JdbcRecipeRepository;
import tubes_recipe_sharing.Recipe.Recipe;
import tubes_recipe_sharing.User.User;

@Controller
public class HomeController {

    // Jumlah resep terbaru yang ditampilkan di halaman beranda
    private static final int HOMEPAGE_RECIPE_LIMIT = 6;

    @Autowired
    private JdbcRecipeRepository recipeRepository;

    // Menampilkan halaman beranda beserta resep terbaru dari database
    @GetMapping("/")
    public String home(HttpSession session, Model model) {
        // Ambil data user yang sedang login (bisa null jika belum login)
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);

        // Data yang dibutuhkan homepage.html
        model.addAttribute("categories", recipeRepository.findAllCategories());
        model.addAttribute("latestRecipes", recipeRepository.findLatestRecipes(HOMEPAGE_RECIPE_LIMIT));

        return "homepage";
    }

    // Menampilkan halaman "Lihat Semua Resep"
    @GetMapping("/recipes")
    public String allRecipes(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        model.addAttribute("categories", recipeRepository.findAllCategories());
        model.addAttribute("recipes", recipeRepository.findAllRecipes());

        return "lihat-semua";
    }

    // Menampilkan detail resep yang diklik dari halaman beranda
    @GetMapping("/recipes/{id}")
    public String recipeDetail(@PathVariable Integer id, HttpSession session, Model model) {
        Optional<Recipe> recipeOpt = recipeRepository.findPublicById(id);
        if (recipeOpt.isEmpty()) {
            // Resep tidak ada -> kembalikan ke beranda
            return "redirect:/";
        }

        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        model.addAttribute("recipe", recipeOpt.get());

        return "recipe-detail";
    }
}
