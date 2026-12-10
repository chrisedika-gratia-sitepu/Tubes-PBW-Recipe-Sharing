package tubes_recipe_sharing.Recipe;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Recipe {
    private Integer id;
    private Integer userId;
    private String title;
    private String description;
    private String instructions;
    private String photoPath;
    private LocalDateTime createdAt;

    // Field tambahan hasil JOIN dengan tabel categories & recipe_categories
    private Integer categoryId;
    private String categoryName;
    //untuk ditambahkan ke homepage
    private String authorName;

    // URL gambar yang aman dipakai di template: dukung path dari DB
    // seperti "uploads/recipes/x.jpg" maupun "/uploads/recipes/x.jpg".
    public String getPhotoUrl() {
        if (photoPath == null || photoPath.isBlank()) {
            return "/images/contoh-makan.jpeg";
        }
        return photoPath.startsWith("/") ? photoPath : "/" + photoPath;
    }
}