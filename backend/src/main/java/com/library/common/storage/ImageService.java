package com.library.common.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;

public class ImageService {
    
    private static final String UPLOAD_DIR = "uploads/images/books/";
    private static final String[] ALLOWED_EXTENSIONS = {".jpg", ".jpeg", ".png", ".gif", ".webp"};
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    
    static {
        // Crear directorio si no existe
        createUploadDirectory();
    }
    
    private static void createUploadDirectory() {
        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error creating upload directory", e);
        }
    }
    
    /**
     * Guarda una imagen desde Base64 y retorna la ruta relativa del archivo
     */
    public static String saveImageFromBase64(String base64Data, String originalFileName) {
        try {
            // Validar que el base64 no esté vacío
            if (base64Data == null || base64Data.trim().isEmpty()) {
                return null;
            }
            
            // Remover el prefijo data:image/...;base64, si existe
            String base64Content = base64Data;
            if (base64Data.contains(",")) {
                base64Content = base64Data.split(",")[1];
            }
            
            // Decodificar Base64
            byte[] imageBytes = Base64.getDecoder().decode(base64Content);
            
            // Validar tamaño
            if (imageBytes.length > MAX_FILE_SIZE) {
                throw new RuntimeException("File size exceeds maximum allowed size of 5MB");
            }
            
            // Generar nombre único
            String fileName = generateUniqueFileName(originalFileName);
            
            // Crear la ruta completa del archivo
            Path filePath = Paths.get(UPLOAD_DIR + fileName);
            
            // Guardar el archivo
            Files.write(filePath, imageBytes);
            
            // Retornar la ruta relativa
            return UPLOAD_DIR + fileName;
            
        } catch (Exception e) {
            throw new RuntimeException("Error saving image: " + e.getMessage(), e);
        }
    }
    
    /**
     * Guarda una imagen desde bytes y retorna la ruta relativa del archivo
     */
    public static String saveImage(byte[] imageBytes, String originalFileName) {
        try {
            // Validar tamaño
            if (imageBytes.length > MAX_FILE_SIZE) {
                throw new RuntimeException("File size exceeds maximum allowed size of 5MB");
            }
            
            // Generar nombre único
            String fileName = generateUniqueFileName(originalFileName);
            
            // Crear la ruta completa del archivo
            Path filePath = Paths.get(UPLOAD_DIR + fileName);
            
            // Guardar el archivo
            Files.write(filePath, imageBytes);
            
            // Retornar la ruta relativa
            return UPLOAD_DIR + fileName;
            
        } catch (Exception e) {
            throw new RuntimeException("Error saving image: " + e.getMessage(), e);
        }
    }
    
    /**
     * Elimina una imagen del sistema de archivos
     */
    public static void deleteImage(String imagePath) {
        try {
            if (imagePath != null && !imagePath.trim().isEmpty()) {
                Path filePath = Paths.get(imagePath);
                if (Files.exists(filePath)) {
                    Files.delete(filePath);
                }
            }
        } catch (IOException e) {
            // Log error pero no lanzar excepción para no interrumpir otras operaciones
            System.err.println("Warning: Could not delete image file: " + imagePath + " - " + e.getMessage());
        }
    }
    
    /**
     * Verifica si un archivo tiene una extensión válida
     */
    private static boolean isValidImageExtension(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return false;
        }
        
        String lowerFileName = fileName.toLowerCase();
        for (String extension : ALLOWED_EXTENSIONS) {
            if (lowerFileName.endsWith(extension)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Genera un nombre único para el archivo
     */
    private static String generateUniqueFileName(String originalFileName) {
        // Obtener la extensión del archivo original
        String extension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf(".")).toLowerCase();
        } else {
            extension = ".jpg"; // extensión por defecto
        }
        
        // Validar extensión
        if (!isValidImageExtension("file" + extension)) {
            extension = ".jpg"; // usar .jpg como fallback
        }
        
        // Generar nombre único con timestamp y UUID
        String timestamp = String.valueOf(System.currentTimeMillis());
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        
        return "book_" + timestamp + "_" + uuid + extension;
    }
    
    /**
     * Verifica si un archivo existe
     */
    public static boolean imageExists(String imagePath) {
        if (imagePath == null || imagePath.trim().isEmpty()) {
            return false;
        }
        return Files.exists(Paths.get(imagePath));
    }
    
    /**
     * Obtiene la URL completa de la imagen para servir desde HTTP
     */
    public static String getImageUrl(String imagePath) {
        if (imagePath == null || imagePath.trim().isEmpty()) {
            return null;
        }
        // Aquí puedes configurar tu dominio base
        // Por ejemplo: "http://localhost:8080/" + imagePath
        return "/" + imagePath;
    }
}