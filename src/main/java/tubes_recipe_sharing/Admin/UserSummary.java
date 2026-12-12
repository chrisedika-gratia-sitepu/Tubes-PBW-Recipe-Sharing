package tubes_recipe_sharing.Admin;

// Data ringkas satu pengguna untuk tabel manajemen pengguna.
public record UserSummary(
        Integer id,
        String username,
        String fullName,
        String role,
        int recipeCount
) {
}
