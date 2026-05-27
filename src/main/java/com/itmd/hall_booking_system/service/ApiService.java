package com.itmd.hall_booking_system.service;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ApiService {

    private static final String BASE_URL =
            "http://203.94.72.18/trainee/api";

    private final RestTemplate restTemplate =
            new RestTemplate();

    //  AUTH

    public Map signIn(String username, String password) {

        String url =
                BASE_URL + "/auth/signin";

        HttpHeaders headers =
                new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_JSON
        );

        Map<String, String> request =
                new HashMap<>();

        request.put("username", username);
        request.put("password", password);

        HttpEntity<Map<String, String>> entity =
                new HttpEntity<>(request, headers);

        ResponseEntity<Map> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.POST,
                        entity,
                        Map.class
                );

        return response.getBody();
    }

    //  HALLS

    public List getAllActiveHalls(
            String token
    ) {

        return get(
                "/production/hall/get/all/active",
                token,
                List.class
        );
    }

    public Map getHallById(
            String hallId,
            String token
    ) {

        return get(
                "/production/hall/get/one/" + hallId,
                token,
                Map.class
        );
    }

    public List searchHallByName(
            String name,
            String token
    ) {

        return get(
                "/production/hall/get/name/like/" + name,
                token,
                List.class
        );
    }

    public List searchHallByCapacity(
            int capacity,
            String token
    ) {

        return get(
                "/production/hall/get/capacity/less/equal/"
                        + capacity,
                token,
                List.class
        );
    }

    public List advancedHallSearch(
            String name,
            int capacity,
            boolean hasProjector,
            boolean hasAc,
            boolean hasWhiteboard,
            boolean status,
            String token
    ) {

        String endpoint =
                String.format(
                        "/production/hall/advanced/search/%s/%d/%b/%b/%b/%b",
                        name,
                        capacity,
                        hasProjector,
                        hasAc,
                        hasWhiteboard,
                        status
                );

        return get(
                endpoint,
                token,
                List.class
        );
    }

    public Map saveHall(
            Map<String, Object> hallData,
            String token
    ) {

        return post(
                "/production/hall/save",
                hallData,
                token,
                Map.class
        );
    }

    public Map updateHall(
            Map<String, Object> hallData,
            String token
    ) {

        return post(
                "/production/hall/update",
                hallData,
                token,
                Map.class
        );
    }

    //  BOOKINGS

    public List getAllBookings(
            String token
    ) {

        return get(
                "/production/booking/get/all/bookings",
                token,
                List.class
        );
    }

    public Map getBookingById(
            String bookingId,
            String token
    ) {

        return get(
                "/production/booking/get/one/" + bookingId,
                token,
                Map.class
        );
    }

    public Map saveBooking(
            Map<String, Object> bookingData,
            String token
    ) {

        return post(
                "/production/booking/save",
                bookingData,
                token,
                Map.class
        );
    }

    public Map updateBooking(
            Map<String, Object> bookingData,
            String token
    ) {

        return post(
                "/production/booking/update",
                bookingData,
                token,
                Map.class
        );
    }

    public Map updateBookingStatus(
            Map<String, Object> statusData,
            String token
    ) {

        return post(
                "/production/booking/update/status",
                statusData,
                token,
                Map.class
        );
    }

    //  COMMON METHODS

    private <T> T get(
            String endpoint,
            String token,
            Class<T> responseType
    ) {

        HttpEntity<Void> entity =
                new HttpEntity<>(
                        createHeaders(token)
                );

        ResponseEntity<T> response =
                restTemplate.exchange(
                        BASE_URL + endpoint,
                        HttpMethod.GET,
                        entity,
                        responseType
                );

        return response.getBody();
    }

    private <T> T post(
            String endpoint,
            Object body,
            String token,
            Class<T> responseType
    ) {

        HttpEntity<Object> entity =
                new HttpEntity<>(
                        body,
                        createHeaders(token)
                );

        ResponseEntity<T> response =
                restTemplate.postForEntity(
                        BASE_URL + endpoint,
                        entity,
                        responseType
                );

        return response.getBody();
    }

    private HttpHeaders createHeaders(
            String token
    ) {

        HttpHeaders headers =
                new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_JSON
        );

        if (token != null) {

            headers.setBearerAuth(token);
        }

        return headers;
    }
}