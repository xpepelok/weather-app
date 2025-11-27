package dev.xpepelok.weather.data.lang;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum LangType {
    RU("ru", "Русский", true),
    EN("en", "English", false),
    UA("ua", "Українська", true);

    String key;
    String name;
    boolean isCyrillic;
    private static final Map<String, LangType> LOOKUP = new HashMap<>();
    public static final LangType[] VALUES = values();

    static {
        for (LangType type : VALUES) {
            LOOKUP.put(type.getKey(), type);
        }
    }

    public static LangType fromLocale(Locale locale) {
        return LOOKUP.getOrDefault(locale.getLanguage(), EN);
    }
}
