package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;

import java.util.List;

/**
 * Business logic for managing product categories.
 */
@Service
public class CategoryService
{
    private final CategoryRepository categoryRepository;

    /**
     * Creates a new CategoryService.
     *
     * @param categoryRepository repository for category persistence
     */
    public CategoryService(CategoryRepository categoryRepository)
    {
        this.categoryRepository = categoryRepository;
    }

    /**
     * Returns all product categories.
     *
     * @return list of all categories
     */
    public List<Category> getAllCategories()
    {
        return categoryRepository.findAll();
    }

    /**
     * Finds a category by ID.
     *
     * @param categoryId category identifier
     * @return the matching category, or {@code null} when not found
     */
    public Category getById(int categoryId)
    {
        return categoryRepository.findById(categoryId).orElse(null);
    }

    /**
     * Inserts a new category (resets {@code categoryId} to {@code 0} so a new row is created).
     *
     * @param category category to create
     * @return the persisted category
     */
    public Category create(Category category)
    {
        category.setCategoryId(0);
        return categoryRepository.save(category);
    }

    /**
     * Updates an existing category's name and description.
     *
     * @param categoryId ID of the category to update
     * @param category updated category values
     * @return the updated category
     */
    public Category update(int categoryId, Category category)
    {
        Category existing = categoryRepository.findById(categoryId).orElseThrow();
        existing.setName(category.getName());
        existing.setDescription(category.getDescription());
        return categoryRepository.save(existing);
    }

    /**
     * Deletes a category by ID.
     *
     * @param categoryId category identifier
     */
    public void delete(int categoryId)
    {
        categoryRepository.deleteById(categoryId);
    }
}
