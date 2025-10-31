package com.example.SouvenirAPI.Service;

import com.example.SouvenirAPI.DTO.ReviewDTO;
import com.example.SouvenirAPI.Mapper.ReviewMapper;
import com.example.SouvenirAPI.Models.Product;
import com.example.SouvenirAPI.Models.Review;
import com.example.SouvenirAPI.Models.User;
import com.example.SouvenirAPI.Repository.ProductRepository;
import com.example.SouvenirAPI.Repository.ReviewRepository;
import com.example.SouvenirAPI.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ReviewMapper reviewMapper;

    public List<ReviewDTO> getReviewsByProductId(Long productId) {
        List<Review> reviews = reviewRepository.findByProductIdOrderByIdDesc(productId);
        return reviews.stream()
                .map(reviewMapper::toDTO)
                .collect(Collectors.toList());
    }

    public ReviewDTO createReview(ReviewDTO reviewDTO) {
        // Kiểm tra user đã review sản phẩm này chưa
        Optional<Review> existingReview = reviewRepository.findByUserIdAndProductId(
                reviewDTO.getUserId(), reviewDTO.getProductId());

        if (existingReview.isPresent()) {
            throw new RuntimeException("Bạn đã đánh giá sản phẩm này rồi");
        }

        // Tìm product và user
        Product product = productRepository.findById(reviewDTO.getProductId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

        User user = userRepository.findById(reviewDTO.getUserId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        // Tạo review mới
        Review review = new Review();
        review.setComment(reviewDTO.getComment());
        review.setRating(reviewDTO.getRating());
        review.setProduct(product);
        review.setUser(user);

        Review savedReview = reviewRepository.save(review);
        return reviewMapper.toDTO(savedReview);
    }

    public ReviewDTO updateReview(Long id, ReviewDTO reviewDTO) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá"));

        review.setComment(reviewDTO.getComment());
        review.setRating(reviewDTO.getRating());

        Review updatedReview = reviewRepository.save(review);
        return reviewMapper.toDTO(updatedReview);
    }

    public void deleteReview(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá"));

        reviewRepository.delete(review);
    }

    public Double getAverageRating(Long productId) {
        return reviewRepository.getAverageRatingByProductId(productId);
    }

    public Long getReviewCount(Long productId) {
        return reviewRepository.countByProductId(productId);
    }
}
