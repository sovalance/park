package com.amusement.park.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class DashboardController implements Initializable {

    @FXML private Label timeLabel;
    @FXML private Label dateLabel;
    @FXML private Label weatherLabel;
    @FXML private Label totalAttractionsLabel;
    @FXML private Label openAttractionsLabel;
    @FXML private Label avgWaitTimeLabel;
    @FXML private Label totalRestaurantsLabel;
    @FXML private ProgressBar parkOccupancyBar;
    @FXML private HBox statsContainer;
    @FXML private BarChart<String, Number> waitTimeChart;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;
    @FXML private VBox attractionsContainer;
    @FXML private VBox restaurantsContainer;
    @FXML private VBox ticketsContainer;
    @FXML private ImageView weatherIcon;
    @FXML private Circle loadingIndicator;
    @FXML private TabPane mainTabPane;
    @FXML private Tab dashboardTab;
    @FXML private Tab attractionsTab;
    @FXML private Tab restaurantsTab;
    @FXML private Tab ticketsTab;
    @FXML private Tab mapTab;

    private final OkHttpClient client = new OkHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupUI();
        startClock();
        startDataRefresh();
        loadDashboardData();
        setupAnimations();
    }

    private void setupUI() {
        // Настройка стилей
        String gradientStyle = "-fx-background-color: linear-gradient(to bottom right, #2c3e50, #4a6491);";
        mainTabPane.setStyle(gradientStyle);

        // Настройка иконок для вкладок
        setTabIcon(dashboardTab, "/images/dashboard.png");
        setTabIcon(attractionsTab, "/images/roller-coaster.png");
        setTabIcon(restaurantsTab, "/images/restaurant.png");
        setTabIcon(ticketsTab, "/images/ticket.png");
        setTabIcon(mapTab, "/images/map.png");

        // Настройка графиков
        setupChart();
    }

    private void setTabIcon(Tab tab, String iconPath) {
        try {
            ImageView icon = new ImageView(new Image(getClass().getResourceAsStream(iconPath)));
            icon.setFitWidth(20);
            icon.setFitHeight(20);
            tab.setGraphic(icon);
        } catch (Exception e) {
            System.out.println("Не удалось загрузить иконку: " + iconPath);
        }
    }

    private void setupChart() {
        xAxis.setLabel("Аттракционы");
        yAxis.setLabel("Время ожидания (мин)");
        waitTimeChart.setTitle("Текущее время ожидания");
        waitTimeChart.setAnimated(true);
        waitTimeChart.setLegendVisible(false);
    }

    private void startClock() {
        scheduler.scheduleAtFixedRate(() -> {
            Platform.runLater(() -> {
                timeLabel.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
                dateLabel.setText(java.time.LocalDate.now().format(
                        DateTimeFormatter.ofPattern("dd.MM.yyyy")));
            });
        }, 0, 1, TimeUnit.SECONDS);
    }

    private void startDataRefresh() {
        scheduler.scheduleAtFixedRate(() -> {
            Platform.runLater(this::loadDashboardData);
        }, 0, 30, TimeUnit.SECONDS);
    }

    private void loadDashboardData() {
        showLoading(true);

        new Thread(() -> {
            try {
                // Загружаем данные аттракционов
                List<Map<String, Object>> attractions = fetchData("/api/attractions");
                List<Map<String, Object>> restaurants = fetchData("/api/restaurants");
                List<Map<String, Object>> tickets = fetchData("/api/tickets");

                Platform.runLater(() -> {
                    updateDashboardStats(attractions, restaurants);
                    updateAttractionsList(attractions);
                    updateRestaurantsList(restaurants);
                    updateTicketsList(tickets);
                    updateWaitTimeChart(attractions);
                    showLoading(false);
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showError("Ошибка загрузки данных: " + e.getMessage());
                    showLoading(false);
                });
            }
        }).start();
    }

    private List<Map<String, Object>> fetchData(String endpoint) throws Exception {
        Request request = new Request.Builder()
                .url("http://localhost:8080" + endpoint)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException("Ошибка HTTP: " + response.code());
            }

            String json = response.body().string();
            return objectMapper.readValue(json, new TypeReference<List<Map<String, Object>>>() {});
        }
    }

    private void updateDashboardStats(List<Map<String, Object>> attractions,
                                      List<Map<String, Object>> restaurants) {
        // Обновляем статистику
        totalAttractionsLabel.setText(String.valueOf(attractions.size()));

        long openAttractions = attractions.stream()
                .filter(a -> Boolean.TRUE.equals(a.get("isActive")))
                .count();
        openAttractionsLabel.setText(String.valueOf(openAttractions));

        double avgWaitTime = attractions.stream()
                .mapToInt(a -> (Integer) a.getOrDefault("currentWaitTime", 0))
                .average()
                .orElse(0.0);
        avgWaitTimeLabel.setText(String.format("%.1f мин", avgWaitTime));

        totalRestaurantsLabel.setText(String.valueOf(restaurants.size()));

        // Расчет заполненности парка
        int totalCapacity = attractions.stream()
                .mapToInt(a -> (Integer) a.getOrDefault("capacity", 0))
                .sum();
        int estimatedVisitors = (int) (totalCapacity * 0.65); // Примерная оценка
        double occupancyRate = totalCapacity > 0 ? (double) estimatedVisitors / totalCapacity : 0;
        parkOccupancyBar.setProgress(occupancyRate);

        // Обновляем погоду (заглушка)
        updateWeather();
    }

    private void updateWeather() {
        weatherLabel.setText("+24°C, Солнечно");
        try {
            weatherIcon.setImage(new Image(getClass().getResourceAsStream("/images/sunny.png")));
        } catch (Exception e) {
            // Игнорируем ошибку загрузки иконки
        }
    }

    private void updateAttractionsList(List<Map<String, Object>> attractions) {
        attractionsContainer.getChildren().clear();

        attractions.stream()
                .limit(5)
                .forEach(attraction -> {
                    HBox card = createAttractionCard(attraction);
                    attractionsContainer.getChildren().add(card);
                });
    }

    private HBox createAttractionCard(Map<String, Object> attraction) {
        HBox card = new HBox(10);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 15; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0.5, 0, 2);");
        card.setPrefHeight(80);

        // Иконка
        ImageView icon = new ImageView();
        try {
            String type = (String) attraction.get("type");
            String iconPath = getAttractionIcon(type);
            icon.setImage(new Image(getClass().getResourceAsStream(iconPath)));
        } catch (Exception e) {
            icon.setImage(new Image(getClass().getResourceAsStream("/images/default-attraction.png")));
        }
        icon.setFitWidth(50);
        icon.setFitHeight(50);

        // Информация
        VBox info = new VBox(5);
        Label name = new Label((String) attraction.get("name"));
        name.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        HBox details = new HBox(20);
        Label waitTime = new Label("⏱️ " + attraction.get("currentWaitTime") + " мин");
        Label location = new Label("📍 " + attraction.get("location"));
        Label price = new Label("💵 " + attraction.get("price") + " ₽");

        details.getChildren().addAll(waitTime, location, price);
        info.getChildren().addAll(name, details);

        card.getChildren().addAll(icon, info);

        // Анимация при наведении
        card.setOnMouseEntered(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(200), card);
            scale.setToX(1.02);
            scale.setToY(1.02);
            scale.play();
        });

        card.setOnMouseExited(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(200), card);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.play();
        });

        return card;
    }

    private String getAttractionIcon(String type) {
        switch (type) {
            case "ROLLER_COASTER": return "/images/roller-coaster.png";
            case "WATER_RIDE": return "/images/water-ride.png";
            case "KIDS_RIDE": return "/images/kids-ride.png";
            default: return "/images/default-attraction.png";
        }
    }

    private void updateRestaurantsList(List<Map<String, Object>> restaurants) {
        restaurantsContainer.getChildren().clear();

        restaurants.stream()
                .limit(5)
                .forEach(restaurant -> {
                    VBox card = createRestaurantCard(restaurant);
                    restaurantsContainer.getChildren().add(card);
                });
    }

    private VBox createRestaurantCard(Map<String, Object> restaurant) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 15; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0.5, 0, 2);");
        card.setPrefWidth(200);

        Label name = new Label((String) restaurant.get("name"));
        name.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        Label cuisine = new Label("🍽️ " + restaurant.get("cuisineType"));
        Label price = new Label("💰 Средний чек: " + restaurant.get("averagePrice") + " ₽");
        Label rating = new Label("⭐ Рейтинг: " + restaurant.get("rating"));

        card.getChildren().addAll(name, cuisine, price, rating);

        return card;
    }

    private void updateTicketsList(List<Map<String, Object>> tickets) {
        ticketsContainer.getChildren().clear();

        tickets.stream()
                .limit(5)
                .forEach(ticket -> {
                    HBox card = createTicketCard(ticket);
                    ticketsContainer.getChildren().add(card);
                });
    }

    private HBox createTicketCard(Map<String, Object> ticket) {
        HBox card = new HBox(10);
        card.setStyle("-fx-background-color: linear-gradient(to right, #6a11cb, #2575fc); " +
                "-fx-background-radius: 10; -fx-padding: 15; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0.5, 0, 2);");

        VBox info = new VBox(5);
        Label type = new Label((String) ticket.get("type"));
        type.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: white;");

        Label price = new Label("💵 " + ticket.get("price") + " ₽");
        price.setStyle("-fx-font-size: 14; -fx-text-fill: white;");

        info.getChildren().addAll(type, price);
        card.getChildren().add(info);

        return card;
    }

    private void updateWaitTimeChart(List<Map<String, Object>> attractions) {
        waitTimeChart.getData().clear();

        XYChart.Series<String, Number> series = new XYChart.Series<>();

        attractions.stream()
                .sorted((a1, a2) -> Integer.compare(
                        (Integer) a2.getOrDefault("currentWaitTime", 0),
                        (Integer) a1.getOrDefault("currentWaitTime", 0)
                ))
                .limit(8)
                .forEach(attraction -> {
                    String name = (String) attraction.get("name");
                    if (name.length() > 10) {
                        name = name.substring(0, 10) + "...";
                    }
                    int waitTime = (Integer) attraction.getOrDefault("currentWaitTime", 0);
                    series.getData().add(new XYChart.Data<>(name, waitTime));
                });

        waitTimeChart.getData().add(series);

        // Цвета столбцов
        for (XYChart.Data<String, Number> data : series.getData()) {
            data.getNode().setStyle("-fx-bar-fill: #3498db;");
        }
    }

    private void setupAnimations() {
        // Анимация загрузки
        RotateTransition rotate = new RotateTransition(Duration.seconds(2), loadingIndicator);
        rotate.setByAngle(360);
        rotate.setCycleCount(RotateTransition.INDEFINITE);
        rotate.play();

        // Анимация появления статистики
        FadeTransition fade = new FadeTransition(Duration.seconds(1), statsContainer);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    private void showLoading(boolean show) {
        loadingIndicator.setVisible(show);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void refreshData() {
        loadDashboardData();

        // Анимация обновления
        RotateTransition rotate = new RotateTransition(Duration.seconds(0.5), loadingIndicator);
        rotate.setByAngle(360);
        rotate.play();
    }

    @FXML
    private void showAttractions() {
        mainTabPane.getSelectionModel().select(attractionsTab);
    }

    @FXML
    private void showRestaurants() {
        mainTabPane.getSelectionModel().select(restaurantsTab);
    }

    @FXML
    private void showTickets() {
        mainTabPane.getSelectionModel().select(ticketsTab);
    }

    @FXML
    private void showMap() {
        mainTabPane.getSelectionModel().select(mapTab);
    }

    @FXML
    private void exitApplication() {
        scheduler.shutdown();
        Platform.exit();
    }
}