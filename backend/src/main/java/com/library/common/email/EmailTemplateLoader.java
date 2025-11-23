package com.library.common.email;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class EmailTemplateLoader {

    public static String load(String name) {
        try {
            InputStream is = EmailTemplateLoader.class
                    .getClassLoader()
                    .getResourceAsStream("templates/" + name);

            if (is == null)
                throw new RuntimeException("Template not found: " + name);

            return new String(is.readAllBytes(), StandardCharsets.UTF_8);

        } catch (Exception e) {
            throw new RuntimeException("Error loading template: " + name, e);
        }
    }

    public static String replace(String template, String placeholder, String value) {
        return template.replace("{{" + placeholder + "}}", value);
    }
}
