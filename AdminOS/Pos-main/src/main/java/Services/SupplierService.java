package Services;

import DTO.Supplier;
import Utils.ApiHelper;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

@Slf4j
public class SupplierService {

    private static final String BASE_URL = "http://localhost:8080/api/supplier";
    private AuthService authService = AuthService.getInstance();
    private final String jwtToken = authService.getJwtToken();

    public SupplierService() {
    }

    // --- Lấy tất cả nhà cung cấp ---
    public ArrayList<Supplier> getAllSuppliers() {
        List<Supplier> list = ApiHelper.getList(BASE_URL, Supplier[].class, jwtToken);
        return new ArrayList<>(list);
    }

    // --- Lấy 1 nhà cung cấp theo ID ---
    public Supplier getOneSupplier(long id) {
        return ApiHelper.get(BASE_URL + "/" + id, Supplier.class, jwtToken);
    }

    // --- Thêm nhà cung cấp ---
    public boolean addSupplier(String name, String phone, String email, String address, String status, int createdBy, int updatedBy) {
        Supplier supplier = new Supplier();
        supplier.setName(name);
        supplier.setPhone(phone);
        supplier.setEmail(email);
        supplier.setAddress(address);
        supplier.setStatus(true);

        return ApiHelper.post(BASE_URL, supplier, jwtToken);
    }

    // --- Cập nhật nhà cung cấp ---
    public boolean editSupplier(long id, String name, String phone, String email, String address, boolean status, int updatedBy) {
        Supplier supplier = new Supplier();
        supplier.setName(name);
        supplier.setPhone(phone);
        supplier.setEmail(email);
        supplier.setAddress(address);
        log.info("editSupplier: {}", status);
        supplier.setStatus(status);

        return ApiHelper.put(BASE_URL + "/" + id, supplier, jwtToken);
    }

    // --- Xóa nhà cung cấp ---
    public boolean deleteSupplier(long id, int userId) {
        // Có thể truyền userId vào body hoặc param, tùy backend
        return ApiHelper.delete(BASE_URL + "/" + id, jwtToken);
    }

    // --- Lấy danh sách nhà cung cấp đang hoạt động ---
    public ArrayList<Supplier> getSupplierActive() {
        List<Supplier> list = ApiHelper.getList(BASE_URL + "/active", Supplier[].class, jwtToken);
        return new ArrayList<>(list);
    }

    // --- Kiểm tra trùng SĐT / Email ---
    // (Nếu backend có endpoint riêng thì dùng, nếu không thì tạm thời check local)
    public int checkPhoneOrEmail(String phone, String email) {
        List<Supplier> suppliers = getAllSuppliers();
        long count = suppliers.stream()
                .filter(s -> (phone != null && phone.equalsIgnoreCase(s.getPhone())) ||
                        (email != null && email.equalsIgnoreCase(s.getEmail())))
                .count();
        return (int) count;
    }

    public int checkPhoneOrEmailID(long id, String phone, String email) {
        List<Supplier> suppliers = getAllSuppliers();
        long count = suppliers.stream()
                .filter(s -> s.getId() != id &&
                        ((phone != null && phone.equalsIgnoreCase(s.getPhone())) ||
                                (email != null && email.equalsIgnoreCase(s.getEmail()))))
                .count();
        return (int) count;
    }

    // --- Tổng số bản ghi (dựa theo getAll) ---
    public int getTotalRecord() {
        return getAllSuppliers().size();
    }
}
