package dev.xpepelok.weather.util;

import dev.xpepelok.weather.data.lang.LangType;
import dev.xpepelok.weather.data.unit.UnitType;
import lombok.experimental.UtilityClass;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.StringJoiner;

@UtilityClass
public final class WeatherUtil {

    public static String getUnitSuffix(UnitType unitType) {
        return switch (unitType) {
            case IMPERIAL -> "°F";
            case STANDARD -> "K";
            default -> "°C";
        };
    }

    public static String getWindUnit(LangType currentLang, UnitType unitType) {
        boolean isCurrentLangCyrillic = currentLang.isCyrillic();

        return unitType == UnitType.IMPERIAL ?
                (isCurrentLangCyrillic ?  "миль/ч" : "mph") :
                (isCurrentLangCyrillic ? "м/с" : "m/s");
    }

    public static String getPressureUnit(LangType currentLang) {
        return currentLang.isCyrillic() ? "гПа" : "hPa";
    }

    public static String buildRequestUrl(String apiUrl, Map<String, String> params) {
        StringJoiner joiner = new StringJoiner("&");
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getValue() == null || entry.getValue().isBlank()) continue;
            joiner.add(encode(entry.getKey()) + "=" + encode(entry.getValue()));
        }
        String query = joiner.toString();
        String normalizedBase = apiUrl.endsWith("/") ? apiUrl.substring(0, apiUrl.length() - 1) : apiUrl;
        return normalizedBase + "/current" + (query.isEmpty() ? "" : "?" + query);
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
