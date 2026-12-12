package tubes_recipe_sharing.Recipe;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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

    // field tambahan hasil JOIN dengan tabel categories & recipe_categories
    private Integer categoryId;
    private String categoryName;
    private List<Integer> categoryIds = new ArrayList<>();

    // untuk ditambahkan ke homepage
    private String authorName;

    // url gambar yang aman dipakai di template: dukung path dari DB
    
    public String getPhotoUrl() {
        if (photoPath == null || photoPath.isBlank()) {
            return "/images/contoh-makan.jpeg";
        }
        return photoPath.startsWith("/") ? photoPath : "/" + photoPath;
    }
}