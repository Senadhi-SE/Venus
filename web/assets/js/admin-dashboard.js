
window.addEventListener("load", function () {
    loadCategories();
//    loadProducts();
    fetchAndDisplayProducts();
});

async function loadCategories() {
    const response = await fetch("CategoryController");
    if (response.ok) {
        const responseObj = await response.json();

        // Select the <select> element from the DOM
        const selectElement = document.getElementById("category-select");

        // Loop over categories and add options
        responseObj.categoryList.forEach(category => {
            const option = document.createElement('option');
            option.value = category.id;       // value can be category.id or category.name depending on your use case
            option.text = category.name;
            selectElement.appendChild(option);
        });
    } else {
        console.error('HTTP error', response.status);
    }
}

//// Constants and state
//const MAX_COLORS = 3;
//let selectedColors = [];
//
//// DOM elements
//const selectedColorsContainer = document.getElementById('selected-colors-container');
//const maxColorsWarning = document.querySelector('.max-colors-warning');
//const colorOptionsContainer = document.querySelector('.color-options');
//
//// Load colors from server
//async function loadColors() {
//    try {
//        const response = await fetch("ColorController");
//        if (!response.ok)
//            throw new Error(`HTTP error! status: ${response.status}`);
//
//        const responseObj = await response.json();
//        //console.log(responseObj);
//
//        renderColorOptions(responseObj.colorList);
//    } catch (error) {
//        console.error('Failed to load colors:', error);
//    }
//}
//
//// Render color options to DOM
//function renderColorOptions(colors) {
//    colorOptionsContainer.innerHTML = '';
//
//    colors.forEach(color => {
//        const colorDiv = document.createElement('div');
//        colorDiv.className = 'color-option';
//        colorDiv.dataset.color = color.value;
//        colorDiv.style.backgroundColor = color.value;
//
//        // Special handling for white color
//        if (color.value.toLowerCase() === '#ffffff') {
//            colorDiv.dataset.isWhite = "true";
//        }
//
//        // Add selected class if already chosen
//        if (selectedColors.includes(color.value)) {
//            colorDiv.classList.add('selected');
//        }
//
//        colorOptionsContainer.appendChild(colorDiv);
//    });
//}
//
//// Event delegation for color selection
//colorOptionsContainer.addEventListener('click', (e) => {
//    const colorOption = e.target.closest('.color-option');
//    if (!colorOption)
//        return;
//
//    const color = colorOption.dataset.color;
//    const isSelected = colorOption.classList.contains('selected');
//
//    if (isSelected) {
//        // Deselect color
//        colorOption.classList.remove('selected');
//        selectedColors = selectedColors.filter(c => c !== color);
//        colorOptionsContainer.classList.remove('max-colors-visible');
//    } else {
//        // Select new color
//        if (selectedColors.length >= MAX_COLORS) {
//            maxColorsWarning.style.display = 'block';
//            colorOptionsContainer.classList.add('max-colors-visible');
//            return;
//        }
//        colorOption.classList.add('selected');
//        selectedColors.push(color);
//        maxColorsWarning.style.display = 'none';
//        colorOptionsContainer.classList.remove('max-colors-visible');
//    }
//
//    updateSelectedColorsDisplay();
//});
//
//// Update selected colors display
//function updateSelectedColorsDisplay() {
//    selectedColorsContainer.innerHTML = '';
//
//    selectedColors.forEach(color => {
//        const colorElement = document.createElement('div');
//        colorElement.className = 'selected-color';
//
//        // Create color swatch with optional border for white
//        const swatchStyle = color.toLowerCase() === '#ffffff' ?
//                'style="border: 1px solid #ddd"' :
//                '';
//
//        colorElement.innerHTML = `
//            <span ${swatchStyle}></span>
//            <button type="button" class="remove-color" data-color="${color}">&times;</button>
//        `;
//
//        // Set swatch color
//        const swatch = colorElement.querySelector('span');
//        swatch.style.backgroundColor = color;
//
//        selectedColorsContainer.appendChild(colorElement);
//    });
//
//    // Add event listeners to remove buttons
//    document.querySelectorAll('.remove-color').forEach(btn => {
//        btn.addEventListener('click', (e) => {
//            e.stopPropagation();
//            removeColor(btn.dataset.color);
//        });
//    });
//}
//
//// Remove selected color
//function removeColor(color) {
//    // Remove from selected array
//    selectedColors = selectedColors.filter(c => c !== color);
//
//    // Update color options display
//    document.querySelectorAll('.color-option').forEach(option => {
//        if (option.dataset.color === color) {
//            option.classList.remove('selected');
//        }
//    });
//
//    // Update display and warnings
//    updateSelectedColorsDisplay();
//    maxColorsWarning.style.display = 'none';
//    colorOptionsContainer.classList.remove('max-colors-visible');
//}
//
//// Initialize on page load
//document.addEventListener('DOMContentLoaded', () => {
//    loadColors();
//
//    // Initialize selected colors display
//    updateSelectedColorsDisplay();
//
//    // Set up event listener for any initial color options
////    colorOptionsContainer.addEventListener('click', handleColorSelection);
//});

async function saveProduct() {
    const pname = document.getElementById("pname").value;
    const description = document.getElementById("description").value;
    const price = document.getElementById("price").value;
    const qty = document.getElementById("qty").value;
    const category = document.getElementById("category-select").value;

    // Get selected colors
    const chosenColors = selectedColors;

    // Create FormData
    const form = new FormData();

    // Add text fields
    form.append("pname", pname);
    form.append("description", description);
    form.append("price", price);
    form.append("qty", qty);
    form.append("category", category);

    // Add colors as JSON string
    form.append("chosenColors", JSON.stringify(chosenColors));

    // Add uploaded images
    uploadedImages.forEach((imgObj, index) => {
        form.append(`image${index + 1}`, imgObj.file);
    });

    // Optional: Add image count metadata
    form.append("imageCount", uploadedImages.length.toString());

    // Send to server
    try {
        const response = await fetch("ProductController", {
            method: "POST",
            body: form
        });

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }

        const result = await response.json();
        console.log(result.message);
        return result.message;
        fetchAndDisplayProducts();
    } catch (error) {
        console.log(error);
    }
}

// Function to fetch and display products
async function fetchAndDisplayProducts() {
    try {
        const response = await fetch('ProductController');
        if (!response.ok) {
            throw new Error(`HTTP error! Status: ${response.status}`);
        }

        const productData = await response.json();
        console.log(productData);
        // Check if data is valid
        if (!productData.status || !productData.productList) {
            throw new Error('Invalid data format from server');
        }
        renderProducts(productData);
    } catch (error) {
        console.error('Error:', error);
        const container = document.querySelector('.space-y-4');
        container.innerHTML = `
      <div class="p-4 text-red-500 bg-red-50 rounded-lg">
        Error loading products: ${error.message}
      </div>
    `;
    }
}

// Function to render products
function renderProducts(productData) {
    const container = document.querySelector('.space-y-4');

    // Clear existing content
    container.innerHTML = '';

    // Create product elements
    productData.productList.forEach(product => {
        const productElement = document.createElement('div');
        productElement.className = 'flex items-center p-4 border border-gray-200 rounded-lg hover:bg-gray-50';
        // Add data attribute for product ID
        productElement.dataset.productId = product.id;        

        // Format price as currency
        const formattedPrice = new Intl.NumberFormat('en-US', {
            style: 'currency',
            currency: 'USD'
        }).format(product.price / 100);

        productElement.innerHTML = `
      <div class="flex-shrink-0">
        <img class="h-16 w-16 object-cover rounded" 
             src="product-images/${product.id}/image1.jpeg" 
             alt="${product.name}">
      </div>
      <div class="ml-4 flex-1">
        <div class="text-sm font-medium text-gray-900">${product.title}</div>
        <div class="text-xs text-gray-500">${product.description}</div>
        <div class="mt-1 flex items-center">
          <span class="text-sm font-medium text-indigo-600">${formattedPrice}</span>
          <span class="mx-2 text-gray-300">•</span>
          <span class="text-sm text-gray-500">In stock: <span class="font-medium">${product.qty}</span></span>
          <span class="mx-2 text-gray-300">•</span>
          <span class="text-sm text-gray-500">Status: ${product.status.name}</span>
        </div>
      </div>
      <div class="flex space-x-2">
        <button class="p-2 rounded-full hover:bg-gray-100 text-gray-600 edit-btn" data-id="${product.id}">
          <i class="fas fa-edit"></i>
        </button>
        <button class="p-2 rounded-full hover:bg-gray-100 text-red-600 delete-btn" data-id="${product.id}">
          <i class="fas fa-trash-alt"></i>
        </button>
      </div>
    `;

        container.appendChild(productElement);
    });

    // Add event listeners for buttons
    document.querySelectorAll('.edit-btn').forEach(button => {
        button.addEventListener('click', () => handleEdit(button.dataset.id));
    });

    document.querySelectorAll('.delete-btn').forEach(button => {
        button.addEventListener('click', () => handleDelete(button.dataset.id));
    });
}

async function handleDelete(productId) {
    // Show SweetAlert2 confirmation dialog
    const {isConfirmed} = await Swal.fire({
        title: 'Are you sure?',
        text: "You won't be able to revert this!",
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#3085d6',
        cancelButtonColor: '#d33',
        confirmButtonText: 'Yes, delete it!',
        cancelButtonText: 'Cancel',
        reverseButtons: true,
        customClass: {
            container: 'z-50' // Ensure proper z-index
        }
    });

    if (!isConfirmed)
        return;

    try {
        // Show loading indicator
        Swal.fire({
            title: 'Processing',
            text: 'Deleting product...',
            icon: 'info',
            showConfirmButton: false,
            allowOutsideClick: false,
            willOpen: () => {
                Swal.showLoading();
            }
        });

        // Send DELETE request
        const response = await fetch(`ProductController?productId=${productId}`, {
            method: "DELETE"
        });

        // Close loading indicator
        Swal.close();

        if (!response.ok) {
            throw new Error(`HTTP error! Status: ${response.status}`);
        }

        const result = await response.json();

        if (result.status) {
            // Remove product from UI
            const productElement = document.querySelector(`[data-product-id="${productId}"]`);
            if (productElement) {
                productElement.remove();
                // Show success notification
                Swal.fire({
                    title: 'Deleted!',
                    text: 'Product status updated to inactive',
                    icon: 'success',
                    timer: 2000,
                    timerProgressBar: true,
                    showConfirmButton: false
                });
            }
        } else {
            throw new Error(result.message || "Failed to update product status");
        }
    } catch (error) {
        console.error('Delete error:', error);
        // Show error notification
        Swal.fire({
            title: 'Error!',
            text: `Delete failed: ${error.message}`,
            icon: 'error',
            confirmButtonText: 'OK'
        });
    }
}


async function handleEdit(productId) {
    try {
        // Show loading indicator while fetching product details
        Swal.fire({
            title: 'Loading Product',
            text: 'Please wait...',
            allowOutsideClick: false,
            showConfirmButton: false,
            willOpen: () => Swal.showLoading()
        });

        // Fetch product details
        const response = await fetch(`SingleProductController?productId=${productId}`);
        Swal.close();

        if (!response.ok) {
            throw new Error(`HTTP error! Status: ${response.status}`);
        }

        const result = await response.json();

        if (!result.status || !result.product) {
            throw new Error(result.message || "Failed to fetch product details");
        }

        const product = result.product;

        // Create edit form with SweetAlert2
        const {value: formValues} = await Swal.fire({
            title: 'Edit Product',
            html: `
        <div class="space-y-4">
  <div>
    <label class="block text-left text-sm font-medium text-gray-700 mb-1">Name</label>
    <input id="swal-name" class="swal2-input" value="${product.name}">
  </div>
  <div>
    <label class="block text-left text-sm font-medium text-gray-700 mb-1">Title</label>
    <input id="swal-title" class="swal2-input" value="${product.title}">
  </div>
  <div>
    <label class="block text-left text-sm font-medium text-gray-700 mb-1">Description</label>
    <textarea id="swal-description" class="swal2-textarea" style="height:100px">${product.description}</textarea>
  </div>
  <div class="grid grid-cols-2 gap-4">
    <div>
      <label class="block text-left text-sm font-medium text-gray-700 mb-1">Price</label>
      <input type="number" id="swal-price" class="swal2-input" value="${product.price}">
    </div>
    <div>
      <label class="block text-left text-sm font-medium text-gray-700 mb-1">Quantity</label>
      <input type="number" id="swal-qty" class="swal2-input" value="${product.qty}">
    </div>
  </div>
</div>
      `,
            width: '800px',
            focusConfirm: false,
            showCancelButton: true,
            confirmButtonText: 'Update Product',
            cancelButtonText: 'Cancel',
            preConfirm: () => {
                return {
                    name: document.getElementById('swal-name').value,
                    title: document.getElementById('swal-title').value,
                    description: document.getElementById('swal-description').value,
                    price: document.getElementById('swal-price').value,
                    qty: document.getElementById('swal-qty').value
                };
            },
            validation: (values) => {
                if (!values.name || !values.title || !values.description || !values.price || !values.qty) {
                    return "All fields are required!";
                }
                if (values.price < 0 || values.qty < 0) {
                    return "Price and quantity must be positive numbers!";
                }
            }
        });

        if (formValues) {
            // Show loading indicator
            Swal.fire({
                title: 'Updating Product',
                text: 'Please wait...',
                allowOutsideClick: false,
                showConfirmButton: false,
                willOpen: () => Swal.showLoading()
            });

            // Prepare data for backend
            const updatedProduct = {
                id: productId,
                name: formValues.name,
                title: formValues.title,
                description: formValues.description,
                price: Number(formValues.price),
                qty: Number(formValues.qty),
                category: {id: product.category.id},
                status: {id: product.status.id},
                created_at: product.created_at
            };

            // Send update request
            const updateResponse = await fetch('ProductController', {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(updatedProduct)
            });

            Swal.close();

            if (!updateResponse.ok) {
                throw new Error(`HTTP error! Status: ${updateResponse.status}`);
            }

            const updateResult = await updateResponse.json();

            if (updateResult.status) {
                // Success - refresh product list
                await fetchAndDisplayProducts();
                Swal.fire({
                    title: 'Updated!',
                    text: 'Product has been updated successfully',
                    icon: 'success',
                    timer: 2000,
                    timerProgressBar: true,
                    showConfirmButton: false
                });
            } else {
                throw new Error(updateResult.message || 'Update failed on server');
            }
        }
    } catch (error) {
        Swal.fire({
            title: 'Error!',
            text: error.message,
            icon: 'error',
            confirmButtonText: 'OK'
        });
    }
}

// Category Management JavaScript - Fixed Version
class CategoryManager {
    constructor() {
        this.currentPage = 1;
        this.pageSize = 3; // Set to 3 categories per page
        this.totalCount = 0;
        this.totalPages = 0;
        this.isEditing = false;
        this.editingCategoryId = null;
        this.categories = [];

        this.init();
    }

    init() {
        this.bindEvents();
        this.loadCategories();
    }

    bindEvents() {
        // Form submission
        const form = document.getElementById('categoryForm');
        if (form) {
            form.addEventListener('submit', (e) => this.handleFormSubmit(e));
        }

        // Cancel button
        const cancelBtn = document.getElementById('cancel-btn');
        if (cancelBtn) {
            cancelBtn.addEventListener('click', () => this.resetForm());
        }

        // Add Category button in header
        const addButton = document.querySelector('.content-section-header button');
        if (addButton) {
            addButton.addEventListener('click', () => this.showAddForm());
        }

        // Real-time validation and character counter
        const nameInput = document.getElementById('categoryName');
        if (nameInput) {
            nameInput.addEventListener('input', () => {
                this.updateCharacterCount();
                this.validateNameField();
            });
            nameInput.addEventListener('blur', () => this.validateNameField());
        }

        // Pagination controls
        const prevBtn = document.getElementById('prev-page');
        const nextBtn = document.getElementById('next-page');

        if (prevBtn) {
            prevBtn.addEventListener('click', () => {
                if (this.currentPage > 1) {
                    this.loadCategories(this.currentPage - 1);
                }
            });
        }

        if (nextBtn) {
            nextBtn.addEventListener('click', () => {
                if (this.currentPage < this.totalPages) {
                    this.loadCategories(this.currentPage + 1);
                }
            });
        }
    }

    // Update character counter
    updateCharacterCount() {
        const nameInput = document.getElementById('categoryName');
        const charCount = document.getElementById('char-count');
        if (nameInput && charCount) {
            const length = nameInput.value.length;
            charCount.textContent = `${length}/15`;
            charCount.className = length > 15 ? 'text-red-500 font-semibold' : 'text-gray-500';
        }
    }

    // Load categories with pagination
    async loadCategories(page = 1) {
        try {
            this.showLoading(true);

            const response = await fetch(`CategoryController?page=${page}&size=${this.pageSize}`);

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            const data = await response.json();

            if (data.status) {
                this.categories = data.categoryList || [];
                this.currentPage = data.page || page;
                this.totalCount = data.totalCount || 0;
                this.totalPages = Math.ceil(this.totalCount / this.pageSize);

                this.renderCategories();
                this.updatePaginationUI();
                this.updateCategoryCount();
            } else {
                this.showError('Failed to load categories: ' + (data.message || 'Unknown error'));
            }
        } catch (error) {
            console.error('Error loading categories:', error);
            this.showError('Network error. Please check your connection and try again.');
        } finally {
            this.showLoading(false);
    }
    }

    // Render categories list
    renderCategories() {
        const container = document.getElementById('category-container');
        const placeholder = document.getElementById('no-categories-placeholder');

        if (!container)
            return;

        // Clear existing categories but keep template and placeholder
        const template = document.getElementById('category-item-template');
        container.innerHTML = '';
        if (template)
            container.appendChild(template);
        if (placeholder)
            container.appendChild(placeholder);

        if (this.categories.length === 0) {
            placeholder.style.display = 'block';
            return;
        }

        placeholder.style.display = 'none';

        // Render categories
        this.categories.forEach(category => {
            const categoryElement = this.createCategoryElement(category);
            container.appendChild(categoryElement);
        });
    }

    // Create individual category element
    createCategoryElement(category) {
        const div = document.createElement('div');
        div.className = 'category-item p-3 rounded-lg flex items-center justify-between border border-gray-200 hover:shadow-md transition cursor-pointer bg-gray-50 hover:bg-gray-100';
        div.dataset.categoryId = category.id;

        const createdDate = category.created_at ?
                new Date(category.created_at).toLocaleDateString('en-US', {
            year: 'numeric',
            month: '2-digit',
            day: '2-digit'
        }) : 'N/A';

        div.innerHTML = `
            <div class="flex items-center space-x-3">
                <i class="fas fa-folder text-indigo-500 text-lg"></i>
                <div>
                    <div class="font-medium category-name text-gray-800">${this.escapeHtml(category.name)}</div>
                    <div class="text-xs text-gray-400 category-date">Created: ${createdDate}</div>
                    ${category.description ? `<div class="text-xs text-gray-600 mt-1 max-w-xs truncate" title="${this.escapeHtml(category.description)}">${this.escapeHtml(category.description)}</div>` : ''}
                </div>
            </div>
            <div class="flex space-x-2">
                <button class="edit-btn p-2 text-gray-600 hover:text-indigo-600 hover:bg-indigo-50 rounded transition" 
                        aria-label="Edit category" title="Edit Category">
                    <i class="fas fa-edit text-sm"></i>
                </button>
                <button class="delete-btn p-2 text-gray-600 hover:text-red-600 hover:bg-red-50 rounded transition" 
                        aria-label="Delete category" title="Delete Category">
                    <i class="fas fa-trash-alt text-sm"></i>
                </button>
            </div>
        `;

        // Bind events
        div.querySelector('.edit-btn').addEventListener('click', (e) => {
            e.stopPropagation();
            this.editCategory(category);
        });

        div.querySelector('.delete-btn').addEventListener('click', (e) => {
            e.stopPropagation();
            this.confirmDeleteCategory(category);
        });

        return div;
    }

    // Update pagination UI
    updatePaginationUI() {
        const prevBtn = document.getElementById('prev-page');
        const nextBtn = document.getElementById('next-page');
        const pageNumbers = document.getElementById('page-numbers');
        const showingFrom = document.getElementById('showing-from');
        const showingTo = document.getElementById('showing-to');
        const totalItems = document.getElementById('total-items');

        // Update pagination buttons
        if (prevBtn) {
            prevBtn.disabled = this.currentPage <= 1;
            prevBtn.className = `px-3 py-1 rounded text-sm border transition ${
                    this.currentPage <= 1
                    ? 'bg-gray-100 text-gray-400 cursor-not-allowed border-gray-200'
                    : 'bg-white text-gray-700 hover:bg-gray-50 border-gray-300'
                    }`;
        }
        if (nextBtn) {
            nextBtn.disabled = this.currentPage >= this.totalPages;
            nextBtn.className = `px-3 py-1 rounded text-sm border transition ${
                    this.currentPage >= this.totalPages
                    ? 'bg-gray-100 text-gray-400 cursor-not-allowed border-gray-200'
                    : 'bg-white text-gray-700 hover:bg-gray-50 border-gray-300'
                    }`;
        }

        // Update showing text
        const from = this.totalCount === 0 ? 0 : ((this.currentPage - 1) * this.pageSize) + 1;
        const to = Math.min(this.currentPage * this.pageSize, this.totalCount);

        if (showingFrom)
            showingFrom.textContent = from;
        if (showingTo)
            showingTo.textContent = to;
        if (totalItems)
            totalItems.textContent = this.totalCount;

        // Update page numbers
        if (pageNumbers) {
            pageNumbers.innerHTML = this.generatePageNumbers();
            // Attach event listeners to new page buttons
            this.attachPageButtonListeners();
        }

        // Hide pagination if only one page or no items
        const paginationContainer = document.querySelector('.pagination-container');
        if (paginationContainer) {
            paginationContainer.style.display = this.totalPages <= 1 ? 'none' : 'flex';
        }
    }

    // Attach event listeners to page buttons
    attachPageButtonListeners() {
        const pageButtons = document.querySelectorAll('.page-btn:not([disabled])');
        pageButtons.forEach(btn => {
            btn.addEventListener('click', (e) => {
                e.preventDefault();
                const page = parseInt(e.target.dataset.page);
                if (page && page !== this.currentPage && page >= 1 && page <= this.totalPages) {
                    this.loadCategories(page);
                }
            });
        });
    }

    // Generate page numbers with improved logic
    generatePageNumbers() {
        if (this.totalPages <= 1)
            return '';

        let pages = [];
        const current = this.currentPage;
        const total = this.totalPages;

        if (total <= 7) {
            // If we have 7 or fewer pages, show them all
            for (let i = 1; i <= total; i++) {
                pages.push(i);
            }
        } else {
            // Always show first page
            pages.push(1);

            if (current <= 4) {
                // Near the beginning
                for (let i = 2; i <= 5; i++) {
                    pages.push(i);
                }
                pages.push('...');
                pages.push(total);
            } else if (current >= total - 3) {
                // Near the end
                pages.push('...');
                for (let i = total - 4; i <= total; i++) {
                    pages.push(i);
                }
            } else {
                // In the middle
                pages.push('...');
                for (let i = current - 1; i <= current + 1; i++) {
                    pages.push(i);
                }
                pages.push('...');
                pages.push(total);
            }
        }

        return pages.map(page => {
            if (page === '...') {
                return '<span class="px-2 py-1 text-gray-400 text-sm select-none">...</span>';
            }

            const isActive = page === current;
            return `
                <button class="page-btn px-3 py-1 rounded text-sm border transition ${
                    isActive
                    ? 'bg-indigo-600 text-white border-indigo-600 cursor-default'
                    : 'bg-white text-gray-700 border-gray-300 hover:bg-gray-50 hover:border-gray-400'
                    }" data-page="${page}" ${isActive ? 'disabled' : ''}>
                    ${page}
                </button>
            `;
        }).join('');
    }

    // Update category count
    updateCategoryCount() {
        const countElement = document.getElementById('category-count');
        if (countElement) {
            const text = this.totalCount === 1 ? '1 category' : `${this.totalCount} categories`;
            countElement.textContent = text;
        }
    }

    // Handle form submission
    async handleFormSubmit(e) {
        e.preventDefault();

        if (!this.validateForm()) {
            return;
        }

        const formData = new FormData(e.target);
        const categoryData = {
            name: formData.get('categoryName').trim(),
            description: formData.get('categoryDescription').trim()
        };

        if (this.isEditing) {
            categoryData.id = this.editingCategoryId;
            await this.updateCategory(categoryData);
        } else {
            await this.createCategory(categoryData);
        }
    }

    // Create new category
    async createCategory(categoryData) {
        try {
            this.setFormLoading(true);

            const response = await fetch('CategoryController', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json'
                },
                body: JSON.stringify(categoryData)
            });

            const result = await response.json();

            if (result.status) {
                this.showSuccess('Category created successfully!');
                this.resetForm();

                // Update local state and UI immediately if we have the new category data
                if (result.category) {
                    this.totalCount += 1;
                    this.updateCategoryCount();

                    // If we're on the last page and it's not full, add to current page
                    const currentPageItemCount = this.categories.length;
                    if (currentPageItemCount < this.pageSize) {
                        this.categories.push(result.category);
                        this.renderCategories();
                        this.updatePaginationUI();
                    } else {
                        // Go to the new last page
                        const newTotalPages = Math.ceil(this.totalCount / this.pageSize);
                        this.loadCategories(newTotalPages);
                    }
                } else {
                    // Fallback: reload from server
                    const newTotalPages = Math.ceil((this.totalCount + 1) / this.pageSize);
                    this.loadCategories(newTotalPages);
                }
            } else {
                this.showError(result.message || 'Failed to create category');
            }
        } catch (error) {
            console.error('Error creating category:', error);
            this.showError('Network error. Please try again.');
        } finally {
            this.setFormLoading(false);
        }
    }

    // Update existing category
    async updateCategory(categoryData) {
        try {
            this.setFormLoading(true);

            const response = await fetch('CategoryController', {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json'
                },
                body: JSON.stringify(categoryData)
            });

            const result = await response.json();

            if (result.status) {
                this.showSuccess('Category updated successfully!');

                // Update the local categories array with the updated data
                if (result.category) {
                    const categoryIndex = this.categories.findIndex(cat => cat.id === categoryData.id);
                    if (categoryIndex !== -1) {
                        this.categories[categoryIndex] = {...result.category};
                        // Re-render categories with updated data
                        this.renderCategories();
                    }
                } else {
                    // Fallback: reload from server if updated category not in response
                    this.loadCategories(this.currentPage);
                }

                this.resetForm();
            } else {
                this.showError(result.message || 'Failed to update category');
            }
        } catch (error) {
            console.error('Error updating category:', error);
            this.showError('Network error. Please try again.');
        } finally {
            this.setFormLoading(false);
        }
    }

    // Edit category
    editCategory(category) {
        this.isEditing = true;
        this.editingCategoryId = category.id;

        // Populate form
        document.getElementById('categoryName').value = category.name;
        document.getElementById('categoryDescription').value = category.description || '';

        // Update form UI
        const formTitle = document.getElementById('form-title');
        const submitBtn = document.getElementById('submit-btn');

        if (formTitle)
            formTitle.textContent = 'Edit Category';
        if (submitBtn)
            submitBtn.textContent = 'Update Category';

        // Update character count
        this.updateCharacterCount();

        // Scroll to form and focus
        document.querySelector('.card').scrollIntoView({behavior: 'smooth', block: 'start'});
        setTimeout(() => {
            document.getElementById('categoryName').focus();
        }, 500);
    }

    // Confirm delete category
    confirmDeleteCategory(category) {
        const modal = this.createConfirmModal(
                'Delete Category',
                `Are you sure you want to delete "<strong>${this.escapeHtml(category.name)}</strong>"? This action cannot be undone.`,
                'Delete',
                'bg-red-600 hover:bg-red-700',
                () => this.deleteCategory(category.id)
        );
        document.body.appendChild(modal);
    }

    // Delete category - FIXED VERSION
    async deleteCategory(categoryId) {
        try {
            // Use URL parameters instead of request body for DELETE
            const response = await fetch(`CategoryController?id=${categoryId}`, {
                method: 'DELETE',
                headers: {
                    'Accept': 'application/json'
                }
            });

            // Check if response has content before parsing JSON
            const contentType = response.headers.get('content-type');
            let result;

            if (contentType && contentType.includes('application/json')) {
                const text = await response.text();
                if (text.trim()) {
                    result = JSON.parse(text);
                } else {
                    result = {status: response.ok};
                }
            } else {
                result = {status: response.ok};
            }

            if (response.ok && result.status) {
                this.showSuccess('Category deleted successfully!');

                // Update local state immediately
                this.categories = this.categories.filter(cat => cat.id !== categoryId);
                this.totalCount -= 1;
                this.updateCategoryCount();

                // Smart pagination: if current page becomes empty, go to previous page
                if (this.categories.length === 0 && this.currentPage > 1) {
                    this.loadCategories(this.currentPage - 1);
                } else {
                    // Re-render current page with updated data
                    this.renderCategories();
                    this.totalPages = Math.ceil(this.totalCount / this.pageSize);
                    this.updatePaginationUI();

                    // If we're on a page that no longer exists, go to the last valid page
                    if (this.currentPage > this.totalPages && this.totalPages > 0) {
                        this.loadCategories(this.totalPages);
                    }
                }
            } else {
                this.showError(result.message || `Failed to delete category (Status: ${response.status})`);
            }
        } catch (error) {
            console.error('Error deleting category:', error);
            this.showError('Network error. Please try again.');
        }
    }

    // Form validation with real-time duplicate checking
    validateForm() {
        const nameField = document.getElementById('categoryName');
        const name = nameField.value.trim();

        let isValid = true;

        // Clear previous errors
        this.clearFieldError(nameField);

        // Validate name
        if (!name) {
            this.showFieldError(nameField, 'Category name is required');
            isValid = false;
        } else if (name.length > 15) {
            this.showFieldError(nameField, 'Category name must be 15 characters or fewer');
            isValid = false;
        }

        // Check for duplicate names (case-insensitive) using current local data
        const isDuplicate = this.categories.some(cat =>
            cat.name.toLowerCase() === name.toLowerCase() &&
                    (!this.isEditing || cat.id !== this.editingCategoryId)
        );

        if (isDuplicate) {
            this.showFieldError(nameField, 'A category with this name already exists');
            isValid = false;
        }

        return isValid;
    }

    // Real-time name field validation with duplicate checking
    validateNameField() {
        const nameField = document.getElementById('categoryName');
        const name = nameField.value.trim();

        this.clearFieldError(nameField);

        if (name.length > 15) {
            this.showFieldError(nameField, 'Category name must be 15 characters or fewer');
            return;
        }

        // Real-time duplicate checking
        if (name) {
            const isDuplicate = this.categories.some(cat =>
                cat.name.toLowerCase() === name.toLowerCase() &&
                        (!this.isEditing || cat.id !== this.editingCategoryId)
            );

            if (isDuplicate) {
                this.showFieldError(nameField, 'A category with this name already exists');
            }
        }
    }

    // Show field error
    showFieldError(field, message) {
        field.classList.add('border-red-500', 'focus:ring-red-500');
        field.classList.remove('border-gray-300', 'focus:ring-indigo-500');

        let errorDiv = field.parentNode.querySelector('.field-error');
        if (!errorDiv) {
            errorDiv = document.createElement('div');
            errorDiv.className = 'field-error text-red-500 text-xs mt-1';
            field.parentNode.appendChild(errorDiv);
        }
        errorDiv.innerHTML = message;
    }

    // Clear field error
    clearFieldError(field) {
        field.classList.remove('border-red-500', 'focus:ring-red-500');
        field.classList.add('border-gray-300', 'focus:ring-indigo-500');

        const errorDiv = field.parentNode.querySelector('.field-error');
        if (errorDiv) {
            errorDiv.remove();
        }
    }

    // Reset form
    resetForm() {
        const form = document.getElementById('categoryForm');
        if (form)
            form.reset();

        // Reset editing state
        this.isEditing = false;
        this.editingCategoryId = null;

        // Reset form UI
        const formTitle = document.getElementById('form-title');
        const submitBtn = document.getElementById('submit-btn');

        if (formTitle)
            formTitle.textContent = 'Add New Category';
        if (submitBtn)
            submitBtn.textContent = 'Save Category';

        // Clear any field errors
        const nameField = document.getElementById('categoryName');
        if (nameField)
            this.clearFieldError(nameField);

        // Reset character counter
        this.updateCharacterCount();
    }

    // Show add form
    showAddForm() {
        this.resetForm();
        document.querySelector('.card').scrollIntoView({behavior: 'smooth', block: 'start'});
        setTimeout(() => {
            document.getElementById('categoryName').focus();
        }, 500);
    }

    // Loading states
    showLoading(show) {
        const container = document.getElementById('category-container');
        const placeholder = document.getElementById('no-categories-placeholder');

        if (!container)
            return;

        if (show) {
            placeholder.style.display = 'none';
            const loadingDiv = document.createElement('div');
            loadingDiv.id = 'loading-indicator';
            loadingDiv.className = 'flex justify-center items-center py-8';
            loadingDiv.innerHTML = `
                <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-indigo-600"></div>
                <span class="ml-3 text-gray-600">Loading categories...</span>
            `;
            container.appendChild(loadingDiv);
        } else {
            const loadingDiv = document.getElementById('loading-indicator');
            if (loadingDiv) {
                loadingDiv.remove();
            }
        }
    }

    setFormLoading(loading) {
        const submitBtn = document.getElementById('submit-btn');
        const form = document.getElementById('categoryForm');

        if (loading) {
            submitBtn.disabled = true;
            submitBtn.innerHTML = `
                <div class="flex items-center justify-center">
                    <div class="animate-spin rounded-full h-4 w-4 border-b-2 border-white mr-2"></div>
                    ${this.isEditing ? 'Updating...' : 'Saving...'}
                </div>
            `;
            form.style.opacity = '0.7';
            form.style.pointerEvents = 'none';
        } else {
            submitBtn.disabled = false;
            submitBtn.textContent = this.isEditing ? 'Update Category' : 'Save Category';
            form.style.opacity = '1';
            form.style.pointerEvents = 'auto';
        }
    }

    // Notification system
    showSuccess(message) {
        this.showNotification(message, 'success');
    }

    showError(message) {
        this.showNotification(message, 'error');
    }

    showNotification(message, type) {
        // Remove existing notifications
        document.querySelectorAll('.notification').forEach(n => n.remove());

        const notification = document.createElement('div');
        notification.className = `notification fixed top-4 right-4 z-50 px-6 py-4 rounded-lg shadow-lg max-w-sm transform transition-all duration-300 ${
                type === 'success'
                ? 'bg-green-500 text-white'
                : 'bg-red-500 text-white'
                }`;

        notification.innerHTML = `
            <div class="flex items-center">
                <i class="fas ${type === 'success' ? 'fa-check-circle' : 'fa-exclamation-circle'} mr-3 text-lg"></i>
                <span class="flex-1">${message}</span>
                <button class="ml-3 text-white hover:text-gray-200 transition" onclick="this.parentElement.parentElement.remove()">
                    <i class="fas fa-times"></i>
                </button>
            </div>
        `;

        document.body.appendChild(notification);

        // Animate in
        setTimeout(() => {
            notification.style.transform = 'translateY(0)';
        }, 10);

        // Auto-remove after 5 seconds
        setTimeout(() => {
            if (notification.parentNode) {
                notification.style.transform = 'translateX(100%)';
                setTimeout(() => notification.remove(), 300);
            }
        }, 5000);
    }

    // Confirmation modal
    createConfirmModal(title, message, actionText, actionClass, onConfirm) {
        const modal = document.createElement('div');
        modal.className = 'fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4';
        modal.innerHTML = `
            <div class="bg-white rounded-lg p-6 max-w-md w-full mx-4 transform transition-all duration-200 scale-95">
                <div class="flex items-center mb-4">
                    <i class="fas fa-exclamation-triangle text-yellow-500 text-xl mr-3"></i>
                    <h3 class="text-lg font-semibold text-gray-900">${title}</h3>
                </div>
                <p class="text-gray-600 mb-6">${message}</p>
                <div class="flex justify-end space-x-3">
                    <button class="cancel-btn px-4 py-2 text-gray-700 bg-gray-100 rounded-md hover:bg-gray-200 transition">
                        Cancel
                    </button>
                    <button class="confirm-btn px-4 py-2 text-white rounded-md transition ${actionClass}">
                        ${actionText}
                    </button>
                </div>
            </div>
        `;

        // Add event listeners
        modal.querySelector('.cancel-btn').addEventListener('click', () => {
            modal.style.opacity = '0';
            setTimeout(() => modal.remove(), 200);
        });

        modal.querySelector('.confirm-btn').addEventListener('click', () => {
            onConfirm();
            modal.style.opacity = '0';
            setTimeout(() => modal.remove(), 200);
        });

        // Close on backdrop click
        modal.addEventListener('click', (e) => {
            if (e.target === modal) {
                modal.style.opacity = '0';
                setTimeout(() => modal.remove(), 200);
            }
        });

        // Animate in
        setTimeout(() => {
            modal.style.opacity = '1';
            modal.querySelector('.bg-white').style.transform = 'scale(1)';
        }, 10);

        return modal;
    }

    // Utility functions
    escapeHtml(text) {
        if (!text)
            return '';
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }
}

// Initialize when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    // Add event delegation for dynamically created page buttons
    document.addEventListener('click', (e) => {
        if (e.target.matches('.page-btn')) {
            const page = parseInt(e.target.dataset.page);
            if (page && window.categoryManager) {
                window.categoryManager.loadCategories(page);
            }
        }
    });

    // Initialize category manager
    window.categoryManager = new CategoryManager();
});

// Export for use in other modules if needed
window.CategoryManager = CategoryManager;

//user management
// Updated JS code for User Management
let currentPage = 1;
const pageSize = 10;

// Function to load users from backend with pagination
function loadUsers(page = 1) {
    currentPage = page;
    fetch(`UserController?page=${page}&size=${pageSize}`)
        .then(response => response.json())
        .then(data => {
            if (data.status) {
                const tbody = document.getElementById('user-table-body');
                tbody.innerHTML = '';
                data.users.forEach(user => {
                    const fullName = `${user.fname} ${user.lname}`;
                    // Handle joined date
                    const joined = user.created_at ? new Date(user.created_at.time).toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' }) : 'Unknown';
                    // Random profile image
                    const randomGender = Math.random() > 0.5 ? 'men' : 'women';
                    const randomId = Math.floor(Math.random() * 99) + 1;
                    const photo = `https://randomuser.me/api/portraits/${randomGender}/${randomId}.jpg`;
                    // Status classes
                    let statusClass = 'bg-green-100 text-green-800';
                    if (user.verified_status === 'Pending') statusClass = 'bg-yellow-100 text-yellow-800';
                    else if (user.verified_status === 'Suspended') statusClass = 'bg-red-100 text-red-800';

                    const tr = `
                        <tr>
                            <td class="px-6 py-4 whitespace-nowrap">
                                <input type="checkbox" class="rounded text-indigo-600 focus:ring-indigo-500">
                            </td>
                            <td class="px-6 py-4 whitespace-nowrap">
                                <div class="flex items-center">
                                    <img class="h-10 w-10 rounded-full" src="${photo}" alt="">
                                    <div class="ml-4">
                                        <div class="text-sm font-medium text-gray-900">${fullName}</div>
                                        <div class="text-sm text-gray-500">Joined ${joined}</div>
                                    </div>
                                </div>
                            </td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">${user.email}</td>
                            <td class="px-6 py-4 whitespace-nowrap">
                                <span class="px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${statusClass}">${user.verified_status || 'Pending'}</span>
                            </td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                                <button class="text-indigo-600 hover:text-indigo-900 mr-3 edit-btn" data-id="${user.id}"><i class="fas fa-edit"></i></button>
                                <button class="text-gray-600 hover:text-gray-900 delete-btn" data-id="${user.id}"><i class="fas fa-trash-alt"></i></button>
                            </td>
                        </tr>
                    `;
                    tbody.innerHTML += tr;
                });

                // Update pagination info
                const from = (data.page - 1) * data.size + 1;
                const to = Math.min(from + data.users.length - 1, data.total);
                document.getElementById('pagination-from').textContent = from;
                document.getElementById('pagination-to').textContent = to;
                document.getElementById('pagination-total').textContent = data.total;

                // Update pagination controls
                const controls = document.getElementById('pagination-controls');
                controls.innerHTML = '';

                const prevBtn = document.createElement('button');
                prevBtn.textContent = 'Previous';
                prevBtn.className = 'px-3 py-1 bg-white border border-gray-300 rounded-md text-sm' + (data.page <= 1 ? ' opacity-50 cursor-not-allowed' : ' hover:bg-gray-50');
                if (data.page > 1) prevBtn.onclick = () => loadUsers(data.page - 1);
                controls.appendChild(prevBtn);

                const totalPages = Math.ceil(data.total / data.size);
                for (let p = 1; p <= totalPages; p++) {
                    const btn = document.createElement('button');
                    btn.textContent = p;
                    btn.className = 'px-3 py-1 rounded-md text-sm' + (p === data.page ? ' bg-indigo-600 text-white' : ' bg-white border border-gray-300 hover:bg-gray-50');
                    btn.onclick = () => loadUsers(p);
                    controls.appendChild(btn);
                }

                const nextBtn = document.createElement('button');
                nextBtn.textContent = 'Next';
                nextBtn.className = 'px-3 py-1 bg-white border border-gray-300 rounded-md text-sm' + (data.page >= totalPages ? ' opacity-50 cursor-not-allowed' : ' hover:bg-gray-50');
                if (data.page < totalPages) nextBtn.onclick = () => loadUsers(data.page + 1);
                controls.appendChild(nextBtn);

                // Attach event listeners to edit and delete buttons
                document.querySelectorAll('.edit-btn').forEach(btn => {
                    btn.addEventListener('click', handleEditUser);
                });
                document.querySelectorAll('.delete-btn').forEach(btn => {
                    btn.addEventListener('click', handleDeleteUser);
                });
            } else {
                console.error(data.message);
                alert('Failed to load users: ' + data.message);
            }
        })
        .catch(error => {
            console.error('Error fetching users:', error);
            alert('Error loading users. Please try again.');
        });
}

// Handle edit user
function handleEditUser(e) {
    const id = e.target.closest('button').dataset.id;
    fetch(`UserController?id=${id}`)
        .then(res => res.json())
        .then(data => {
            if (data.status) {
                const user = data.user;
                document.getElementById('user-id').value = user.id;
                document.getElementById('fname').value = user.fname || '';
                document.getElementById('lname').value = user.lname || '';
                document.getElementById('email').value = user.email || '';
                document.getElementById('password').value = '';
                document.getElementById('verified_status').value = user.verified_status || 'Pending';
                document.getElementById('modal-title').textContent = 'Edit User';
                document.getElementById('user-modal').classList.remove('hidden');
            } else {
                alert(data.message);
            }
        })
        .catch(error => {
            console.error('Error fetching user:', error);
            alert('Error loading user details.');
        });
}

// Handle delete user
function handleDeleteUser(e) {
    const id = e.target.closest('button').dataset.id;
    if (confirm('Are you sure you want to delete this user?')) {
        fetch(`UserController?id=${id}`, { method: 'DELETE' })
            .then(res => res.json())
            .then(data => {
                if (data.status) {
                    loadUsers(currentPage);
                } else {
                    alert(data.message);
                }
            })
            .catch(error => {
                console.error('Error deleting user:', error);
                alert('Error deleting user. Please try again.');
            });
    }
}

// Handle form submission (Add/Edit)
document.getElementById('user-form').addEventListener('submit', (e) => {
    e.preventDefault();
    const id = document.getElementById('user-id').value;
    const payload = {
        fname: document.getElementById('fname').value,
        lname: document.getElementById('lname').value,
        email: document.getElementById('email').value,
        verified_status: document.getElementById('verified_status').value
    };
    const password = document.getElementById('password').value;
    if (password) payload.password = password;
    if (id) payload.id = id;

    const method = id ? 'PUT' : 'POST';

    fetch('UserController', {
        method: method,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
    })
        .then(res => res.json())
        .then(data => {
            if (data.status) {
                document.getElementById('user-modal').classList.add('hidden');
                loadUsers(currentPage);
            } else {
                alert(data.message);
            }
        })
        .catch(error => {
            console.error('Error saving user:', error);
            alert('Error saving user. Please try again.');
        });
});

// Cancel modal
document.getElementById('cancel-modal').addEventListener('click', () => {
    document.getElementById('user-modal').classList.add('hidden');
});

// Handle Add User button
document.getElementById('add-user-btn').addEventListener('click', () => {
    document.getElementById('user-id').value = '';
    document.getElementById('fname').value = '';
    document.getElementById('lname').value = '';
    document.getElementById('email').value = '';
    document.getElementById('password').value = '';
    document.getElementById('verified_status').value = 'Pending';
    document.getElementById('modal-title').textContent = 'Add User';
    document.getElementById('user-modal').classList.remove('hidden');
});

// Load users when section is activated
document.querySelectorAll('.nav-item').forEach(item => {
    item.addEventListener('click', function (e) {
        e.preventDefault();
        // Existing code to handle navigation...
        const sectionId = this.getAttribute('data-section');
        if (sectionId === 'users') {
            loadUsers(1);
        }
    });
});

// Initial load if users section is active
if (document.getElementById('users').classList.contains('active')) {
    loadUsers(1);
}