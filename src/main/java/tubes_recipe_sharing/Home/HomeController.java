package tubes_recipe_sharing.Home;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // Menampilkan homepage tanpa harus login
    @GetMapping("/")
    public String home() {
        return "homepage";
    }
}
