package tubes_recipe_sharing.Recipe;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Category {
    //pilihan kategori dropdown
    private Integer id;
    private String name;
}