package dev.xpepelok.weather;

import dev.xpepelok.weather.controller.MainController;
import dev.xpepelok.weather.data.lang.LangType;
import dev.xpepelok.weather.data.unit.UnitType;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.net.URL;
import java.util.Locale;
import java.util.ResourceBundle;

public class DesktopApp extends Application {
    private static final String MAIN_PATH = "/fxml/main.fxml";
    private static final String APP_STYLE_PATH = "/styles/app.css";
    private static final String APP_ICON_PATH = "/icons/app-icon.png";
    private static Stage PRIMARY_STAGE;
    private static LangType CURRENT_LANG = LangType.EN;
    private static UnitType CURRENT_UNIT = UnitType.METRIC;
    private static String CURRENT_CITY = "Berlin";

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        PRIMARY_STAGE = stage;
        loadScene();
    }

    private static void loadScene() throws Exception {
        FXMLLoader loader = initializeLoader();

        Parent root = loader.load();
        MainController controller = loader.getController();
        controller.setState(CURRENT_CITY, CURRENT_LANG, CURRENT_UNIT);

        initializePrimaryStage(root);
    }

    private static void initializePrimaryStage(Parent root) {
        Scene scene = new Scene(root, 1200, 800);

        URL style = parseStyleURL();
        scene.getStylesheets().add(style.toExternalForm());

        PRIMARY_STAGE.setScene(scene);
        PRIMARY_STAGE.setTitle("Weather");
        applyAppIcon();
        PRIMARY_STAGE.show();
    }

    private static URL parseStyleURL() {
        var style = DesktopApp.class.getResource(APP_STYLE_PATH);
        if (style == null) {
            throw new NullPointerException("Unable to load style resource: " + APP_STYLE_PATH);
        }

        return style;
    }

    private static void applyAppIcon() {
        URL icon = DesktopApp.class.getResource(APP_ICON_PATH);
        if (icon == null) {
            throw new NullPointerException("Unable to load icon resource: " + APP_ICON_PATH);
        }

        PRIMARY_STAGE.getIcons().add(new Image(icon.toExternalForm()));
    }

    private static FXMLLoader initializeLoader() {
        Locale locale = Locale.forLanguageTag(CURRENT_LANG.getKey());

        FXMLLoader loader = new FXMLLoader(DesktopApp.class.getResource(MAIN_PATH));
        loader.setResources(ResourceBundle.getBundle("i18n.messages", locale));

        return loader;
    }

    public static void switchLocale(Locale locale, String city, UnitType unitType) {
        CURRENT_LANG = LangType.fromLocale(locale);
        CURRENT_CITY = city;
        CURRENT_UNIT = unitType;

        try {
            loadScene();
        } catch (Exception e) {
            throw new RuntimeException(
                    String.format("Unable to switch locale! LangType=%s, City=%s, Unit=%s", CURRENT_LANG, city, unitType),
                    e
            );
        }
    }
}
