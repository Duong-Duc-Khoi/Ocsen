package com.example.SouvenirAPI.DTO;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlogCommentDTO {
    private Long id;
    private String title;
    private String content;
    private String imageUrl;

    private Long authorId;
    private String authorName;

    private List<BlogCommentDTO> comments;
}
