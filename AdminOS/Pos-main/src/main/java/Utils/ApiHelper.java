package Utils;

import DTO.ApiResponse;
import DTO.PageMetaDTO;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.List;

public class ApiHelper {
    private static final HttpClient client = HttpClient.newHttpClient();
    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);


    public static <T> T get(String url, Class<T> responseType, String token) {
        try {
            HttpGet request = new HttpGet(url);
            request.addHeader("Authorization", "Bearer " + token);
            request.addHeader("Content-Type", "application/json");

            try (CloseableHttpClient client = HttpClients.createDefault();
                 CloseableHttpResponse response = client.execute(request)) {

                ObjectMapper mapper = new ObjectMapper();
                mapper.registerModule(new JavaTimeModule()); // <--- thêm dòng này
                mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

                String json = EntityUtils.toString(response.getEntity());

                // Đọc response là ApiResponse
                ApiResponse<T> apiResponse = mapper.readValue(
                        json,
                        mapper.getTypeFactory().constructParametricType(ApiResponse.class, responseType)
                );

                return apiResponse.getData(); // chỉ lấy phần data
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static <T> List<T> getList(String url, Class<T[]> clazz, String jwtToken) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET();
            if (jwtToken != null) {
                builder.header("Authorization", "Bearer " + jwtToken);
            }
            HttpRequest request = builder.build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                // Giả sử server trả về ApiResponse<List<T>>
                ApiResponse<List<T>> apiResponse = mapper.readValue(
                        response.body(),
                        mapper.getTypeFactory().constructParametricType(ApiResponse.class,
                                mapper.getTypeFactory().constructCollectionType(List.class, clazz.getComponentType()))
                );
                return apiResponse.getData();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Collections.emptyList();
    }

    public static HttpResponse<String> getWithMeta(String url, String jwtToken) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET();

        if (jwtToken != null && !jwtToken.isEmpty()) {
            requestBuilder.header("Authorization", "Bearer " + jwtToken);
        }

        HttpRequest request = requestBuilder.build();

        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    public static boolean post(String url, Object body, String jwtToken) {
        try {
            String json = mapper.writeValueAsString(body);
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json));
            if (jwtToken != null) {
                builder.header("Authorization", "Bearer " + jwtToken);
            }
            HttpRequest request = builder.build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200 || response.statusCode() == 201;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean put(String url, Object body, String jwtToken) {
        try {
            String json = mapper.writeValueAsString(body);
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json));
            if (jwtToken != null && !jwtToken.isEmpty()) {
                builder.header("Authorization", "Bearer " + jwtToken);
            }
            HttpRequest request = builder.build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("PUT Request to: " + url);
            System.out.println("Status: " + response.statusCode());
            System.out.println("Response: " + response.body());

            return response.statusCode() == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    public static boolean delete(String url, String jwtToken) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .DELETE();
            if (jwtToken != null) {
                builder.header("Authorization", "Bearer " + jwtToken);
            }
            HttpRequest request = builder.build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    public static String encode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return value; // fallback nếu lỗi
        }
    }
}
