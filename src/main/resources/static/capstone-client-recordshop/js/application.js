
function showLoginForm()
{
    templateBuilder.build('login-form', {}, 'login');
}

function showRegisterForm()
{
    templateBuilder.build('register-form', {}, 'login');
}

function register()
{
    const username = document.getElementById("register-username").value.trim();
    const password = document.getElementById("register-password").value;
    const confirm = document.getElementById("register-confirm").value;

    if (!username || !password)
    {
        templateBuilder.append("error", { error: "Username and password are required." }, "errors");
        return;
    }
    if (password !== confirm)
    {
        templateBuilder.append("error", { error: "Passwords do not match." }, "errors");
        return;
    }

    userService.register(username, password, confirm);
    hideModalForm();
}

function hideModalForm()
{
    templateBuilder.clear('login');
}

function login()
{
    const username = document.getElementById("username").value;
    const password = document.getElementById("password").value;

    userService.login(username, password);
    hideModalForm()
}

function showImageDetailForm(product, imageUrl)
{
    const imageDetail = {
        name: product,
        imageUrl: imageUrl
    };

    templateBuilder.build('image-detail',imageDetail,'login')
}

function loadHome()
{
    templateBuilder.build('home',{},'main')

    productService.search();
    categoryService.getAllCategories(loadCategories);
}

function editProfile()
{
    profileService.loadProfile();
}

function editProfileFields()
{
    profileService.showForm();
}

function cancelProfileEdit()
{
    profileService.render(profileService.profile, false);
}

function clearProfileForm()
{
    ["firstName", "lastName", "phone", "email", "address", "city", "state", "zip"].forEach(id => {
        const el = document.getElementById(id);
        if (el) el.value = "";
    });
}

function showDeleteProfileModal()
{
    templateBuilder.build("delete-profile-modal", {}, "login");
}

function updateDeleteConfirmButton()
{
    const input = document.getElementById("delete-confirm-input");
    const btn = document.getElementById("confirm-delete-profile-btn");
    if (!input || !btn) return;

    btn.disabled = input.value.trim().toLowerCase() !== "delete";
}

function confirmDeleteProfile()
{
    const input = document.getElementById("delete-confirm-input");
    if (!input || input.value.trim().toLowerCase() !== "delete") return;

    profileService.deleteProfile();
}

function saveProfile()
{
    const firstName = document.getElementById("firstName").value;
    const lastName = document.getElementById("lastName").value;
    const phone = document.getElementById("phone").value;
    const email = document.getElementById("email").value;
    const address = document.getElementById("address").value;
    const city = document.getElementById("city").value;
    const state = document.getElementById("state").value;
    const zip = document.getElementById("zip").value;

    const profile = {
        firstName,
        lastName,
        phone,
        email,
        address,
        city,
        state,
        zip
    };

    profileService.updateProfile(profile);
}

function showCart()
{
    cartService.loadCartPage();
}

function showOrders(highlightOrderId = null)
{
    ordersService.loadOrders(highlightOrderId);
}

function clearCart()
{
    cartService.clearCart();
    cartService.loadCartPage();
}

function setCategory(control)
{
    const cat = control.value;
    productService.addCategoryFilter(cat);
    syncCategoryTabs(cat);
    productService.search();
}

function selectCategoryTab(catId)
{
    const select = document.getElementById("category-select");
    if (select) select.value = String(catId);
    productService.addCategoryFilter(catId);
    syncCategoryTabs(catId);
    productService.search();
}

function syncCategoryTabs(catId)
{
    document.querySelectorAll(".tab-btn").forEach(btn => {
        btn.classList.toggle("active", String(btn.dataset.cat) === String(catId));
    });
}

function setSearchQuery(control)
{
    productService.searchQuery = control.value || "";
    productService.search();
}

function setSortOrder(control)
{
    productService.sortOrder = control.value || "featured";
    productService.search();
}

function setSubcategory(control)
{
    productService.addSubcategoryFilter(control.value);
    productService.search();

}

function setMinPrice(control)
{
    // const slider = document.getElementById("min-price");
    const label = document.getElementById("min-price-display")
    label.innerText = control.value;

    const value = control.value != 0 ? control.value : "";
    productService.addMinPriceFilter(value)
    productService.search();

}

function setMaxPrice(control)
{
    // const slider = document.getElementById("min-price");
    const label = document.getElementById("max-price-display")
    label.innerText = control.value;

    const value = control.value != 2000 ? control.value : "";
    productService.addMaxPriceFilter(value)
    productService.search();

}

function closeError(control)
{
    setTimeout(() => {
        control.click();
    },3000);
}

function toggleHeroSpin()
{
    const disc = document.getElementById("hero-disc");
    const btn = document.getElementById("spin-toggle");
    if (!disc || !btn) return;

    const isSpinning = disc.classList.toggle("spinning");
    btn.innerText = isSpinning ? "Pause disc" : "Spin disc";
}

function addStaffPickToCart(btn)
{
    // Resolve the actual database productId for Éthiopiques Vol. 4 CD dynamically
    axios.get(`${config.baseUrl}/products?cat=2&subCategory=Jazz`)
        .then(response => {
            const items = response.data || [];
            const pick = items.find(p => p.name && p.name.toLowerCase().includes("thiopiques"));
            if (!pick)
            {
                templateBuilder.append("error", { error: "Staff pick not found in database yet." }, "errors");
                return;
            }
            cartService.addToCart(pick.productId, btn);
        })
        .catch(() => {
            templateBuilder.append("error", { error: "Could not add staff pick." }, "errors");
        });
}

function resetFilters()
{
    const cat = document.getElementById("category-select");
    const sub = document.getElementById("subcategory-select");
    const min = document.getElementById("min-price");
    const max = document.getElementById("max-price");
    const minDisplay = document.getElementById("min-price-display");
    const maxDisplay = document.getElementById("max-price-display");

    if (cat) cat.value = "0";
    if (sub) sub.value = "";
    if (min) min.value = "0";
    if (max) max.value = "2000";
    if (minDisplay) minDisplay.innerText = "0";
    if (maxDisplay) maxDisplay.innerText = "2000";

    const searchInput = document.getElementById("catalog-search");
    const sortSelect = document.getElementById("catalog-sort");
    if (searchInput) searchInput.value = "";
    if (sortSelect) sortSelect.value = "featured";

    productService.searchQuery = "";
    productService.sortOrder = "featured";
    syncCategoryTabs(0);
    productService.clearCategoryFilter();
    productService.clearSubcategoryFilter();
    productService.clearMinPriceFilter();
    productService.clearMaxPriceFilter();
    productService.search();
}

document.addEventListener('DOMContentLoaded', () => {

    loadHome();
});
