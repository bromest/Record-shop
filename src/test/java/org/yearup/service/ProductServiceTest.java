package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ProductService} verifying search filtering and full product updates.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest
{
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    /**
     * Verifies that searching with no filters returns both featured and non-featured products.
     */
    @Test
    void search_withNoFilters_returnsFeaturedAndNonFeaturedProducts()
    {
        // arrange: one featured product and one non-featured product
        Product featured = new Product(1, "Vinyl A", new BigDecimal("29.99"), 1, "Desc A", "LP", 10, true, "a.jpg");
        Product regular = new Product(2, "Vinyl B", new BigDecimal("19.99"), 1, "Desc B", "EP", 5, false, "b.jpg");
        when(productRepository.findAll()).thenReturn(List.of(featured, regular));

        // act
        List<Product> results = productService.search(null, null, null, null);

        // assert: Bug 1 fix ensures non-featured products are not filtered out
        assertEquals(2, results.size());
    }

    /**
     * Verifies that combined category, price range, and case-insensitive subcategory filters match correctly.
     */
    @Test
    void search_withFilters_returnsOnlyMatchingProducts()
    {
        // arrange
        Product match = new Product(1, "Turntable Pro", new BigDecimal("199.99"), 2, "Desc", "Hardware", 4, false, "t.jpg");
        Product tooCheap = new Product(2, "Needle", new BigDecimal("24.99"), 2, "Desc", "Hardware", 20, true, "n.jpg");
        Product wrongSub = new Product(3, "Speaker", new BigDecimal("249.99"), 2, "Desc", "Audio", 8, true, "s.jpg");
        when(productRepository.findByCategoryId(2)).thenReturn(List.of(match, tooCheap, wrongSub));

        // act
        List<Product> results = productService.search(2, new BigDecimal("100.00"), new BigDecimal("250.00"), "hardware");

        // assert
        assertEquals(1, results.size());
        assertEquals(1, results.get(0).getProductId());
    }

    /**
     * Verifies that updating a product persists every field, including {@code stock}.
     */
    @Test
    void update_persistsAllFieldsIncludingStock()
    {
        // arrange
        Product existing = new Product(1, "Old Name", new BigDecimal("10.00"), 1, "Old Desc", "LP", 5, false, "old.jpg");
        Product updated = new Product(1, "New Name", new BigDecimal("25.00"), 2, "New Desc", "EP", 42, true, "new.jpg");
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        // act
        Product result = productService.update(1, updated);

        // assert: Bug 2 fix ensures stock updates along with all other fields
        assertEquals("New Name", result.getName());
        assertEquals(new BigDecimal("25.00"), result.getPrice());
        assertEquals(2, result.getCategoryId());
        assertEquals("New Desc", result.getDescription());
        assertEquals("EP", result.getSubCategory());
        assertEquals(42, result.getStock());
        assertEquals(true, result.isFeatured());
        assertEquals("new.jpg", result.getImageUrl());
    }
}
