let productService;

class ProductService {

    photos = [];
    searchQuery = "";
    sortOrder = "featured";
    featuredOnly = false;
    inStockOnly = false;


    filter = {
        cat: undefined,
        minPrice: undefined,
        maxPrice: undefined,
        subCategory: undefined,
        queryString: () => {
            let qs = "";
            if(this.filter.cat){ qs = `cat=${this.filter.cat}`; }
            if(this.filter.minPrice)
            {
                const minP = `minPrice=${this.filter.minPrice}`;
                if(qs.length>0) {   qs += `&${minP}`; }
                else { qs = minP; }
            }
            if(this.filter.maxPrice)
            {
                const maxP = `maxPrice=${this.filter.maxPrice}`;
                if(qs.length>0) {   qs += `&${maxP}`; }
                else { qs = maxP; }
            }
            if(this.filter.subCategory)
            {
                const sub = `subCategory=${this.filter.subCategory}`;
                if(qs.length>0) {   qs += `&${sub}`; }
                else { qs = sub; }
            }

            return qs.length > 0 ? `?${qs}` : "";
        }
    }

    constructor() {

        //load list of photos into memory
        axios.get("./images/products/photos.json")
            .then(response => {
                this.photos = response.data;
            });
    }

    hasPhoto(photo){
        return this.photos.filter(p => p == photo).length > 0;
    }

    addCategoryFilter(cat)
    {
        if(cat == 0) this.clearCategoryFilter();
        else this.filter.cat = cat;
    }
    addMinPriceFilter(price)
    {
        if(price == 0 || price == "") this.clearMinPriceFilter();
        else this.filter.minPrice = price;
    }
    addMaxPriceFilter(price)
    {
        if(price == 0 || price == "") this.clearMaxPriceFilter();
        else this.filter.maxPrice = price;
    }
    addSubcategoryFilter(subCategory)
    {
        if(subCategory == "") this.clearSubcategoryFilter();
        else this.filter.subCategory = subCategory;
    }

    clearCategoryFilter()
    {
        this.filter.cat = undefined;
    }
    clearMinPriceFilter()
    {
        this.filter.minPrice = undefined;
    }
    clearMaxPriceFilter()
    {
        this.filter.maxPrice = undefined;
    }
    clearSubcategoryFilter()
    {
        this.filter.subCategory = undefined;
    }

    search()
    {
        const url = `${config.baseUrl}/products${this.filter.queryString()}`;

        axios.get(url)
             .then(response => {
                 let data = {};
                 let list = response.data || [];

                 // Live client-side search by title, description, or genre/subcategory
                 const q = this.searchQuery.trim().toLowerCase();
                 if (q)
                 {
                     list = list.filter(p =>
                         (p.name && p.name.toLowerCase().includes(q)) ||
                         (p.description && p.description.toLowerCase().includes(q)) ||
                         (p.subCategory && p.subCategory.toLowerCase().includes(q))
                     );
                 }

                 if (this.featuredOnly)
                 {
                     list = list.filter(p => Boolean(p.featured));
                 }

                 if (this.inStockOnly)
                 {
                     list = list.filter(p => Number(p.stock || 0) > 0);
                 }

                 // Sort: Staff order pins Mulatu Astatke 1-3 and Tewodros Tadesse 4
                 if (this.sortOrder === "price-asc")
                 {
                     list.sort((a, b) => Number(a.price) - Number(b.price));
                 }
                 else if (this.sortOrder === "price-desc")
                 {
                     list.sort((a, b) => Number(b.price) - Number(a.price));
                 }
                 else
                 {
                     const priority = (name = "") => {
                         const n = name.toLowerCase();
                         if (n.includes("mulatu of ethiopia")) return 0;
                         if (n.includes("ethio jazz vol. 1")) return 1;
                         if (n.includes("thiopiques")) return 2;
                         if (n.includes("zimita")) return 3;
                         return 4;
                     };
                     list.sort((a, b) => priority(a.name) - priority(b.name));
                 }

                 list.forEach(product => {
                     if(!this.hasPhoto(product.imageUrl))
                     {
                         product.imageUrl = "no-image.jpg";
                     }

                     const qty = Number(product.stock || 0);
                     product.outOfStock = qty <= 0;
                     if (qty <= 0)
                     {
                         product.stockLabel = "Out of stock";
                         product.stockClass = "is-out";
                     }
                     else if (qty <= 5)
                     {
                         product.stockLabel = `Only ${qty} left`;
                         product.stockClass = "is-low";
                     }
                     else
                     {
                         product.stockLabel = `${qty} in stock`;
                         product.stockClass = "";
                     }
                 });

                 data.products = list;

                 const countEl = document.getElementById("catalog-count");
                 if (countEl)
                 {
                     countEl.innerText = `${list.length} ${list.length === 1 ? "item" : "items"}`;
                 }

                 if (list.length === 0)
                 {
                     const content = document.getElementById("content");
                     if (content)
                     {
                         content.innerHTML = `<div class="empty-catalog"><p>No records or gear match your filters.</p><button type="button" class="btn btn-outline-secondary" onclick="resetFilters()">Clear filters</button></div>`;
                     }
                     return;
                 }

                 templateBuilder.build('product', data, 'content', this.enableButtons);

             })
            .catch(error => {
                console.log(error);

                const data = {
                    error: "Searching products failed."
                };

                templateBuilder.append("error", data, "errors")
            });
    }

    enableButtons()
    {
        const buttons = [...document.querySelectorAll(".add-button")];
        const heroBtn = document.getElementById("hero-add-btn");

        if(userService.isLoggedIn())
        {
            buttons.forEach(button => {
                button.classList.remove("invisible")
            });
            if (heroBtn) heroBtn.innerText = "Add to cart \u2014 $16.99";
        }
        else
        {
            buttons.forEach(button => {
                button.classList.add("invisible")
            });
            if (heroBtn) heroBtn.innerText = "Sign in to add \u2014 $16.99";
        }
    }

}





document.addEventListener('DOMContentLoaded', () => {
    productService = new ProductService();

});
