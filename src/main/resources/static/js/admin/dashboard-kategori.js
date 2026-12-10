document.addEventListener('DOMContentLoaded', () => {
    const tableBody = document.getElementById('kategori-table-body');
    const paginationContainer = document.getElementById('pagination-container');
    const searchInput = document.getElementById('cari-kategori');
    const sortSelect = document.getElementById('sort-nama');
    const kategoriListDiv = document.getElementById('kategori-list');
    const kategoriForm = document.getElementById('kategori-form');
    const btnTambahKategori = document.getElementById('btn-tambah-kategori');
    const nameInput = document.getElementById('nama-kategori');

    const API_URL = '/admin/api/kategori';
    const rowsPerPage = 6;
    const TOP_KATEGORI = 6;

    let categories = [];
    let filteredCategories = [];
    let currentPage = 1;

    function escapeHtml(value) {
        return String(value ?? '')
            .replaceAll('&', '&amp;')
            .replaceAll('<', '&lt;')
            .replaceAll('>', '&gt;')
            .replaceAll('"', '&quot;')
            .replaceAll("'", '&#39;');
    }

    function renderStatus(message) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="3" style="text-align:center; color:#64748b; padding:24px;">${escapeHtml(message)}</td>
            </tr>
        `;
        paginationContainer.innerHTML = '';
    }

    // "Kategori Terpopuler": urutkan berdasarkan jumlah resep yang memakai kategori (terbanyak dulu)
    function renderKategoriTags() {
        kategoriListDiv.innerHTML = '';

        const topCategories = [...categories]
            .sort((a, b) => b.recipeCount - a.recipeCount
                || a.name.localeCompare(b.name, 'id', { sensitivity: 'base' }))
            .slice(0, TOP_KATEGORI);

        if (topCategories.length === 0) {
            kategoriListDiv.innerHTML = '<p style="color:#64748b;">Belum ada kategori.</p>';
            return;
        }

        // Skala bar mengikuti kategori dengan jumlah resep terbanyak
        const maxRecipes = Math.max(...topCategories.map(c => c.recipeCount), 1);

        topCategories.forEach(cat => {
            const percentage = (cat.recipeCount / maxRecipes) * 100;
            const item = document.createElement('div');
            item.classList.add('kategori-bar-item');
            item.innerHTML = `
                <div class="kategori-bar-name">${escapeHtml(cat.name)}</div>
                <div class="kategori-bar-track">
                    <div class="kategori-bar-fill" style="width: ${percentage}%"></div>
                </div>
                <div class="kategori-bar-count">${cat.recipeCount}</div>
            `;
            kategoriListDiv.appendChild(item);
        });
    }

    function renderTable() {
        tableBody.innerHTML = '';

        if (filteredCategories.length === 0) {
            renderStatus('Tidak ada kategori yang cocok.');
            return;
        }

        const start = (currentPage - 1) * rowsPerPage;
        const end = start + rowsPerPage;
        const paginatedCategories = filteredCategories.slice(start, end);

        paginatedCategories.forEach(cat => {
            const row = `
                <tr data-category-name="${escapeHtml(cat.name)}">
                    <td>${escapeHtml(cat.name)}</td>
                    <td class="resep-count">${cat.recipeCount}</td>
                    <td>
                        <button class="delete-user-btn" data-id="${cat.id}" data-category-name="${escapeHtml(cat.name)}">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>
                            Hapus
                        </button>
                    </td>
                </tr>
            `;
            tableBody.insertAdjacentHTML('beforeend', row);
        });

        // Attach delete event listeners
        document.querySelectorAll('.delete-user-btn').forEach(btn => {
            btn.addEventListener('click', (e) => {
                const id = e.currentTarget.dataset.id;
                const categoryName = e.currentTarget.dataset.categoryName;
                if (confirm(`Hapus kategori ${categoryName}? Resep tidak ikut terhapus, hanya kategori dilepas dari resep.`)) {
                    deleteCategory(id, categoryName);
                }
            });
        });

        renderPagination();
    }

    function renderPagination() {
        paginationContainer.innerHTML = '';
        const pageCount = Math.ceil(filteredCategories.length / rowsPerPage);
        if (pageCount <= 1) {
            return;
        }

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

    function applyFilterAndRender() {
        const term = searchInput.value.trim().toLowerCase();

        filteredCategories = categories.filter(c =>
            (c.name || '').toLowerCase().includes(term)
        );

        const val = sortSelect.value;
        filteredCategories.sort((a, b) => {
            const cmp = (a.name || '').localeCompare(b.name || '', 'id', { sensitivity: 'base' });
            return val === 'menurun' ? -cmp : cmp;
        });

        const pageCount = Math.max(1, Math.ceil(filteredCategories.length / rowsPerPage));
        if (currentPage > pageCount) {
            currentPage = pageCount;
        }

        renderTable();
    }

    async function loadCategories() {
        renderStatus('Memuat data kategori...');
        try {
            const response = await fetch(API_URL, {
                headers: { 'Accept': 'application/json' }
            });

            if (!response.ok) {
                throw new Error('Gagal memuat data kategori dari database.');
            }

            categories = await response.json();
            currentPage = 1;
            renderKategoriTags();
            applyFilterAndRender();
        } catch (error) {
            renderStatus(error.message);
        }
    }

    async function addCategory() {
        const name = nameInput.value.trim();

        if (!name) {
            alert('Nama kategori tidak boleh kosong.');
            nameInput.focus();
            return;
        }

        try {
            const response = await fetch(API_URL, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json'
                },
                body: JSON.stringify({ name })
            });
            const data = await response.json().catch(() => ({}));

            if (!response.ok) {
                throw new Error(data.message || 'Gagal menambahkan kategori.');
            }

            nameInput.value = '';
            await loadCategories();
            nameInput.focus();
        } catch (error) {
            alert(error.message);
        }
    }

    async function deleteCategory(id, name) {
        try {
            const response = await fetch(`${API_URL}/${id}`, { method: 'DELETE' });
            const data = await response.json().catch(() => ({}));

            if (!response.ok) {
                throw new Error(data.message || `Gagal menghapus kategori ${name}.`);
            }

            await loadCategories();
        } catch (error) {
            alert(error.message);
        }
    }

    // Enter di input atau klik tombol sama-sama menambah kategori
    kategoriForm.addEventListener('submit', (event) => {
        event.preventDefault();
        addCategory();
    });
    btnTambahKategori.addEventListener('click', addCategory);

    searchInput.addEventListener('input', () => {
        currentPage = 1;
        applyFilterAndRender();
    });

    sortSelect.addEventListener('change', () => {
        currentPage = 1;
        applyFilterAndRender();
    });

    // Initial load: ambil kategori & jumlah pemakaian dari database
    loadCategories();
});
