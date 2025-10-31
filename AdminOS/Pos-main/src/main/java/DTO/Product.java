package DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Product
{
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private Integer stock;
    private String eventTag;
    private String imageUrl;

    private Long categoryId;
    private String categoryName;   // thêm tên danh mục

    private Long supplierId;
    private String supplierName;   // thêm tên nhà cung cấp

    private Boolean deleted;        // hoạt động / tạm dừng
}
