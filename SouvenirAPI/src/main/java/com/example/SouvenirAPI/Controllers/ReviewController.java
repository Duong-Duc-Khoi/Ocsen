package com.example.SouvenirAPI.Controllers;

import com.example.SouvenirAPI.DTO.ReviewDTO;
import com.example.SouvenirAPI.Service.ReviewService;
import com.example.SouvenirAPI.Utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<List<ReviewDTO>>> getReviewsByProductId(@PathVariable Long productId) {
        List<ReviewDTO> reviews = reviewService.getReviewsByProductId(productId);
        return ApiResponse.success(reviews, HttpStatus.OK.value(), "Danh sách đánh giá sản phẩm");
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReviewDTO>> createReview(@RequestBody ReviewDTO reviewDTO) {
        try {
            ReviewDTO createdReview = reviewService.createReview(reviewDTO);
            return ApiResponse.success(createdReview, HttpStatus.CREATED.value(), "Tạo đánh giá thành công");
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage(), HttpStatus.BAD_REQUEST.value(), null);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ReviewDTO>> updateReview(@PathVariable Long id, @RequestBody ReviewDTO reviewDTO) {
        try {
            ReviewDTO updatedReview = reviewService.updateReview(id, reviewDTO);
            return ApiResponse.success(updatedReview, HttpStatus.OK.value(), "Cập nhật đánh giá thành công");
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage(), HttpStatus.NOT_FOUND.value(), null);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteReview(@PathVariable Long id) {
        try {
            reviewService.deleteReview(id);
            return ApiResponse.success(null, HttpStatus.NO_CONTENT.value(), "Xóa đánh giá thành công");
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage(), HttpStatus.NOT_FOUND.value(), null);
        }
    }

    @GetMapping("/product/{productId}/average-rating")
    public ResponseEntity<ApiResponse<Double>> getAverageRating(@PathVariable Long productId) {
        Double averageRating = reviewService.getAverageRating(productId);
        return ApiResponse.success(averageRating, HttpStatus.OK.value(), "Rating trung bình");
    }

    @GetMapping("/product/{productId}/count")
    public ResponseEntity<ApiResponse<Long>> getReviewCount(@PathVariable Long productId) {
        Long count = reviewService.getReviewCount(productId);
        return ApiResponse.success(count, HttpStatus.OK.value(), "Số lượng đánh giá");
    }
}
