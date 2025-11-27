package com.library.common.email;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.library.common.exception.ResourceNotFoundException;

public class EmailTemplateLoader {

    private static final Map<String, String> TEMPLATE_CACHE = new ConcurrentHashMap<>();

    public static String load(String templateName) {
        return TEMPLATE_CACHE.computeIfAbsent(templateName, EmailTemplateLoader::loadFromDisk);
    }

    private static String loadFromDisk(String templateName) {
        String path = "templates/" + templateName;

        try (InputStream is = EmailTemplateLoader.class.getClassLoader().getResourceAsStream(path)) {
            if (is == null) {
                throw new ResourceNotFoundException("Plantilla de correo no encontrada: " + path);
            }

            return new String(is.readAllBytes(), StandardCharsets.UTF_8);

        } catch (IOException e) {
            throw new RuntimeException("Error de I/O cargando template: " + templateName, e);
        }
    }

    public static String replace(String template, String key, String value) {
        if (value == null)
            value = "";
        return template.replace("{{" + key + "}}", value);
    }

    public static String format(String template, Map<String, String> values) {
        String result = template;
        for (Map.Entry<String, String> entry : values.entrySet()) {
            String val = entry.getValue() != null ? entry.getValue() : "";
            result = result.replace("{{" + entry.getKey() + "}}", val);
        }
        return result;
    }
}