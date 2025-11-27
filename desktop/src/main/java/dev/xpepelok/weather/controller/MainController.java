package dev.xpepelok.weather.controller;

import dev.xpepelok.weather.DesktopApp;
import dev.xpepelok.weather.client.WeatherClient;
import dev.xpepelok.weather.data.unit.UnitType;
import dev.xpepelok.weather.entity.WeatherEntity;
import dev.xpepelok.weather.data.lang.LangType;
import dev.xpepelok.weather.util.WeatherUtil;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.concurrent.CompletableFuture;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class MainController {
    private static final DateTimeFormatter TIME_FORMATTED = DateTimeFormatter.ofPattern("HH:mm, dd.MM.yyyy");
    private final WeatherClient client = new WeatherClient();

    @FXML
    TextField cityField;
    @FXML
    ChoiceBox<String> langChoice;
    @FXML
    ChoiceBox<String> unitChoice;
    @FXML
    Button fetchButton;
    @FXML
    Label tempLabel;
    @FXML
    Label descLabel;
    @FXML
    Label metaLabel;
    @FXML
    Label errorLabel;
    @FXML
    ResourceBundle resources;

    boolean applying = false;
    String initialCity = "Berlin";
    LangType initialLang = LangType.RU;
    UnitType initialUnit = UnitType.METRIC;

    public void setState(String city, LangType langType, UnitType unitType) {
        this.initialCity = city;
        this.initialLang = langType;
        this.initialUnit = unitType;

        applyState();
    }

    @FXML
    public void initialize() {
        langChoice.getItems().setAll(
                Arrays.stream(LangType.VALUES)
                        .map(LangType::getKey)
                        .toList()
        );
        unitChoice.getItems().setAll(
                Arrays.stream(UnitType.VALUES)
                        .map(UnitType::getName)
                        .toList()
        );

        langChoice.setOnAction(e -> {
            if (applying) return;
            DesktopApp.switchLocale(
                    Locale.forLanguageTag(langChoice.getValue()),
                    cityField.getText(),
                    UnitType.valueOf(unitChoice.getValue().toUpperCase())
            );
        });
        unitChoice.setOnAction(e -> {
            if (applying) return;

            this.initialUnit = UnitType.valueOf(unitChoice.getValue().toUpperCase());
        });

        applyState();
        errorLabel.setVisible(false);
    }

    @FXML
    public void onFetch() {
        String city = cityField.getText();
        if (city == null || city.isBlank()) {
            showError(resources.getString("error.emptyCity"));
            return;
        }

        errorLabel.setVisible(false);
        fetchButton.setDisable(true);
        tempLabel.setText(resources.getString("status.loading"));
        descLabel.setText("");
        metaLabel.setText("");

        LangType langType = LangType.fromLocale(Locale.forLanguageTag(langChoice.getValue()));
        UnitType unitType = UnitType.valueOf(unitChoice.getValue().toUpperCase());

        CompletableFuture.supplyAsync(() -> {
                    try {
                        return client.getByCity(city.trim(), langType, unitType);
                    } catch (IOException | InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                })
                .whenComplete((result, throwable) -> Platform.runLater(() -> {
                    fetchButton.setDisable(false);
                    if (throwable != null) {
                        showError(resources.getString("status.error"));
                        return;
                    }
                    render(result, unitType);
                }));
    }

    private void render(WeatherEntity weather, UnitType unitType) {
        String unitSuffix = WeatherUtil.getUnitSuffix(unitType);

        tempLabel.setText(String.format("%s %s", Math.round(weather.temp()), unitSuffix));
        descLabel.setText(capitalize(weather.description()));

        metaLabel.setText(getLocalizedDetails(weather, unitType, unitSuffix));

        LocalDateTime dateTime = LocalDateTime.ofInstant(Instant.ofEpochSecond(weather.timestampEpoch()), ZoneId.systemDefault());
        errorLabel.setVisible(true);
        errorLabel.setStyle("-fx-text-fill: #cbd5f5;");
        errorLabel.setText(resources.getString("details.updated") + " " + dateTime.format(TIME_FORMATTED));
    }

    private String getLocalizedDetails(WeatherEntity weather, UnitType unitType, String unituffix) {
        return resources.getString("details.feels") + " " + Math.round(weather.feelsLike()) + unituffix
                + " • " + resources.getString("details.wind") + " " + Math.round(weather.windSpeed()) + " " + WeatherUtil.getWindUnit(initialLang, unitType)
                + " • " + resources.getString("details.humidity") + " " + weather.humidity() + "%"
                + " • " + resources.getString("details.pressure") + " " + weather.pressure() + " " + WeatherUtil.getPressureUnit(initialLang);
    }

    private void showError(String message) {
        errorLabel.setVisible(true);
        errorLabel.setStyle("-fx-text-fill: #6d5353;");
        errorLabel.setText(message);
    }

    private String capitalize(String text) {
        if (text == null || text.isBlank()) return "";

        return text.substring(0, 1).toUpperCase(resources.getLocale()) + text.substring(1);
    }

    private void applyState() {
        if (cityField == null || langChoice == null || unitChoice == null) {
            throw new NullPointerException("Field of city, choice of lang or choice on unit can not be null!");
        }

        applying = true;
        cityField.setText(initialCity);
        langChoice.setValue(initialLang.getKey());
        unitChoice.setValue(initialUnit.getName());
        applying = false;
    }
}
