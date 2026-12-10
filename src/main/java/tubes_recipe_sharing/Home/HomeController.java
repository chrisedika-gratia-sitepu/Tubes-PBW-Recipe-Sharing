package tubes_recipe_sharing.Home;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import tubes_recipe_sharing.Recipe.JdbcRecipeRepository;
import tubes_recipe_sharing.User.User;

@Controller
public class HomeController {

    @Autowired
    private JdbcRecipeRepository recipeRepository;

    /*
     * Kode lama:
     * 
     * @GetMapping("/")
     * public String home() {
     * return "homepage";
     * }
     */

    @GetMapping("/")
    public String home(
            @RequestParam(value = "kategori", required = false) Integer kategori,
            @RequestParam(value = "cari-resep", required = false) String cariResep,
            HttpSession session,
            Model model) {
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        model.addAttribute("categories", recipeRepository.findAllCategories());
        model.addAttribute("latestRecipes", recipeRepository.findRecipes(kategori, cariResep, 6));
        model.addAttribute("selectedKategori", kategori);
        model.addAttribute("kataKunci", cariResep);
        return "homepage";
    }

    @GetMapping("/recipes/{id}")
    public String recipeDetail(@org.springframework.web.bind.annotation.PathVariable Integer id, HttpSession session,
            Model model) {
        var recipeOpt = recipeRepository.findPublicById(id);
        if (recipeOpt.isEmpty()) {
            return "redirect:/";
        }

        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        model.addAttribute("recipe", recipeOpt.get());
        return "recipe-detail";
    }
}