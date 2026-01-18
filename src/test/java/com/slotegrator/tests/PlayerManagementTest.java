package com.slotegrator.tests;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.stream.Collectors;

import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

import com.slotegrator.models.LoginRequest;
import com.slotegrator.models.PlayerCreation;
import com.slotegrator.models.PlayerCreateResponse;

public class PlayerManagementTest extends BaseTest {

    private static List<String> createdPlayerEmails = new ArrayList<>();
    private static List<String> createdPlayerIDs = new ArrayList<>();

    @Test(priority=1, description="Create 12 players")
    public void testCreate12Players() {
        for (int i = 1; i <= 12; i++) {
            String email = "player" + i + "@test.com";

            PlayerCreation player = new PlayerCreation(
                "USD",
                email,
                "Player" + i,
                "pass123",
                "pass123",
                "Test",
                "player" + i
            );

            Response response = given()
                    .header("Authorization", "Bearer " + accessToken)
                    .body(player)
                    .post("/api/automationTask/create")
                    .then()
                    .statusCode(201)
                    .extract()
                    .response();

            
            createdPlayerEmails.add(email);
            createdPlayerIDs.add(response.path("_id"));
        }

        assertEquals(createdPlayerEmails.size(), 12, "Should have created 12 players");
        System.out.println("Emails: " + createdPlayerEmails);
    }

    @Test(priority=2, description="Validate creation response matches documentation")
    public void testValidatePlayerResponse() {

        PlayerCreation testPlayer = new PlayerCreation(
            "USD",
            "validation@test.com",
            "ValidationTest",
            "pass123",
            "pass123",
            "Test",
            "validationuser"
        );

        Response response = given()
                .header("Authorization", "Bearer " + accessToken)
                .body(testPlayer)
                .post("/api/automationTask/create")
                .then()
                .statusCode(201)
                .extract()
                .response();

        PlayerCreateResponse playerResponse = response.as(PlayerCreateResponse.class);

        assertNotNull(playerResponse.getId(), "Response should contain id field");
        assertNotNull(playerResponse.getUsername());
        assertNotNull(playerResponse.getEmail());
        assertNotNull(playerResponse.getName());
        assertNotNull(playerResponse.getSurname());
    }

    @Test(priority=3, description="Get one player")
    public void testGetOnePlayer() {
        
        String playerEmail = createdPlayerEmails.get(0);

        Response response = given()
                .header("Authorization", "Bearer " + accessToken)
                .body(playerEmail)
                .post("/api/automationTask/getOne")
                .then()
                .statusCode(200)
                .extract()
                .response();

        assertNotNull(response.path("id"));
        assertNotNull(response.path("username"));
        assertEquals(response.path("email"), playerEmail);
        assertNotNull(response.path("name"));
        assertNotNull(response.path("surname"));
    }

    @Test(priority=4, description="Get all players and sort them by name")
    public void testGetAllPlayersSorted() {

        Response response = given()
            .headers("Authorization", "Bearer " + accessToken)
            .get("/api/automationTask/getAll")
            .then()
            .statusCode(200)
            .extract()
            .response();

        List<Map<String, Object>> players = response.jsonPath().getList("$");

        List<Map<String, Object>> sortedPlayers = players.stream()
        .sorted((p1, p2) -> {
            String name1 = (String) p1.get("name");
            String name2 = (String) p2.get("name");
            if (name1 == null && name2 == null) return 0;
            if (name1 == null) return 1;
            if (name2 == null) return -1;
            return name1.compareTo(name2);
        })
        .collect(Collectors.toList());

        sortedPlayers.forEach(player -> 
            System.out.println("  - " + player.get("name") + " (" + player.get("email") + ")")
        );

    }

    @Test(priority=5, description="Delete all created players")
    public void testDeleteAllPlayers() {

        for (int i = 0; i <= createdPlayerIDs.size() - 1; i++ ) {

            Response response = given()
                .headers("Authorization", "Bearer " + accessToken)
                .delete("/api/automationTask/deleteOne/" + createdPlayerIDs.get(i))
                .then()
                .statusCode(200)
                .extract()
                .response();
        }
    }

    @Test(priority=6, description="Get all players empty")
    public void testGetAllPlayersEmpty() {

        Response response = given()
            .headers("Authorization", "Bearer " + accessToken)
            .get("/api/automationTask/getAll")
            .then()
            .statusCode(200)
            .extract()
            .response();

        List<?>players = response.jsonPath().getList("$");
        assertTrue(players.isEmpty(), "Player list should be empty");
    }

}