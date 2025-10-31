package com.example.SouvenirAPI.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BlogDTO {
    private Long id;
    private String title;
    private String content;
    private String imageUrl;

    // Thay vì cả User, chỉ lấy id
    private Long authorId;

    // Nếu cần hiển thị thêm tên tác giả
    private String authorName;

    // Nếu muốn đếm số comment
    private int commentCount;
}