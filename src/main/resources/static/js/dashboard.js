document.addEventListener('DOMContentLoaded', () => {
    // Validasi sisi klien untuk checkbox multi-kategori
    const recipeForm = document.querySelector('.recipe-form');
    const categoryGroup = document.getElementById('categoryCheckboxGroup');
    const categoryError = document.getElementById('categoryClientError');

    if (recipeForm) {
        recipeForm.addEventListener('submit', (event) => {
            const selected = document.querySelectorAll('input[name="categoryIds"]:checked');

            if (selected.length === 0) {
                event.preventDefault();
                if (categoryError) categoryError.style.display = 'block';
                if (categoryGroup) {
                    categoryGroup.scrollIntoView({ behavior: 'smooth', block: 'center' });
                }
                return;
            }

            if (categoryError) categoryError.style.display = 'none';
        });
    }

    // Konfirmasi sebelum menghapus resep
    document.querySelectorAll('.delete-form').forEach((form) => {
        form.addEventListener('submit', (event) => {
            const message = form.dataset.confirm || 'Yakin ingin menghapus resep ini?';
            if (!window.confirm(message)) {
                event.preventDefault();
            }
        });
    });

    // Ganti gambar yang gagal dimuat dengan gambar contoh
    document.querySelectorAll('img[data-fallback]').forEach((img) => {
        const fallback = img.dataset.fallback;
        if (!fallback) return;

        // Gambar mungkin sudah gagal dimuat sebelum listener terpasang
        if (img.complete && img.naturalWidth === 0) {
            img.src = fallback;
            return;
        }

        img.addEventListener('error', () => {
            img.src = fallback;
        }, { once: true });
    });

    // Mode edit: gulir otomatis ke formulir dan fokuskan judul resep
    if (document.body.dataset.editMode === 'true') {
        const formPanel = document.querySelector('.form-panel');
        if (formPanel) {
            formPanel.scrollIntoView({ behavior: 'smooth', block: 'start' });
        }

        const titleInput = document.getElementById('title');
        if (titleInput) {
            titleInput.focus({ preventScroll: true });
            titleInput.select();
        }
    }
});
