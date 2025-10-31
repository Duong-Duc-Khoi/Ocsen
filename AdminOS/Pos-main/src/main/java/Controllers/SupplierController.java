package Controllers;

import DTO.Supplier;
import Services.SupplierService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

public class SupplierController {
    private final SupplierService supplierService;

    public SupplierController() {
        supplierService = new SupplierService();
    }

    /**
     * Lấy toàn bộ danh sách nhà cung cấp
     */
    public ArrayList<Supplier> findAllSupplier() throws SQLException {
        return supplierService.getAllSuppliers();
    }

    /**
     * Lấy thông tin 1 nhà cung cấp theo ID
     */
    public Supplier getOneSupplier(long id) throws SQLException {
        return supplierService.getOneSupplier(id);
    }

    /**
     * Thêm nhà cung cấp mới
     */
    public void addSupplier(String name, String phone, String email, String address, String status, int userId) throws SQLException {
        // Kiểm tra dữ liệu
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên nhà cung cấp không được để trống!");
        }
        if ((phone == null || phone.trim().isEmpty()) && (email == null || email.trim().isEmpty())) {
            throw new IllegalArgumentException("Phải nhập ít nhất 1 thông tin liên hệ (SĐT hoặc Email)!");
        }
        if (phone != null && !phone.trim().isEmpty() && !phone.matches("[0-9 ]+")) {
            throw new IllegalArgumentException("Số điện thoại chỉ được chứa số!");
        }
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Chưa chọn trạng thái!");
        }

        // Kiểm tra định dạng email
        if (email != null && !email.trim().isEmpty()) {
            String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
            if (!email.matches(emailRegex)) {
                throw new IllegalArgumentException("Email không hợp lệ!");
            }
        }

        // Kiểm tra trùng email / SĐT
        if (supplierService.checkPhoneOrEmail(phone, email) > 0) {
            throw new SQLException("SĐT hoặc Email đã tồn tại!");
        }

        supplierService.addSupplier(name, phone, email, address, status, userId, userId);
    }

    /**
     * Cập nhật thông tin nhà cung cấp
     */
    public void editSupplier(long id, String name, String phone, String email, String address, boolean status, int userId) throws IOException {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên nhà cung cấp không được để trống!");
        }
        if ((phone == null || phone.trim().isEmpty()) && (email == null || email.trim().isEmpty())) {
            throw new IllegalArgumentException("Phải nhập ít nhất 1 thông tin liên hệ (SĐT hoặc Email)!");
        }
        if (phone != null && !phone.trim().isEmpty() && !phone.matches("[0-9 ]+")) {
            throw new IllegalArgumentException("Số điện thoại chỉ được chứa số!");
        }

        if (email != null && !email.trim().isEmpty()) {
            String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
            if (!email.matches(emailRegex)) {
                throw new IllegalArgumentException("Email không hợp lệ!");
            }
        }

        if (supplierService.checkPhoneOrEmailID(id, phone, email) > 1) {
            throw new IOException("SĐT hoặc Email đã tồn tại!");
        }

        supplierService.editSupplier(id, name, phone, email, address, status, userId);
    }

    /**
     * Xóa nhà cung cấp
     */
    public void deleteSupplier(long id, int userId) throws SQLException {
        supplierService.deleteSupplier(id, userId);
    }

    /**
     * Lấy các nhà cung cấp đang hoạt động (status = active)
     */
    public ArrayList<Supplier> getSupplierActive() throws SQLException {
        return supplierService.getSupplierActive();
    }
}
