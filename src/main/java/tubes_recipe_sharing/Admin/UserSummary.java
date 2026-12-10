package tubes_recipe_sharing.Admin;

// Data ringkas pengguna untuk tabel admin (tanpa password/hash).
public record UserSummary(
        Integer id,
        String username,
        String fullName,
        String role,
        int recipeCount
) {
}
