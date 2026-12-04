document.addEventListener('DOMContentLoaded', () => {
    const tableBody = document.getElementById('kategori-table-body');
    const paginationContainer = document.getElementById('pagination-container');
    const searchInput = document.getElementById('cari-kategori');
    const sortSelect = document.getElementById('sort-nama');
    const kategoriListDiv = document.getElementById('kategori-list');
    const kategoriForm = document.getElementById('kategori-form');
    const btnTambahKategori = document.getElementById('btn-tambah-kategori');

    const categories = [
        { name: 'Pedas', recipes: 41 },
        { name: 'Vegetarian', recipes: 17 },
        { name: 'Tradisional', recipes: 30 },
        { name: 'Manis', recipes: 33 },
        { name: 'Seafood', recipes: 20 },
        { name: 'Sarapan', recipes: 5 }
    ];

    let currentPage = 1;
    const rowsPerPage = 6;
    let filteredCategories = [...categories];

    function renderKategoriTags() {
        kategoriListDiv.innerHTML = '';
        // Find max recipes for scaling the bar chart
        const maxRecipes = Math.max(...categories.map(c => c.recipes), 1);

        categories.forEach(cat => {
            const percentage = (cat.recipes / maxRecipes) * 100;
            const item = document.createElement('div');
            item.classList.add('kategori-bar-item');
            item.innerHTML = `
                <div class="kategori-bar-name">${cat.name}</div>
                <div class="kategori-bar-track">
                    <div class="kategori-bar-fill" style="width: ${percentage}%"></div>
                </div>
                <div class="kategori-bar-count">${cat.recipes}</div>
            `;
            kategoriListDiv.appendChild(item);
        });
    }

    function renderTable() {
        tableBody.innerHTML = '';
        const start = (currentPage - 1) * rowsPerPage;
        const end = start + rowsPerPage;
        const paginatedCategories = filteredCategories.slice(start, end);

        paginatedCategories.forEach(cat => {
            const row = `
                <tr data-category-name="${cat.name}">
                    <td>${cat.name}</td>
                    <td class="resep-count">${cat.recipes}</td>
                    <td>
                        <button class="delete-user-btn" data-category-name="${cat.name}">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>
                            Hapus
                        </button>
                    </td>
                </tr>
            `;
            tableBody.innerHTML += row;
        });

        // Attach delete event listeners
        document.querySelectorAll('.delete-user-btn').forEach(btn => {
            btn.addEventListener('click', (e) => {
                const categoryName = e.currentTarget.dataset.categoryName;
                if (confirm(`Hapus kategori ${categoryName}? Semua resep di kategori ini juga akan terhapus.`)) {
                    deleteCategory(categoryName);
                }
            });
        });

        renderPagination();
    }

    function renderPagination() {
        paginationContainer.innerHTML = '';
        const pageCount = Math.ceil(filteredCategories.length / rowsPerPage);
        const hasPrev = currentPage > 1;
        const hasNext = currentPage < pageCount;

        // Nav Arrows
        const prevBtn = document.createElement('button');
        prevBtn.classList.add('pagination-btn');
        prevBtn.innerHTML = '<div class="nav-arrow"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="15 18 9 12 15 6"/></svg></div>';
        prevBtn.disabled = !hasPrev;
        prevBtn.addEventListener('click', () => {
            currentPage = currentPage - 1;
            renderTable();
        });
        paginationContainer.appendChild(prevBtn);

        // Page Numbers
        for (let i = 1; i <= pageCount; i++) {
            const btn = document.createElement('button');
            btn.classList.add('pagination-btn');
            if (i === currentPage) btn.classList.add('active');
            btn.innerText = i;
            btn.addEventListener('click', () => {
                currentPage = i;
                renderTable();
            });
            paginationContainer.appendChild(btn);
        }

        // Nav Arrows
        const nextBtn = document.createElement('button');
        nextBtn.classList.add('pagination-btn');
        nextBtn.innerHTML = '<div class="nav-arrow"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="9 18 15 12 9 6"/></svg></div>';
        nextBtn.disabled = !hasNext;
        nextBtn.addEventListener('click', () => {
            currentPage = currentPage + 1;
            renderTable();
        });
        paginationContainer.appendChild(nextBtn);
    }

    function sortCategories() {
        const val = sortSelect.value;
        filteredCategories.sort((a, b) => {
            if (val === 'menaik') return a.name.localeCompare(b.name);
            return b.name.localeCompare(a.name);
        });
        currentPage = 1;
        renderTable();
    }

    searchInput.addEventListener('input', (e) => {
        const term = e.target.value.toLowerCase();
        filteredCategories = categories.filter(c => 
            c.name.toLowerCase().includes(term)
        );
        currentPage = 1;
        renderTable();
    });

    sortSelect.addEventListener('change', sortCategories);

    btnTambahKategori.addEventListener('click', () => {
        const nameInput = document.getElementById('nama-kategori');
        const name = nameInput.value.trim();
        if (name) {
            const newCategory = { name: name, recipes: 0 }; // Start with 0 recipes
            categories.push(newCategory);
            nameInput.value = '';
            filteredCategories = [...categories];
            currentPage = 1;
            renderKategoriTags();
            renderTable();
        } else {
            alert('Nama kategori tidak boleh kosong.');
        }
    });

    function deleteCategory(name) {
        const index = categories.findIndex(c => c.name === name);
        if (index !== -1) {
            categories.splice(index, 1);
            // Re-filter and re-render
            filteredCategories = [...categories];
            currentPage = 1;
            renderKategoriTags();
            renderTable();
        } else {
            alert(`Kategori ${name} tidak ditemukan.`);
        }
    }

    // Initial render
    renderKategoriTags();
    sortCategories();
});