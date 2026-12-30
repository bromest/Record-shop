package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Business logic for searching and managing store products.
 */
@Service
public class ProductService
{
    private final ProductRepository productRepository;

    /**
     * Creates a new ProductService.
     *
     * @param productRepository repository for product persistence
     */
    public ProductService(ProductRepository productRepository)
    {
        this.productRepository = productRepository;
    }

    /**
     * Searches products matching all supplied optional filters (both featured and non-featured).
     *
     * @param categoryId optional category ID filter
     * @param minPrice optional minimum price (inclusive)
     * @param maxPrice optional maximum price (inclusive)
     * @param subCategory optional case-insensitive subcategory/genre filter
     * @return list of matching products
     */
    // Bug 1 fix: returns all matching products (both featured and non-featured)
    public List<Product> search(Integer categoryId, BigDecimal minPrice, BigDecimal maxPrice, String subCategory)
    {
        List<Product> products = categoryId != null
                ? productRepository.findByCategoryId(categoryId)
                : productRepository.findAll();

        return products.stream()
                       .filter(p -> minPrice == null || p.getPrice().compareTo(minPrice) >= 0)
                       .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
                       .filter(p -> subCategory == null || subCategory.equalsIgnoreCase(p.getSubCategory()))
                       .toList();
    }

    /**
     * Lists all products in a given category.
     *
     * @param categoryId category identifier
     * @return products belonging to the category
     */
    public List<Product> listByCategoryId(int categoryId)
    {
        return productRepository.findByCategoryId(categoryId);
    }

    /**
     * Finds a product by ID.
     *
     * @param productId product identifier
     * @return the matching product, or {@code null} when not found
     */
    public Product getById(int productId)
    {
        return productRepository.findById(productId).orElse(null);
    }

    /**
     * Creates a new product (resets {@code productId} to {@code 0} so a new row is inserted).
     *
     * @param product product to save
     * @return the persisted product
     */
    public Product create(Product product)
    {
        product.setProductId(0);
        return productRepository.save(product);
    }

    /**
     * Updates all editable fields of an existing product, including stock count.
     *
     * @param productId ID of the product to update
     * @param product updated product values
     * @return the saved product
     */
    public Product update(int productId, Product product)
    {
        Product existing = productRepository.findById(productId).orElseThrow();
        existing.setName(product.getName());
        existing.setPrice(product.getPrice());
        existing.setCategoryId(product.getCategoryId());
        existing.setDescription(product.getDescription());
        existing.setSubCategory(product.getSubCategory());
        existing.setStock(product.getStock()); // Bug 2 fix: persist updated stock count
        existing.setFeatured(product.isFeatured());
        existing.setImageUrl(product.getImageUrl());
        return productRepository.save(existing);
    }

    /**
     * Deletes a product by ID.
     *
     * @param productId product identifier
     */
    public void delete(int productId)
    {
        productRepository.deleteById(productId);
    }
}
