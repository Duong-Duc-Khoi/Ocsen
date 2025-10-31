package Services;

import DTO.Category;
import Utils.ApiHelper;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CategoryService {

    private static final String BASE_URL = "http://localhost:8080/api/categories";
    private AuthService authService = AuthService.getInstance();
    private final String jwtToken = authService.getJwtToken();

    public CategoryService() {

    }

    /**
     * 🟢 Lấy danh sách tất cả danh mục
     */
    public List<Category> getAllCategories() {
        List<Category> categories = ApiHelper.getList(BASE_URL, Category[].class, jwtToken);
        return categories != null ? categories : new ArrayList<>();
    }

    /**
     * 🟢 Lấy danh mục theo ID
     */
    public Category getCategoryById(Long id) {
        return ApiHelper.get(BASE_URL + "/" + id, Category.class, jwtToken);
    }

    /**
     * 🟢 Tạo danh mục mới
     */
    public boolean createCategory(Category category) {
        return ApiHelper.post(BASE_URL, category, jwtToken);
    }

    /**
     * 🟢 Cập nhật danh mục
     */
    public boolean updateCategory(Long id, Category category) {
        String url = BASE_URL + "/" + id;
        return ApiHelper.put(url, category, jwtToken);
    }

    /**
     * 🔴 Xóa danh mục
     */
    public boolean deleteCategory(Long id) {
        String url = BASE_URL + "/" + id;
        return ApiHelper.delete(url, jwtToken);
    }

    /**
     * 🟡 Kiểm tra tên danh mục có tồn tại không (khi thêm)
     */
    public boolean checkNameExist(String name) {
        try {
            String encodedName = URLEncoder.encode(name, StandardCharsets.UTF_8.toString());
            String url = BASE_URL + "/check-name?name=" + encodedName;
            Boolean result = ApiHelper.get(url, Boolean.class, jwtToken);
            return result != null && result;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}
