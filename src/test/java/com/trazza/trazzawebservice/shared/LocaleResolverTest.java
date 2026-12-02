package com.trazza.trazzawebservice.shared;

import com.trazza.trazzawebservice.shared.infrastructure.configuration.WebConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LocaleResolverTest {

    private final WebConfiguration configuration = new WebConfiguration(List.of("*"));

    private Locale resolve(String acceptLanguage) {
        var request = new MockHttpServletRequest();
        if (acceptLanguage != null) request.addHeader("Accept-Language", acceptLanguage);
        return configuration.localeResolver().resolveLocale(request);
    }

    @Test
    void defaultsToUnitedStatesEnglish() {
        assertEquals(Locale.forLanguageTag("en-US"), resolve(null));
    }

    @Test
    void acceptsLatinAmericanSpanish() {
        assertEquals(Locale.forLanguageTag("es-419"), resolve("es-419"));
    }

    @Test
    void stillAcceptsPlainLanguages() {
        assertEquals(Locale.forLanguageTag("es"), resolve("es"));
    }
}
