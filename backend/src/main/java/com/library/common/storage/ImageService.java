package com.library.common.storage;

import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;

import com.library.common.exception.BadRequestException;

public class ImageService {

    private final String rootUploadDir;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    private static final String[] ALLOWED_MIME_TYPES = {
            "image/jpeg", "image/png", "image/gif", "image/webp"
    };

    public ImageService(String rootUploadDir) {
        this.rootUploadDir = rootUploadDir.endsWith("/") ? rootUploadDir : rootUploadDir + "/";
        try {
            Files.createDirectories(Paths.get(this.rootUploadDir));
        } catch (Exception e) {
            throw new RuntimeException("No se pudo iniciar el sistema de almacenamiento.", e);
        }
    }

    public String save(String base64Image, String subFolder) {
        if (base64Image == null || base64Image.isEmpty())
            return null;

        String[] parts = base64Image.split(",");
        if (parts.length != 2) {
            throw new BadRequestException("Formato de imagen inválido.");
        }

        String header = parts[0];
        String dataStr = parts[1];

        if (dataStr.length() > (MAX_FILE_SIZE * 1.37)) {
            throw new BadRequestException("La imagen excede el tamaño máximo permitido (5MB).");
        }
        String extension = getExtensionFromHeader(header);
        if (extension == null) {
            throw new BadRequestException("Formato de archivo no permitido. Use JPG, PNG, GIF o WEBP.");
        }

        try {
            byte[] data = Base64.getDecoder().decode(dataStr);

            if (data.length > MAX_FILE_SIZE) {
                throw new BadRequestException("La imagen excede el tamaño máximo permitido (5MB).");
            }

            String targetDir = rootUploadDir + subFolder + "/";
            Files.createDirectories(Paths.get(targetDir));

            String fileName = UUID.randomUUID().toString() + extension;
            Path path = Paths.get(targetDir + fileName);

            try (OutputStream stream = new FileOutputStream(path.toFile())) {
                stream.write(data);
            }

            return "/uploads/" + subFolder + "/" + fileName;

        } catch (IllegalArgumentException e) {
            throw new BadRequestException("La imagen está corrupta o mal codificada.");
        } catch (Exception e) {
            throw new RuntimeException("Error interno guardando la imagen.", e);
        }
    }

    public void delete(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank())
            return;
        try {
            if (imageUrl.contains(".."))
                return;

            String cleanPath = imageUrl.replace("/uploads/", "");
            Path path = Paths.get(rootUploadDir + cleanPath);

            Files.deleteIfExists(path);

        } catch (Exception e) {
            System.err.println("Warning: No se pudo borrar la imagen: " + imageUrl);
        }
    }

    private String getExtensionFromHeader(String header) {
        for (String mime : ALLOWED_MIME_TYPES) {
            if (header.contains(mime)) {
                return switch (mime) {
                    case "image/jpeg" -> ".jpg";
                    case "image/png" -> ".png";
                    case "image/gif" -> ".gif";
                    case "image/webp" -> ".webp";
                    default -> ".jpg";
                };
            }
        }
        return null;
    }
}