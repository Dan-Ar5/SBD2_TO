package com.library.common.http;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class StaticFileHandler implements HttpHandler {
    
    private static final String CONTENT_TYPE_JPEG = "image/jpeg";
    private static final String CONTENT_TYPE_PNG = "image/png";
    private static final String CONTENT_TYPE_GIF = "image/gif";
    private static final String CONTENT_TYPE_WEBP = "image/webp";
    private static final String CONTENT_TYPE_DEFAULT = "application/octet-stream";
    
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        
        if (!"GET".equalsIgnoreCase(method)) {
            exchange.sendResponseHeaders(405, -1); // Method Not Allowed
            return;
        }
        
        String requestPath = exchange.getRequestURI().getPath();
        
        // Verificar que la ruta comience con /uploads/
        if (!requestPath.startsWith("/uploads/")) {
            exchange.sendResponseHeaders(404, -1);
            return;
        }
        
        // Remover el / inicial para construir la ruta del archivo
        String filePath = requestPath.substring(1); // quita el /
        Path file = Paths.get(filePath);
        
        try {
            // Verificar que el archivo existe y es accesible
            if (!Files.exists(file) || !Files.isRegularFile(file)) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            
            // Verificar que el archivo está dentro del directorio uploads (seguridad)
            Path uploadsDir = Paths.get("uploads").toAbsolutePath();
            Path absoluteFilePath = file.toAbsolutePath();
            
            if (!absoluteFilePath.startsWith(uploadsDir)) {
                exchange.sendResponseHeaders(403, -1); // Forbidden
                return;
            }
            
            // Leer el archivo
            byte[] fileBytes = Files.readAllBytes(file);
            
            // Establecer el Content-Type basado en la extensión
            String contentType = getContentType(filePath);
            exchange.getResponseHeaders().set("Content-Type", contentType);
            
            // Añadir headers de cache para imágenes
            exchange.getResponseHeaders().set("Cache-Control", "public, max-age=86400"); // 24 horas
            
            // Enviar la respuesta
            exchange.sendResponseHeaders(200, fileBytes.length);
            exchange.getResponseBody().write(fileBytes);
            exchange.getResponseBody().close();
            
        } catch (IOException e) {
            exchange.sendResponseHeaders(500, -1);
        }
    }
    
    private String getContentType(String filePath) {
        String lowerPath = filePath.toLowerCase();
        
        if (lowerPath.endsWith(".jpg") || lowerPath.endsWith(".jpeg")) {
            return CONTENT_TYPE_JPEG;
        } else if (lowerPath.endsWith(".png")) {
            return CONTENT_TYPE_PNG;
        } else if (lowerPath.endsWith(".gif")) {
            return CONTENT_TYPE_GIF;
        } else if (lowerPath.endsWith(".webp")) {
            return CONTENT_TYPE_WEBP;
        } else {
            return CONTENT_TYPE_DEFAULT;
        }
    }
}