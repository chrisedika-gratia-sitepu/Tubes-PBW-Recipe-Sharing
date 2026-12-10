document.addEventListener('DOMContentLoaded', () => {
    const tableBody = document.getElementById('user-table-body');
    const paginationContainer = document.getElementById('pagination-container');
    const searchInput = document.getElementById('cari-user-nama');
    const sortSelect = document.getElementById('sort-nama');

    const API_URL = '/admin/api/pengguna';
    const rowsPerPage = 6;

    let users = [];
    let filteredUsers = [];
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
                <td colspan="4" style="text-align:center; color:#64748b; padding:24px;">${escapeHtml(message)}</td>
            </tr>
        `;
        paginationContainer.innerHTML = '';
    }

    function renderTable() {
        tableBody.innerHTML = '';

        if (filteredUsers.length === 0) {
            renderStatus('Tidak ada pengguna yang cocok.');
            return;
        }

        const start = (currentPage - 1) * rowsPerPage;
        const end = start + rowsPerPage;
        const paginatedUsers = filteredUsers.slice(start, end);

        paginatedUsers.forEach(user => {
            const row = `
                <tr>
                    <td>${escapeHtml(user.username)}</td>
                    <td>${escapeHtml(user.fullName)}</td>
                    <td><span class="resep-count">${user.recipeCount}</span></td>
                    <td>
                        <button class="delete-user-btn" data-id="${user.id}" data-username="${escapeHtml(user.username)}">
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
                const username = e.currentTarget.dataset.username;
                if (confirm(`Hapus pengguna ${username}? Semua resep miliknya juga akan terhapus.`)) {
                    deleteUser(id, username);
                }
            });
        });

        renderPagination();
    }

    function renderPagination() {
        paginationContainer.innerHTML = '';
        const pageCount = Math.ceil(filteredUsers.length / rowsPerPage);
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

        filteredUsers = users.filter(u =>
            (u.username || '').toLowerCase().includes(term) ||
            (u.fullName || '').toLowerCase().includes(term)
        );

        const val = sortSelect.value;
        filteredUsers.sort((a, b) => {
            // Urutkan berdasarkan nama lengkap; jika sama, pakai username sebagai pembeda
            const byName = (a.fullName || '').localeCompare(b.fullName || '', 'id', { sensitivity: 'base' });
            const byUsername = (a.username || '').localeCompare(b.username || '', 'id', { sensitivity: 'base' });
            const cmp = byName !== 0 ? byName : byUsername;
            return val === 'menurun' ? -cmp : cmp;
        });

        const pageCount = Math.max(1, Math.ceil(filteredUsers.length / rowsPerPage));
        if (currentPage > pageCount) {
            currentPage = pageCount;
        }

        renderTable();
    }

    async function loadUsers() {
        renderStatus('Memuat data pengguna...');
        try {
            const response = await fetch(API_URL, {
                headers: { 'Accept': 'application/json' }
            });

            if (!response.ok) {
                throw new Error('Gagal memuat data pengguna dari database.');
            }

            users = await response.json();
            currentPage = 1;
            applyFilterAndRender();
        } catch (error) {
            renderStatus(error.message);
        }
    }

    async function deleteUser(id, username) {
        try {
            const response = await fetch(`${API_URL}/${id}`, { method: 'DELETE' });
            const data = await response.json().catch(() => ({}));

            if (!response.ok) {
                throw new Error(data.message || `Gagal menghapus pengguna ${username}.`);
            }

            // Muat ulang data agar tabel dan jumlah resep sesuai database
            await loadUsers();
        } catch (error) {
            alert(error.message);
        }
    }

    searchInput.addEventListener('input', () => {
        currentPage = 1;
        applyFilterAndRender();
    });

    sortSelect.addEventListener('change', () => {
        currentPage = 1;
        applyFilterAndRender();
    });

    // Initial load: ambil data dari database
    loadUsers();
});
