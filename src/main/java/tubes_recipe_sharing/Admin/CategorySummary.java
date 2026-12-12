package tubes_recipe_sharing.Admin;

// Data ringkas satu kategori: nama + jumlah resep yang memakainya.
public record CategorySummary(
        Integer id,
        String name,
        int recipeCount
) {
}
