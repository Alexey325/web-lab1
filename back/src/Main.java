import com.fastcgi.FCGIInterface;

import java.io.ByteArrayOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

import org.json.JSONObject;

import javax.print.DocFlavor;


public class Main {
    public static void main(String[] args) {
        try {

            System.setProperty("FCGI_PORT", "9000");
            System.out.println(("Server started: " + new java.util.Date()));

            //PrintWriter log = new PrintWriter(new FileWriter("server.log", true));
            //log.flush();

            var fcgiInterface = new FCGIInterface();

            while (fcgiInterface.FCGIaccept() >= 0) {

                long startTime = System.nanoTime();

                //log.println("=== REQUEST RECEIVED ===");
                //log.flush();

                String requestBody = readRequestBody();
                //log.println("Request body raw: " + requestBody);
                //log.flush();

                long processingMs = (System.nanoTime() - startTime) / 1_000_000;

                String responseCode = "200 OK\r\n";
                String responseMessage;
                boolean isValidate = true;

                try {
                    JSONObject json = new JSONObject(requestBody);

                    BigDecimal x = json.optBigDecimal("x", BigDecimal.ZERO);
                    BigDecimal y = json.optBigDecimal("y", BigDecimal.ZERO);
                    BigDecimal r = json.optBigDecimal("r", BigDecimal.ZERO);

                    HitChecker hitChecker = new HitChecker(x, y, r);
                    responseMessage = hitChecker.check() ? "ДА" : "НЕТ";

                    Validation validation = new Validation();
                    isValidate = validation.validate(y);

                    Set<BigDecimal> rValues = new HashSet<>();

                    for (int i = 1; i <= 5; i++) {
                        rValues.add(BigDecimal.valueOf(i));
                    }

                    if (!rValues.contains(r)) {
                        throw new IllegalArgumentException("Некорректное значение r");
                    }

                } catch (IllegalArgumentException e) {
                    responseCode = "422 Unprocessable Entity\r\n";
                    responseMessage = "Ошибка: " + e.getMessage();

                } catch (Exception e) {
                    responseCode = "400 Bad Request\r\n";
                    responseMessage = "Ошибка: неверный синтаксис или формат JSON";
                }

                String responseJson = new JSONObject()
                        .put("result", responseMessage)
                        .put("isValidate", isValidate)
                        .put("serverTime", new java.util.Date())
                        .put("processingMs", processingMs)
                        .toString();

                String response = "Status: " + responseCode +
                        "Content-Type: application/json\r\n" +
                        "Content-Length: " + responseJson.getBytes(StandardCharsets.UTF_8).length + "\r\n" +
                        "\r\n" +
                        responseJson;

                System.out.print(response);
                System.out.flush();

                //log.println("Response sent: " + responseJson);
                //log.flush();
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }

    }

    private static String readRequestBody() {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int read;
            while ((read = System.in.read(buffer)) > 0) {
                baos.write(buffer, 0, read);
            }
            return baos.toString(java.nio.charset.StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "{\"error\": \"read error\"}";
        }
    }

}
