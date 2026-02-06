package com.movie.recommend.controller;

import com.movie.recommend.dto.CommonResponse;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Values;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/recommendations")
public class RecommendController {
    private final Driver driver;

    public RecommendController(Driver driver) {
        this.driver = driver;
    }

    @GetMapping
    public CommonResponse<List<Map<String, Object>>> recommend(@RequestParam Long userId) {
        String cypher = "MATCH (u:User {userId: $userId})-[:LIKED|RATED]->(m:Movie)-[:SIMILAR]->(rec:Movie) " +
                "WHERE NOT (u)-[:LIKED|RATED]->(rec) " +
                "RETURN rec.movieId AS movieId, rec.title AS title, count(*) AS score ORDER BY score DESC LIMIT 20";
        List<Map<String, Object>> result = new ArrayList<>();
        try (var session = driver.session()) {
            var records = session.run(cypher, Values.parameters("userId", userId)).list();
            for (var record : records) {
                result.add(Map.of(
                        "movieId", record.get("movieId").asLong(),
                        "title", record.get("title").asString(""),
                        "score", record.get("score").asInt(0)
                ));
            }
        }
        return CommonResponse.ok(result);
    }

    @PostMapping("/events")
    public CommonResponse<String> ingest(@RequestBody Map<String, Object> body) {
        long userId = Long.parseLong(String.valueOf(body.get("userId")));
        long movieId = Long.parseLong(String.valueOf(body.get("movieId")));
        String title = String.valueOf(body.getOrDefault("title", ""));
        String action = String.valueOf(body.getOrDefault("action", "LIKED"));
        String query = "MERGE (u:User {userId:$userId}) MERGE (m:Movie {movieId:$movieId}) " +
                "SET m.title=$title MERGE (u)-[r:" + action + "]->(m) RETURN r";
        try (var session = driver.session()) {
            session.run(query, Values.parameters("userId", userId, "movieId", movieId, "title", title));
        }
        return CommonResponse.ok("synced");
    }
}
