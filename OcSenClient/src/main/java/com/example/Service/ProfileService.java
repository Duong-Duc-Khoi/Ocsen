package com.example.Service;

import com.example.DTO.UserProfile;
import com.example.Utils.ApiResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ProfileService {

    private final RestTemplate restTemplate;
    private static final String BASE_URL = "http://localhost:8080";
    private static final String PROFILE_API_URL = "/api/profile";

    public ProfileService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Lấy thông tin profile
     */
    public UserProfile getUserProfile(Long userId) {
        String url = BASE_URL + PROFILE_API_URL + "/" + userId;

        try {
            ResponseEntity<ApiResponse<UserProfile, Object>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<UserProfile, Object>>() {}
            );

            ApiResponse<UserProfile, Object> apiResponse = response.getBody();
            return apiResponse != null ? apiResponse.getData() : null;
        } catch (Exception e) {
            System.err.println("ERROR calling getUserProfile API: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Cập nhật profile
     */
    public UserProfile updateProfile(Long userId, UserProfile.UpdateProfileDTO updateDTO) {
        String url = BASE_URL + PROFILE_API_URL + "/" + userId;

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<UserProfile.UpdateProfileDTO> request = new HttpEntity<>(updateDTO, headers);

            ResponseEntity<ApiResponse<UserProfile, Object>> response = restTemplate.exchange(
                    url,
                    HttpMethod.PUT,
                    request,
                    new ParameterizedTypeReference<ApiResponse<UserProfile, Object>>() {}
            );

            ApiResponse<UserProfile, Object> apiResponse = response.getBody();
            return apiResponse != null ? apiResponse.getData() : null;
        } catch (Exception e) {
            System.err.println("ERROR calling updateProfile API: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Không thể cập nhật profile: " + e.getMessage());
        }
    }

    /**
     * Đổi mật khẩu
     */
    public void changePassword(Long userId, UserProfile.ChangePasswordDTO changePasswordDTO) {
        String url = BASE_URL + PROFILE_API_URL + "/" + userId + "/change-password";

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<UserProfile.ChangePasswordDTO> request = new HttpEntity<>(changePasswordDTO, headers);

            ResponseEntity<ApiResponse<Void, Object>> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    new ParameterizedTypeReference<ApiResponse<Void, Object>>() {}
            );

            if (response.getStatusCode() != HttpStatus.OK) {
                throw new RuntimeException("Đổi mật khẩu thất bại");
            }
        } catch (Exception e) {
            System.err.println("ERROR calling changePassword API: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Không thể đổi mật khẩu: " + e.getMessage());
        }
    }
}