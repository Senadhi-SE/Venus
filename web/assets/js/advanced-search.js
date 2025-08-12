document.addEventListener('DOMContentLoaded', () => {

    // Selectors and global elements
    const categoryContainer = document.getElementById('category-container');
    const colorContainer = document.getElementById('color-container');
    const applyFiltersBtn = document.querySelector('button.bg-indigo-600');
    const resetFiltersBtn = document.querySelector('button.bg-gray-200');
    const productGrid = document.getElementById('product-grid');
    const resultCount = document.getElementById('result-count');
    const searchInput = document.getElementById('search-input');
    const priceInputs = document.querySelectorAll('.filter-section:nth-child(3) input[type="number"]');

    let colorsButtons = []; // Will hold references to dynamically loaded color buttons

    // --- Load categories dynamically ---
    function loadCategories() {
        if (!categoryContainer) return;
        fetch('CategoryController')
            .then(response => {
                if (!response.ok) throw new Error('Network response was not ok');
                return response.json();
            })
            .then(data => {
                if (data.status && Array.isArray(data.categoryList)) {
                    categoryContainer.innerHTML = '';

                    data.categoryList.forEach(category => {
                        const label = document.createElement('label');
                        label.className = 'flex items-center';

                        const checkbox = document.createElement('input');
                        checkbox.type = 'checkbox';
                        checkbox.className = 'mr-2';
                        checkbox.value = category.name;

                        label.appendChild(checkbox);
                        label.appendChild(document.createTextNode(category.name));

                        categoryContainer.appendChild(label);
                    });
                } else {
                    categoryContainer.innerHTML = '<p class="text-gray-500">No categories found.</p>';
                }
            })
            .catch(err => {
                console.error('Error loading categories:', err);
                categoryContainer.innerHTML = '<p class="text-red-500">Failed to load categories.</p>';
            });
    }

    // --- Load colors dynamically ---
    function loadColors() {
        if (!colorContainer) return;
        fetch('ColorController')
            .then(response => {
                if (!response.ok) throw new Error('Network response was not ok');
                return response.json();
            })
            .then(data => {
                if (data.status && Array.isArray(data.colorList)) {
                    colorContainer.innerHTML = '';

                    data.colorList.forEach(color => {
                        const btn = document.createElement('button');
                        btn.type = 'button';
                        btn.className = 'w-8 h-8 rounded-full color-option border';
                        btn.style.backgroundColor = color.value;

                        btn.addEventListener('click', () => {
                            btn.classList.toggle('selected');
                        });

                        colorContainer.appendChild(btn);
                    });

                    // Update colorsButtons with newly created buttons
                    colorsButtons = Array.from(colorContainer.querySelectorAll('.color-option'));
                } else {
                    colorContainer.innerHTML = '<p class="text-gray-500">No colors found.</p>';
                }
            })
            .catch(err => {
                console.error('Error loading colors:', err);
                colorContainer.innerHTML = '<p class="text-red-500">Failed to load colors.</p>';
            });
    }

    // --- Helpers to get selected filter values ---

    // Get selected categories from dynamically loaded checkboxes
    function getSelectedCategories() {
        if (!categoryContainer) return [];
        const checkboxes = categoryContainer.querySelectorAll('input[type="checkbox"]');
        return Array.from(checkboxes)
            .filter(cb => cb.checked)
            .map(cb => cb.value);
    }

    // Get selected colors as hex strings from dynamically loaded buttons
    function getSelectedColors() {
        if (!colorsButtons.length) return [];
        return colorsButtons
            .filter(btn => btn.classList.contains('selected'))
            .map(btn => rgbToHex(window.getComputedStyle(btn).backgroundColor));
    }

    // RGB/RGBA color string to HEX string conversion
    function rgbToHex(rgb) {
        const result = rgb.match(/\d+/g);
        if (!result) return '';
        const r = parseInt(result[0], 10);
        const g = parseInt(result[1], 10);
        const b = parseInt(result[2], 10);
        return "#" + ((1 << 24) + (r << 16) + (g << 8) + b).toString(16).slice(1);
    }

    // Get price range from inputs, null if empty
    function getPriceRange() {
        const min = priceInputs[0] && priceInputs[0].value ? parseFloat(priceInputs[0].value) : null;
        const max = priceInputs[1] && priceInputs[1].value ? parseFloat(priceInputs[1].value) : null;
        return { min, max };
    }

    // Build URL query string with all filter params
    function buildQueryParams() {
        const params = new URLSearchParams();
        if (searchInput && searchInput.value.trim()) {
            params.append('name', searchInput.value.trim());
        }

        const categories = getSelectedCategories();
        if (categories.length) {
            params.append('categories', categories.join(','));
        }

        const { min, max } = getPriceRange();
        if (min !== null) params.append('minPrice', min);
        if (max !== null) params.append('maxPrice', max);

        const colors = getSelectedColors();
        if (colors.length) {
            params.append('colors', colors.join(','));
        }

        return params.toString();
    }

    // --- Render products dynamically ---
    function renderProducts(products) {
        if (!productGrid) return;

        productGrid.innerHTML = '';
        if (!products || products.length === 0) {
            productGrid.innerHTML = '<p class="text-center text-gray-500">No products found.</p>';
            if (resultCount) resultCount.textContent = '0';
            return;
        }

        products.forEach(p => {
            const card = document.createElement('div');
            card.className = 'product-card bg-white rounded-lg shadow overflow-hidden transition-all duration-300';

            card.innerHTML = `
                <div class="relative">
                  <img src="product-images/${p.id}/image1.jpeg" alt="${p.name}" class="w-full h-64 object-cover">
                  <button class="absolute top-2 right-2 bg-white p-2 rounded-full text-gray-500 hover:text-red-500">
                      <i class="fas fa-heart"></i>
                  </button>
                </div>
                <div class="p-4">
                  <div class="flex justify-between items-start">
                    <div>
                      <h3 class="font-bold text-lg">${p.name}</h3>
                      <p class="text-gray-500">${p.category ? p.category.name : ''}</p>
                    </div>
                    <span class="text-indigo-600 font-bold">LKR ${p.price.toFixed(2)}</span>
                  </div>
                  <button class="mt-4 w-full bg-gray-100 hover:bg-indigo-600 hover:text-white text-gray-800 py-2 rounded transition">
                    Add to Cart
                  </button>
                </div>
            `;
            productGrid.appendChild(card);
        });

        if (resultCount) resultCount.textContent = products.length.toString();
    }

    // --- Fetch filtered products from backend ---
    async function fetchFilteredProducts() {
        const queryString = buildQueryParams();
        const apiUrl = 'ProductSearchController'; // Adjust to your real servlet URL

        if (!applyFiltersBtn) return;
        applyFiltersBtn.disabled = true;

        try {
            const response = await fetch(`${apiUrl}?${queryString}`, {
                method: 'GET',
                headers: { 'Accept': 'application/json' }
            });

            applyFiltersBtn.disabled = false;

            if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
            const data = await response.json();

            if (data.status && data.products) {
                renderProducts(data.products);
            } else {
                if (productGrid) productGrid.innerHTML = `<p class="text-center text-gray-500">${data.message || 'No products found.'}</p>`;
                if (resultCount) resultCount.textContent = '0';
            }
        } catch (err) {
            applyFiltersBtn.disabled = false;
            if (productGrid) productGrid.innerHTML = '<p class="text-center text-red-500">Error loading products.</p>';
            if (resultCount) resultCount.textContent = '0';
            console.error('Fetch error:', err);
        }
    }

    // --- Event Listeners ---

    // Apply Filters button
    if (applyFiltersBtn) {
        applyFiltersBtn.addEventListener('click', e => {
            e.preventDefault();
            fetchFilteredProducts();
        });
    }

    // Reset All button clears all filters and reloads products
    if (resetFiltersBtn) {
        resetFiltersBtn.addEventListener('click', e => {
            e.preventDefault();

            if (searchInput) searchInput.value = '';
            if (categoryContainer) {
                categoryContainer.querySelectorAll('input[type="checkbox"]').forEach(cb => cb.checked = false);
            }
            priceInputs.forEach(input => input.value = '');

            if (colorsButtons.length) {
                colorsButtons.forEach(btn => btn.classList.remove('selected'));
            }

            fetchFilteredProducts();
        });
    }

    // Live search input with 300ms debounce
    if (searchInput) {
        let debounceTimer;
        searchInput.addEventListener('input', () => {
            clearTimeout(debounceTimer);
            debounceTimer = setTimeout(() => {
                fetchFilteredProducts();
            }, 300);
        });
    }

    // Initial load: load filters and products
    loadCategories();
    loadColors();

    // After colors load, update colorsButtons reference
    setTimeout(() => {
        colorsButtons = colorContainer ? Array.from(colorContainer.querySelectorAll('.color-option')) : [];
    }, 500);

    // Initial product fetch after short delay to ensure filters loaded
    setTimeout(fetchFilteredProducts, 700);

});
