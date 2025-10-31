package Services;

import DTO.ApiResponse;
import DTO.PageMetaDTO;
import DTO.PageResponse;
import DTO.Product;
import Utils.ApiHelper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.query.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;


import java.io.InputStream;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


@Slf4j
public class ProductService {
    private static final String BASE_URL = "http://localhost:8080/api/products";
    private AuthService authService = AuthService.getInstance();
    private final String jwtToken = authService.getJwtToken();

    public ProductService() {

    }

    // Lấy tất cả sản phẩm có phân trang
    public PageResponse<Product> getAllProducts(int page, int size) {
        String url = BASE_URL + "?page=" + (page - 1) + "&size=" + size;
        return ApiHelper.get(url, PageResponse.class, jwtToken);
    }

    // Lấy danh sách sản phẩm đang hoạt động
    public PageResponse<Product> getActiveProducts(int page, int size) {
        String url = BASE_URL + "/filter?page=" + (page - 1) + "&size=" + size;
        return ApiHelper.get(url, PageResponse.class, jwtToken);
    }

    // Lấy chi tiết sản phẩm theo ID
    public Product getProductById(Long id) {
        String url = BASE_URL + "/" + id;
        return ApiHelper.get(url, Product.class, jwtToken);
    }

    // Tạo mới sản phẩm
    public boolean createProduct(Product dto) {
        return ApiHelper.post(BASE_URL, dto, jwtToken);
    }

    // Cập nhật sản phẩm
    public boolean updateProduct(Long id, Product dto) {
        String url = BASE_URL + "/" + id;
        return ApiHelper.put(url, dto, jwtToken);
    }

    // Xóa mềm (chuyển vào thùng rác)
    public void deleteProduct(Long id) {
        String url = BASE_URL + "/" + id;
        ApiHelper.delete(url, jwtToken);
    }

    // Khôi phục sản phẩm
//    public Product restoreProduct(Long id) {
//        String url = BASE_URL + "/" + id + "/restore";
//        return ApiHelper.patch(url, null, Product.class, jwtToken);
//    }

    //Khôi phục nhiều sản phẩm
//    public List<Product> restoreProducts(List<Long> ids) {
//        String url = BASE_URL + "/restore";
//        Product[] result = ApiHelper.patch(url, ids, Product[].class, jwtToken);
//        return Arrays.asList(result);
//    }

    // Lọc theo danh mục
    public Page getProductsByCategory(Long categoryId, int page, int size) {
        String url = BASE_URL + "/category/" + categoryId + "?page=" + (page - 1) + "&size=" + size;
        return ApiHelper.get(url, Page.class, jwtToken);
    }

    // Lọc theo nhà cung cấp
    public Page getProductsBySupplier(Long supplierId, int page, int size) {
        String url = BASE_URL + "/supplier/" + supplierId + "?page=" + (page - 1) + "&size=" + size;
        return ApiHelper.get(url, Page.class, jwtToken);
    }

    public ApiResponse<List<Product>> filterProductsWithMeta(
            String name, BigDecimal minPrice, BigDecimal maxPrice,
            Long categoryId, int page, int size) {

        StringBuilder url = new StringBuilder(BASE_URL + "/filter?");
        if (name != null && !name.isEmpty())
            url.append("name=").append(ApiHelper.encode(name)).append("&");
        if (minPrice != null)
            url.append("minPrice=").append(minPrice).append("&");
        if (maxPrice != null)
            url.append("maxPrice=").append(maxPrice).append("&");
        if (categoryId != null)
            url.append("categoryId=").append(categoryId).append("&");
        url.append("page=").append(page-1).append("&size=").append(size);
        log.info("URL: {}", url.toString());

        try {
            HttpResponse<String> response = ApiHelper.getWithMeta(url.toString(), jwtToken);
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());

            JsonNode root = mapper.readTree(response.body());

            List<Product> products = mapper.convertValue(
                    root.get("data"),
                    new TypeReference<List<Product>>() {}
            );

            JsonNode metaNode = root.get("meta");
            PageMetaDTO meta = new PageMetaDTO();
            if (metaNode != null) {
                meta.setPage(metaNode.get("page").asInt());
                meta.setSize(metaNode.get("size").asInt());
                meta.setTotalElements(metaNode.get("totalElements").asLong());
                meta.setTotalPages(metaNode.get("totalPages").asInt());
                meta.setFirst(metaNode.get("first").asBoolean());
                meta.setLast(metaNode.get("last").asBoolean());
                meta.setNumberOfElements(metaNode.get("numberOfElements").asInt());
            }

            return new ApiResponse<>(products, meta);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ApiResponse<List<Product>> getFilteredProducts(String keyword, int page, int size) {
        try {
            // Backend Spring Data Pageable bắt đầu từ 0
            int backendPage = Math.max(page - 1, 0);

            String urlStr = BASE_URL + "/filter?page=" + backendPage + "&size=" + size;
            if (keyword != null && !keyword.isEmpty()) {
                urlStr += "&name=" + java.net.URLEncoder.encode(keyword, "UTF-8");
            }
            log.info("URL: {}", urlStr);
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            int status = conn.getResponseCode();
            InputStream is = (status >= 200 && status < 300) ? conn.getInputStream() : conn.getErrorStream();

            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            TypeReference<ApiResponse<List<Product>>> typeRef = new TypeReference<>() {};
            ApiResponse<List<Product>> response = mapper.readValue(is, typeRef);

            is.close();
            conn.disconnect();

            return response;

        } catch (Exception e) {
            e.printStackTrace();
            ApiResponse<List<Product>> errorResp = new ApiResponse<>();
            errorResp.setStatus(500);
            errorResp.setMessage("Lỗi khi gọi API");
            return errorResp;
        }
    }

    // --- Lấy totalPages từ API (tùy chọn) ---
    public int getTotalPages(String keyword, int pageSize) {
        ApiResponse<List<Product>> resp = getFilteredProducts(keyword, 1, pageSize);
        if (resp != null && resp.getMeta() != null) {
            return resp.getMeta().getTotalPages();
        }
        return 1;
    }

}
