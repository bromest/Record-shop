package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Product;
import org.yearup.service.ProductService;

import java.math.BigDecimal;
import java.util.List;

/**
 * REST controller for searching and managing store products at {@code /products}.
 */
@RestController
@RequestMapping("products")
@CrossOrigin
public class ProductsController
{
    private final ProductService productService;

    /**
     * Creates a new ProductsController.
     *
     * @param productService service handling product operations
     */
    public ProductsController(ProductService productService)
    {
        this.productService = productService;
    }

    /**
     * Searches products using optional filter query parameters.
     *
     * @param categoryId optional category ID filter
     * @param minPrice optional minimum price filter
     * @param maxPrice optional maximum price filter
     * @param subCategory optional subcategory/genre filter
     * @return list of matching products
     */
    @GetMapping("")
    @PreAuthorize("permitAll()")
    public List<Product> search(@RequestParam(name="cat", required = false) Integer categoryId,
                                @RequestParam(name="minPrice", required = false) BigDecimal minPrice,
                                @RequestParam(name="maxPrice", required = false) BigDecimal maxPrice,
                                @RequestParam(name="subCategory", required = false) String subCategory)
    {
        return productService.search(categoryId, minPrice, maxPrice, subCategory);
    }

    /**
     * Returns a single product by ID.
     *
     * @param id product identifier
     * @return the matching product, or 404 if not found
     */
    @GetMapping("{id}")
    @PreAuthorize("permitAll()")
    public Product getById(@PathVariable int id)
    {
        Product product = productService.getById(id);

        if (product == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        return product;
    }

    /**
     * Creates a new product (admin only).
     *
     * @param product product payload to insert
     * @return 201 Created with the saved product
     */
    @PostMapping()
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Product> addProduct(@RequestBody Product product)
    {
        Product saved = productService.create(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * Updates an existing product by ID (admin only).
     *
     * @param id product identifier
     * @param product updated product data
     * @return the updated product, or 404 if not found
     */
    @PutMapping("{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Product updateProduct(@PathVariable int id, @RequestBody Product product)
    {
        if (productService.getById(id) == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        return productService.update(id, product);
    }

    /**
     * Deletes a product by ID (admin only).
     *
     * @param id product identifier
     * @return 204 No Content, or 404 if not found
     */
    @DeleteMapping("{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteProduct(@PathVariable int id)
    {
        if (productService.getById(id) == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
