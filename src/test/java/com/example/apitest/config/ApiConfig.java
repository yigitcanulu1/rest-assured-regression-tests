package com.example.apitest.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Test ayarlarını config.properties dosyasından okur.
 * Her ayar komut satırından ezilebilir:
 *   mvn test -Dbase.url=https://baska-servis.com -Dmax.response.time.ms=1500
 */
public final class ApiConfig {

    private static final Properties PROPS = load();

    private ApiConfig() {
    }

    public static String baseUrl() {
        return get("base.url");
    }

    public static long maxResponseTimeMs() {
        return Long.parseLong(get("max.response.time.ms"));
    }

    private static String get(String key) {
        return System.getProperty(key, PROPS.getProperty(key));
    }

    private static Properties load() {
        Properties props = new Properties();
        try (InputStream in = ApiConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties bulunamadı");
            }
            props.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return props;
    }
}
