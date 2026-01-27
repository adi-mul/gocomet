package com.backend.gocomet.service;

import com.backend.gocomet.dto.LocationUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.domain.geo.Metrics;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service

public class DriverService {

    private final RedisTemplate<String, String> redisTemplate;
    private static final String GEO_KEY = "drivers:active";

    public DriverService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void updateLocation(LocationUpdate update) {

        redisTemplate.opsForGeo().add(GEO_KEY, new Point(update.lng(), update.lat()), update.driverId());
        redisTemplate.expire(GEO_KEY, Duration.ofMinutes(5));
    }

    public List<String> findNearbyDrivers(Double lat, Double lng) {
        Circle circle = new Circle(new Point(lng, lat), new Distance(5, Metrics.KILOMETERS));
        GeoResults<RedisGeoCommands.GeoLocation<String>> results = redisTemplate.opsForGeo().radius(GEO_KEY, circle);
        return results.getContent().stream().map(r -> r.getContent().getName()).toList();
    }

}
