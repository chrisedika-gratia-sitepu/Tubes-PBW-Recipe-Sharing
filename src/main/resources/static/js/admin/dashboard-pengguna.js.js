document.addEventListener('DOMContentLoaded', () => {
    const tableBody = document.getElementById('user-table-body');
    const paginationContainer = document.getElementById('pagination-container');
    const searchInput = document.getElementById('cari-user-nama');
    const sortSelect = document.getElementById('sort-nama');

    const users = [
        { username: 'andi99', name: 'Andi Pratama', recipes: 5 },
        { username: 'budi_s', name: 'Budi Santoso', recipes: 2 },
        { username: 'dimas.w', name: 'Dimas Wijaya', recipes: 3 },
        { username: 'LinaM', name: 'Lina Marlina', recipes: 1 },
        { username: 'rina_k', name: 'Rina Kusuma', recipes: 4 },
        { username: 'DodiD', name: 'Dodi Dion', recipes: 4 },
        { username: 'eko_p', name: 'Eko Prasetyo', recipes: 6 },
        { username: 'fani.r', name: 'Fani Rahma', recipes: 2 },
        { username: 'gina_s', name: 'Gina Sari', recipes: 3 },
        { username: 'hadi.k', name: 'Hadi Kusuma', recipes: 5 },
        { username: 'indah_w', name: 'Indah Wahyuni', recipes: 1 },
        { username: 'joko.p', name: 'Joko Purnomo', recipes: 7 }
    ];

    let currentPage = 1;
    const rowsPerPage = 6;
    let filteredUsers = [...users];

    function renderTable() {
        tableBody.innerHTML = '';
        const start = (currentPage - 1) * rowsPerPage;
        const end = start + rowsPerPage;
        const paginatedUsers = filteredUsers.slice(start, end);

        paginatedUsers.forEach(user => {
            const row = `
                <tr>
                    <td>${user.username}</td>
                    <td>${user.name}</td>
                    <td><span class="resep-count">${user.recipes}</span></td>
                    <td>
                        <button class="delete-user-btn" data-username="${user.username}">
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
                const username = e.currentTarget.dataset.username;
                if (confirm(`Hapus pengguna ${username}? Semua resep dan foto juga akan terhapus.`)) {
                    deleteUser(username);
                }
            });
        });

        renderPagination();
    }

    function renderPagination() {
        paginationContainer.innerHTML = '';
        const pageCount = Math.ceil(filteredUsers.length / rowsPerPage);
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

    function sortUsers() {
        const val = sortSelect.value;
        filteredUsers.sort((a, b) => {
            if (val === 'menaik') return a.name.localeCompare(b.name);
            return b.name.localeCompare(a.name);
        });
        currentPage = 1;
        renderTable();
    }

    searchInput.addEventListener('input', (e) => {
        const term = e.target.value.toLowerCase();
        filteredUsers = users.filter(u => 
            u.username.toLowerCase().includes(term) || 
            u.name.toLowerCase().includes(term)
        );
        currentPage = 1;
        renderTable();
    });

    sortSelect.addEventListener('change', sortUsers);

    function deleteUser(username) {
        // Placeholder logic: In real app, call API/service here
        const index = users.findIndex(u => u.username === username);
        if (index !== -1) {
            users.splice(index, 1);
            // Re-filter and re-render
            filteredUsers = [...users];
            currentPage = 1;
            renderTable();
        } else {
            alert(`Pengguna ${username} tidak ditemukan.`);
        }
    }

    // Initial render
    sortUsers();
});