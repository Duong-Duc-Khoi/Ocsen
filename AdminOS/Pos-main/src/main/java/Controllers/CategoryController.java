package Controllers;

import DTO.Category;
import Services.CategoryService;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController() {
        this.categoryService = new CategoryService();
    }

    /** 🟢 Lấy tất cả danh mục */
    public List<Category> findAllCategory() {
        try {
            return categoryService.getAllCategories();
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Lỗi! Lấy danh mục thất bại!");
        }
    }

    /** 🟢 Lấy danh mục theo ID */
    public Category getCategory(Long idCategory) {
        return categoryService.getCategoryById(idCategory);
    }

    /** 🟢 Tạo mới danh mục */
    public void createNewCategory(String name, String desc, boolean status) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên danh mục không được để trống");
        }

        // kiểm tra tên danh mục trùng
        if (categoryService.checkNameExist(name)) {
            throw new RuntimeException("Tên danh mục đã tồn tại! Vui lòng nhập tên khác!");
        }

        try {
            Category category = new Category();
            category.setName(name);
            category.setDescription(desc);
            category.setStatus(status);

            boolean created = categoryService.createCategory(category);
            if (!created) throw new RuntimeException("Thêm danh mục mới thất bại!");
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Lỗi! Thêm danh mục mới thất bại!");
        }
    }

    /** 🟢 Cập nhật danh mục */
    public void updateCategory(Long idCategory, String name, String desc, boolean status) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên danh mục không được để trống");
        }

        if (categoryService.checkNameExist(name)) {
            throw new RuntimeException("Tên danh mục đã tồn tại! Vui lòng nhập tên khác!");
        }

        try {
            Category category = new Category();
            category.setName(name);
            category.setDescription(desc);
            category.setStatus(status);

            boolean updated = categoryService.updateCategory(idCategory, category);
            if (!updated) throw new RuntimeException("Cập nhật danh mục thất bại!");
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Lỗi! Cập nhật danh mục thất bại!");
        }
    }

    /** 🔴 Xóa danh mục (soft delete hoặc hard tùy API backend) */
    public void deleteCategory(Long idCategory) {
        try {
            boolean deleted = categoryService.deleteCategory(idCategory);
            if (!deleted) throw new RuntimeException("Xóa danh mục thất bại!");
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Lỗi! Xóa danh mục thất bại!");
        }
    }


    /** 🟢 Bộ lọc / Phân trang — backend phải hỗ trợ */
    public List<Category> getFilteredCategories(String searchText, String status, String createdBy,
                                                Timestamp fromDate, Timestamp toDate, int page, int limit) {
        try {
            // Nếu backend có API filter thì gọi, còn không thì chỉ trả về all
            return categoryService.getAllCategories();
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Lỗi! Lấy danh mục theo bộ lọc thất bại!");
        }
    }

    public List<Category> getAllCategories() {

        try {
            // Nếu backend có API filter thì gọi, còn không thì chỉ trả về all
            return categoryService.getAllCategories();
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Lỗi! Lấy danh mục thất bại!");
        }
    }

}
