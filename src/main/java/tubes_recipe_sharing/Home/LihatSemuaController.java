package tubes_recipe_sharing.Home;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import tubes_recipe_sharing.Recipe.JdbcRecipeRepository;
import tubes_recipe_sharing.Recipe.Recipe;
import tubes_recipe_sharing.User.User;

import java.util.List;

@Controller
public class LihatSemuaController {

    @Autowired
    private JdbcRecipeRepository recipeRepository;

    // Halaman "Lihat Semua Resep": menampilkan seluruh resep dari database,
    // lengkap dengan filter kategori dan pencarian kata kunci.
    @GetMapping("/recipes")
    public String lihatSemua(
            @RequestParam(value = "kategori", required = false) Integer kategori,
            @RequestParam(value = "cari-resep", required = false) String cariResep,
            HttpSession session,
            Model model) {

        User user = (User) session.getAttribute("user");
        List<Recipe> recipes = recipeRepository.findRecipes(kategori, cariResep);

        model.addAttribute("user", user);
        model.addAttribute("categories", recipeRepository.findAllCategories());
        model.addAttribute("recipes", recipes);
        model.addAttribute("selectedKategori", kategori);
        model.addAttribute("kataKunci", cariResep);
        model.addAttribute("jumlahResep", recipes.size());

        return "lihat-semua";
    }
}
