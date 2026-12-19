package com.twinstech.ecom.constants;

public final class CategoryMessages {
    public static final String CREATED = "Category created";
    public static final String LIST_RETRIEVED = "Categories retrieved";
    public static final String RETRIEVED = "Category retrieved";
    public static final String UPDATED = "Category updated";
    public static final String DELETED = "Category deleted";
    public static final String IN_USE = "Category is in use by stock items";
    public static final String NOT_FOUND = "Category not found";
    public static final String DUPLICATE = "Category name or slug already exists";

    public static final String HAS_CHILDREN = "Category has subcategories";
    public static final String PARENT_NOT_FOUND = "Parent category not found";
    public static final String CYCLE = "A category cannot be its own parent or a descendant of itself";

    private CategoryMessages() {
    }
}
