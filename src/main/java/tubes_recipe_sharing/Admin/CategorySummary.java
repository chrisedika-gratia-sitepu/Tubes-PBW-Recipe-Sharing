package tubes_recipe_sharing.Admin;

// Data ringkas kategori untuk halaman admin: nama + jumlah resep yang memakainya.
public record CategorySummary(
        Integer id,
        String name,
        int recipeCount
) {
}
