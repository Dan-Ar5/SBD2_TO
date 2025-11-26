package com.library.common.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;

public class ImageService {
    
    // Tipos de directorio disponibles
    public static final String BOOKS = "uploads/images/books/";
    public static final String USERS = "uploads/images/users/";
    //Agregar si es necesario igual abajo 
    private static final String[] ALLOWED_EXTENSIONS = {".jpg", ".jpeg", ".png", ".gif", ".webp"};
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    
    static {
        // Crear todos los directorios al inicializar
        createUploadDirectories();
    }
    
    private static void createUploadDirectories() {
        try {
            createDirectoryIfNotExists(BOOKS);
            createDirectoryIfNotExists(USERS);
        } catch (IOException e) {
            throw new RuntimeException("Error creating upload directories", e);
        }
    }
    
    private static void createDirectoryIfNotExists(String directory) throws IOException {
        Path uploadPath = Paths.get(directory);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
    }
    
    /**
     * Guarda una imagen desde Base64 en el directorio especificado
     */
    public static String saveImageFromBase64(String base64Data, String originalFileName, String directory, String prefix) {
        try {
            if (base64Data == null || base64Data.trim().isEmpty()) {
                return null;
            }
            
            createDirectoryIfNotExists(directory);
        
            String base64Content = base64Data;
            if (base64Data.contains(",")) {
                base64Content = base64Data.split(",")[1];
            }
            byte[] imageBytes = Base64.getDecoder().decode(base64Content);
            
            // Validar tamaño
            if (imageBytes.length > MAX_FILE_SIZE) {
                throw new RuntimeException("File size exceeds maximum allowed size of 5MB");
            }
            
            // Generar nombre único
            String fileName = generateUniqueFileName(originalFileName, prefix);
            
            Path filePath = Paths.get(directory + fileName);
            Files.write(filePath, imageBytes);
            
            // Retornar la ruta relativa
            return directory + fileName;
            
        } catch (Exception e) {
            throw new RuntimeException("Error saving image: " + e.getMessage(), e);
        }
    }
    
    /**
     * Guarda una imagen desde bytes en el directorio especificado
     */
    public static String saveImage(byte[] imageBytes, String originalFileName, String directory, String prefix) {
        try {
            // Validar tamaño
            if (imageBytes.length > MAX_FILE_SIZE) {
                throw new RuntimeException("File size exceeds maximum allowed size of 5MB");
            }
            
            // Asegurar que el directorio existe
            createDirectoryIfNotExists(directory);
            
            // Generar nombre único
            String fileName = generateUniqueFileName(originalFileName, prefix);
            
            // Crear la ruta completa del archivo
            Path filePath = Paths.get(directory + fileName);
            
            // Guardar el archivo
            Files.write(filePath, imageBytes);
            
            // Retornar la ruta relativa
            return directory + fileName;
            
        } catch (Exception e) {
            throw new RuntimeException("Error saving image: " + e.getMessage(), e);
        }
    }
    
    /**
     * Métodos de conveniencia para casos específicos
     */
    public static String saveBookImage(String base64Data, String originalFileName) {
        return saveImageFromBase64(base64Data, originalFileName, BOOKS, "book");
    }
    
    public static String saveUserImage(String base64Data, String originalFileName) {
        return saveImageFromBase64(base64Data, originalFileName, USERS, "user");
    }

    //AGREGAR MAS SI ES NECESARIO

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
    private static String generateUniqueFileName(String originalFileName, String prefix) {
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
        
        return prefix + "_" + timestamp + "_" + uuid + extension;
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
        return "/" + imagePath;
    }
}