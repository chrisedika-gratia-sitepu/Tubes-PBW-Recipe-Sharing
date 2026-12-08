package tubes_recipe_sharing.Home;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;
import tubes_recipe_sharing.Recipe.JdbcRecipeRepository;
import tubes_recipe_sharing.User.User;

@Controller
public class HomeController {

    @Autowired
    private JdbcRecipeRepository recipeRepository;

    /* Kode lama:
    @GetMapping("/")
    public String home() {
        return "homepage";
    }
    */

    @GetMapping("/")
    public String home(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        model.addAttribute("categories", recipeRepository.findAllCategories());
        model.addAttribute("latestRecipes", recipeRepository.findLatestRecipes(6));
        return "homepage";
    }
    @GetMapping("/recipes/{id}")
    public String recipeDetail(@org.springframework.web.bind.annotation.PathVariable Integer id, HttpSession session, Model model) {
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