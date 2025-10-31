package Services.ZaloPay;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.NameValuePair;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import org.apache.hc.core5.net.URIBuilder;
import org.json.JSONObject;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

public class ZaloPayHelper {
    private static final String APP_ID = "2553"; // Sandbox app_id
    private static final String KEY1 = "PcY4iZIKFCIdgZvA6ueMcMHHUbRLYjPL"; // sandbox
    private static final String KEY2 = "kLtgPl8HHhfvMuDHPwKfgfsY4Ydm9eIz"; // sandbox
    private static final String CREATE_ORDER_URL = "https://sb-openapi.zalopay.vn/v2/create";
    private static final String QUERY_ORDER_URL = "https://sb-openapi.zalopay.vn/v2/query";
    private static final ObjectMapper mapper = new ObjectMapper();

    public static String createZaloPayOrderWithId(String amountStr, String description, String appTransId) throws Exception {
        Map<String, Object> order = new HashMap<>();
        long appTime = System.currentTimeMillis();

        int amount = new BigDecimal(amountStr).intValue();

        order.put("app_id", Integer.parseInt(APP_ID));
        order.put("app_trans_id", appTransId);
        order.put("app_user", "demo_user");
        order.put("app_time", appTime);
        order.put("amount", amount);
        order.put("description", description);
        order.put("bank_code", "");
        order.put("item", "[]");
        order.put("embed_data", "{}");
        order.put("callback_url", "https://callback.com");

        String data = APP_ID + "|" + appTransId + "|demo_user|" + amount + "|" + appTime + "|{}|[]";
        String mac = hmacSha256(KEY1, data);
        order.put("mac", mac);

        System.out.println("MAC Data     : " + data);
        System.out.println("MAC Hash     : " + mac);
        System.out.println("Payload gửi  : " + mapper.writerWithDefaultPrettyPrinter().writeValueAsString(order));

        String response = sendHttpPost(CREATE_ORDER_URL, mapper.writeValueAsString(order));
        System.out.println("ZaloPay response: " + response);

        JsonNode rootNode = mapper.readTree(response);

        if (rootNode.has("order_url") && !rootNode.get("order_url").isNull()) {
            return rootNode.get("order_url").asText();
        } else {
            throw new RuntimeException("Không tạo được đơn hàng ZaloPay: " + response);
        }
    }

    public static boolean isOrderPaid(String appTransId) throws Exception {
        String data = APP_ID + "|" + appTransId + "|" + KEY1;
        String mac = hmacSha256(KEY1, data);

        List<NameValuePair> params = new ArrayList<>();
        params.add(new BasicNameValuePair("app_id", APP_ID));
        params.add(new BasicNameValuePair("app_trans_id", appTransId));
        params.add(new BasicNameValuePair("mac", mac));

        URIBuilder uri = new URIBuilder("https://sb-openapi.zalopay.vn/v2/query");

        HttpPost post = new HttpPost(uri.build());
        post.setEntity(new UrlEncodedFormEntity(params));

        try (CloseableHttpClient client = HttpClients.createDefault();
             CloseableHttpResponse res = client.execute(post);
             BufferedReader reader = new BufferedReader(new InputStreamReader(res.getEntity().getContent()))) {

            StringBuilder resultJsonStr = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                resultJsonStr.append(line);
            }

            System.out.println("Query response: " + resultJsonStr);

            JSONObject result = new JSONObject(resultJsonStr.toString());
            int returnCode = result.getInt("return_code");
            int status = result.has("data") ? result.getJSONObject("data").optInt("status", -1) : -1;

            return returnCode == 1;
        }
    }


    private static String hmacSha256(String key, String data) throws Exception {
        Mac hmac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        hmac.init(secretKey);
        byte[] bytes = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder hash = new StringBuilder();
        for (byte b : bytes) {
            hash.append(String.format("%02x", b));
        }
        return hash.toString();
    }

    private static String sendHttpPost(String urlStr, String jsonPayload) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
            os.write(input);
        }

        try (Scanner scanner = new Scanner(conn.getInputStream(), StandardCharsets.UTF_8)) {
            return scanner.useDelimiter("\\A").next();
        }
    }
}
