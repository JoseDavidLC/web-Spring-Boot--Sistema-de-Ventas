package com.pastasluciana.mvcjavaweb.system.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class ImagenService {
    //private static final String BASE_DIRECTORY = "imagenes/";

    // Directorio base para almacenar las imágenes
    private static final String BASE_DIRECTORY = "imagenes/";

    // Método para guardar la imagen en un directorio local y devolver su nombre único
    public String guardarImagen(String subDirectory, MultipartFile imageFile) throws IOException {
        String uniqueFileName = UUID.randomUUID().toString() + "_" + imageFile.getOriginalFilename();
        Path uploadPath = Paths.get(BASE_DIRECTORY + subDirectory);

        // Crear directorio si no existe
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        Path filePath = uploadPath.resolve(uniqueFileName);
        Files.copy(imageFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);


        // return subDirectory + "/" + uniqueFileName; // Guardamos la ruta relativa en la base de datos
        return "/" + BASE_DIRECTORY + subDirectory + "/" + uniqueFileName; // Guardamos la ruta relativa en la base de datos
    }

    // Obtener la imagen como bytes (para poder servirla como respuesta a una petición)
    public byte[] obtenerImagen(String subDirectory, String imageName) throws IOException {
        Path imagePath = Paths.get(BASE_DIRECTORY, subDirectory, imageName);

        if (Files.exists(imagePath)) {
            return Files.readAllBytes(imagePath);
        } else {
            return null; // Manejar imágenes faltantes
        }
    }

    // Eliminar una imagen
    public boolean eliminarImagen(String subDirectory, String imagePath) throws IOException {
        if (imagePath == null || imagePath.isEmpty()) {
            return false; // Evitar errores si no hay imagen registrada
        }

        // Extraer solo el nombre del archivo de la ruta completa
        String imageName = Paths.get(imagePath).getFileName().toString();

        Path imageFullPath = Paths.get(BASE_DIRECTORY, subDirectory, imageName);

        if (Files.exists(imageFullPath)) {
            Files.delete(imageFullPath);
            return true;
        }
        return false;
    }

    /*
    public boolean eliminarImagen(String subDirectory, String imageName) throws IOException {
        Path imagePath = Paths.get(BASE_DIRECTORY, subDirectory, imageName);

        if (Files.exists(imagePath)) {
            Files.delete(imagePath);
            return true;
        } else {
            return false; // Manejar imágenes faltantes
        }
    }
     */
}
