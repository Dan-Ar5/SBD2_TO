package com.library.common.email;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class EmailTemplateLoader {

    public static String load(String templateName) {
        try {
            String path = "src/main/java/com/library/common/email/templates/" + templateName;
            return new String(Files.readAllBytes(Paths.get(path)));
        } catch (IOException e) {
            throw new RuntimeException("Error loading email template: " + templateName, e);
        }
    }

    public static String replace(String template, String placeholder, String value) {
        return template.replace("{{" + placeholder + "}}", value);
    }
}
