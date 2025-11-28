package com.library.common.config;

import java.io.InputStream;
import java.util.Properties;

public class Config {
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream is = Config.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (is != null)
                PROPS.load(is);
        } catch (Exception e) {
            throw new IllegalStateException("Error cargando configuración: " + e.getMessage(), e);
        }
    }

    public static String get(String key) {
        return PROPS.getProperty(key);
    }

    public static String get(String key, String def) {
        return PROPS.getProperty(key, def);
    }

    public static int getInt(String key, int def) {
        String val = PROPS.getProperty(key);
        return val != null ? Integer.parseInt(val) : def;
    }
}