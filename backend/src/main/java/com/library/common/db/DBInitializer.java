package com.library.common.db;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DBInitializer {
    public static void initialize() {
        try {
            Connection conn = DBConnection.getConnection();
            Statement st = conn.createStatement();

            String sqlContent = Files.readString(Paths.get("src/main/resources/shema.sql"));

            String cleanedContent = sqlContent
                    .lines()
                    .filter(line -> !line.trim().isEmpty())
                    .filter(line -> !line.trim().startsWith("--"))
                    .collect(Collectors.joining(" "));

            String[] statements = cleanedContent.split(";");

            for (String statement : statements) {
                statement = statement.trim();
                if (statement.isEmpty()) {
                    continue;
                }

                try {
                    st.execute(statement);
                } catch (Exception e) {
                    String errorMsg = e.getMessage().toLowerCase();
                    if ((statement.toUpperCase().contains("CREATE DATABASE") &&
                            errorMsg.contains("database exists")) ||
                            (statement.toUpperCase().contains("DROP DATABASE") &&
                                    errorMsg.contains("database doesn't exist"))) {
                        continue;
                    }
                    if (statement.toUpperCase().contains("INSERT IGNORE")) {
                        continue;
                    }
                    throw e;
                }
            }
            st.close();
        } catch (Exception e) {
            System.err.println("Error inicializando BD: " + e.getMessage());
            e.printStackTrace();
        }
    }
}