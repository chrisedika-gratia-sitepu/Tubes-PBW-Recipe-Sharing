document.addEventListener('DOMContentLoaded', () => {
    const tableBody = document.getElementById('kategori-table-body');
    const paginationContainer = document.getElementById('pagination-container');
    const sortSelect = document.getElementById('sort-nama');

    if (!tableBody || !paginationContainer || !sortSelect) {
        return;
    }

    const rowsPerPage = 6;
    const allRows = Array.from(tableBody.querySelectorAll('tr[data-sort-value]'));

    // Tidak ada data: biarkan baris "tidak ada kategori" tampil apa adanya
    if (allRows.length === 0) {
        return;
    }

    let currentPage = 1;

    function orderedRows() {
        const direction = sortSelect.value === 'menurun' ? -1 : 1;
        return [...allRows].sort((a, b) =>
            direction * a.dataset.sortValue.localeCompare(b.dataset.sortValue, 'id', { sensitivity: 'base' })
        );
    }

    function renderPagination(pageCount) {
        paginationContainer.innerHTML = '';

        if (pageCount <= 1) {
            return;
        }

        const prevBtn = document.createElement('button');
        prevBtn.type = 'button';
        prevBtn.classList.add('pagination-btn');
        prevBtn.innerHTML = '&lsaquo;';
        prevBtn.disabled = currentPage === 1;
        prevBtn.addEventListener('click', () => {
            currentPage -= 1;
            render();
        });
        paginationContainer.appendChild(prevBtn);

        for (let i = 1; i <= pageCount; i++) {
            const pageBtn = document.createElement('button');
            pageBtn.type = 'button';
            pageBtn.classList.add('pagination-btn');
            if (i === currentPage) {
                pageBtn.classList.add('active');
            }
            pageBtn.textContent = i;
            pageBtn.addEventListener('click', () => {
                currentPage = i;
                render();
            });
            paginationContainer.appendChild(pageBtn);
        }

        const nextBtn = document.createElement('button');
        nextBtn.type = 'button';
        nextBtn.classList.add('pagination-btn');
        nextBtn.innerHTML = '&rsaquo;';
        nextBtn.disabled = currentPage === pageCount;
        nextBtn.addEventListener('click', () => {
            currentPage += 1;
            render();
        });
        paginationContainer.appendChild(nextBtn);
    }

    function render() {
        const ordered = orderedRows();
        const pageCount = Math.max(1, Math.ceil(ordered.length / rowsPerPage));
        currentPage = Math.min(Math.max(currentPage, 1), pageCount);

        const start = (currentPage - 1) * rowsPerPage;
        const visibleRows = ordered.slice(start, start + rowsPerPage);

        tableBody.innerHTML = '';
        visibleRows.forEach(row => tableBody.appendChild(row));

        renderPagination(pageCount);
    }

    // Sort dilakukan di JS, langsung pada baris yang sudah dimuat
    sortSelect.addEventListener('change', () => {
        currentPage = 1;
        render();
    });

    render();
});
