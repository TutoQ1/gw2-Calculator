package org.example.demo.services.gw2;

import org.example.demo.model.Coins;
import org.example.demo.model.ItemInfo;
import org.example.demo.model.ItemPrice;
import org.example.demo.model.ItemQuote;
import org.example.demo.model.ItemSummary;
import org.example.demo.services.gw2.json.Json;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.zip.GZIPInputStream;

/**
 * HTTP implementation of the official Guild Wars 2 API.
 */
public final class HttpGw2ApiClient implements Gw2ApiClient {

    private static final String BASE_URL = "https://api.guildwars2.com/v2";
    private static final String USER_AGENT =
            "gw2-calculator/1.0 (+https://github.com/TutoQ1/gw2-Calculator)";
    private static final int BATCH_SIZE = 200;
    private static final int MAX_ATTEMPTS = 3;
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(20);

    private final HttpClient httpClient;

    public HttpGw2ApiClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    @Override
    public Optional<ItemInfo> findItem(long id) throws Gw2ApiException {
        ApiResponse response = get("/items/" + id + "?lang=en");
        if (response.isNotFound()) {
            return Optional.empty();
        }
        ensureSuccess(response);
        return Optional.of(mapItem(Json.asObject(Json.parse(response.body()))));
    }

    @Override
    public Optional<ItemPrice> findPrice(long id) throws Gw2ApiException {
        ApiResponse response = get("/commerce/prices/" + id);
        if (response.isNotFound() || response.status() == 400) {
            return Optional.empty();
        }
        ensureSuccess(response);
        return Optional.of(mapPrice(Json.asObject(Json.parse(response.body()))));
    }

    @Override
    public Optional<ItemQuote> fetchQuote(long id) throws Gw2ApiException {
        Optional<ItemInfo> item = findItem(id);
        if (item.isEmpty()) {
            return Optional.empty();
        }

        ItemPrice price = findPrice(id).orElseGet(() -> ItemPrice.none(id));
        return Optional.of(new ItemQuote(item.get(), price));
    }

    @Override
    public List<Long> fetchTradeableItemIds() throws Gw2ApiException {
        ApiResponse response = get("/commerce/prices");
        ensureSuccess(response);

        List<Object> values = Json.asArray(Json.parse(response.body()));
        List<Long> ids = new ArrayList<>(values.size());
        for (Object value : values) {
            ids.add(Json.asLong(value));
        }
        return ids;
    }

    @Override
    public List<ItemSummary> fetchItemSummaries(Collection<Long> ids) throws Gw2ApiException {
        List<Long> allIds = new ArrayList<>(ids);
        List<ItemSummary> summaries = new ArrayList<>(allIds.size());

        for (int start = 0; start < allIds.size(); start += BATCH_SIZE) {
            int end = Math.min(start + BATCH_SIZE, allIds.size());
            StringJoiner joiner = new StringJoiner(",");
            for (long id : allIds.subList(start, end)) {
                joiner.add(Long.toString(id));
            }

            ApiResponse response = get("/items?ids=" + joiner + "&lang=en");
            if (response.isNotFound()) {
                continue;
            }
            ensureSuccess(response);

            for (Object value : Json.asArray(Json.parse(response.body()))) {
                if (value != null) {
                    summaries.add(mapSummary(Json.asObject(value)));
                }
            }
        }

        return summaries;
    }

    private ApiResponse get(String path) throws Gw2ApiException {
        Gw2ApiException lastFailure = null;

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                        .timeout(REQUEST_TIMEOUT)
                        .header("User-Agent", USER_AGENT)
                        .header("Accept", "application/json")
                        .header("Accept-Encoding", "gzip")
                        .GET()
                        .build();

                HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
                int status = response.statusCode();

                if (status == 429 || status >= 500) {
                    lastFailure = new Gw2ApiException(
                            "The Guild Wars 2 API is busy (HTTP " + status + "). Please try again.",
                            status);
                    if (attempt < MAX_ATTEMPTS) {
                        sleep(400L * attempt);
                        continue;
                    }
                    throw lastFailure;
                }

                String body = decodeBody(response);
                return new ApiResponse(status, body);
            } catch (IOException exception) {
                lastFailure = new Gw2ApiException(
                        "Could not reach the Guild Wars 2 API. Check your internet connection.",
                        exception);
                if (attempt < MAX_ATTEMPTS) {
                    sleep(400L * attempt);
                    continue;
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new Gw2ApiException("The request was interrupted.", exception);
            }
        }

        throw lastFailure;
    }

    private static String decodeBody(HttpResponse<byte[]> response) throws IOException {
        byte[] body = response.body();
        String contentEncoding = response.headers()
                .firstValue("Content-Encoding")
                .orElse("");

        if (contentEncoding.toLowerCase().contains("gzip")) {
            try (GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(body))) {
                body = gzip.readAllBytes();
            }
        }

        return new String(body, StandardCharsets.UTF_8);
    }

    private static void ensureSuccess(ApiResponse response) throws Gw2ApiException {
        if (response.status() >= 200 && response.status() < 300) {
            return;
        }

        String detail = response.body() == null ? "" : response.body().strip();
        if (detail.length() > 200) {
            detail = detail.substring(0, 200) + "...";
        }
        String message = "The Guild Wars 2 API returned HTTP " + response.status();
        if (!detail.isEmpty()) {
            message += ": " + detail;
        }
        throw new Gw2ApiException(message, response.status());
    }

    private static void sleep(long millis) throws Gw2ApiException {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new Gw2ApiException("The request was interrupted.", exception);
        }
    }

    private static ItemInfo mapItem(Map<String, Object> object) {
        long id = Json.longValue(object, "id");
        String name = Json.string(object, "name");
        String type = Json.stringOr(object, "type", "");
        String rarity = Json.stringOr(object, "rarity", "");
        int level = (int) Json.longOr(object, "level", 0);
        long vendorValue = Json.longOr(object, "vendor_value", 0);
        String iconUrl = Json.stringOr(object, "icon", null);

        return new ItemInfo(id, name, type, rarity, level, Coins.ofTotal(vendorValue), iconUrl);
    }

    private static ItemSummary mapSummary(Map<String, Object> object) {
        long id = Json.longValue(object, "id");
        String name = Json.stringOr(object, "name", "Item #" + id);
        String type = Json.stringOr(object, "type", "");
        String rarity = Json.stringOr(object, "rarity", "");
        long vendorValue = Json.longOr(object, "vendor_value", 0);

        return new ItemSummary(id, name, type, rarity, Coins.ofTotal(vendorValue));
    }

    private static ItemPrice mapPrice(Map<String, Object> object) {
        long id = Json.longValue(object, "id");
        boolean whitelisted = Json.boolOr(object, "whitelisted", false);

        Map<String, Object> buys = object.get("buys") instanceof Map<?, ?>
                ? Json.asObject(object.get("buys"))
                : Map.of();
        Map<String, Object> sells = object.get("sells") instanceof Map<?, ?>
                ? Json.asObject(object.get("sells"))
                : Map.of();

        long buyUnit = Json.longOr(buys, "unit_price", 0);
        long buyQuantity = Json.longOr(buys, "quantity", 0);
        long sellUnit = Json.longOr(sells, "unit_price", 0);
        long sellQuantity = Json.longOr(sells, "quantity", 0);

        return new ItemPrice(
                id,
                Coins.ofTotal(buyUnit),
                buyQuantity,
                Coins.ofTotal(sellUnit),
                sellQuantity,
                whitelisted);
    }

    private record ApiResponse(int status, String body) {

        private boolean isNotFound() {
            return status == 404;
        }
    }
}
