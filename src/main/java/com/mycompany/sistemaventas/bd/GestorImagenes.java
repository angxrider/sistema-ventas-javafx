//Hernandez Virgen Angel Lionel
package com.mycompany.sistemaventas.bd;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 *
 * @author Hernandez Virgen Angel Lionel
 */
public class GestorImagenes {

    private static final String CARPETA_BASE = "imagenes_sistema";

    public static String copiarImagenProyecto(String rutaOrigen, String subcarpeta) {
        if (rutaOrigen == null || rutaOrigen.trim().isEmpty()) {
            return "";
        }
        File archivoOrigen = new File(rutaOrigen);
        if (!archivoOrigen.exists()) {
            return rutaOrigen;
        }
        try {
            // Si ya está dentro de imagenes_sistema, no la duplicamos
            if (rutaOrigen.replace("\\", "/").startsWith(CARPETA_BASE + "/")) {
                return rutaOrigen;
            }
            Path directorioDestino = Paths.get(CARPETA_BASE, subcarpeta);
            if (!Files.exists(directorioDestino)) {
                Files.createDirectories(directorioDestino);
            }
            String extension = "";
            String nombreOriginal = archivoOrigen.getName();
            int punto = nombreOriginal.lastIndexOf('.');
            if (punto > 0) {
                extension = nombreOriginal.substring(punto);
            }
            String nombreUnico = UUID.randomUUID().toString() + extension;
            Path archivoDestino = directorioDestino.resolve(nombreUnico);
            Files.copy(archivoOrigen.toPath(), archivoDestino, StandardCopyOption.REPLACE_EXISTING);

            return CARPETA_BASE + "/" + subcarpeta + "/" + nombreUnico;
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }

    public static void eliminarImagenFisica(String rutaRelativa) {
        if (rutaRelativa == null || rutaRelativa.trim().isEmpty()) {
            return;
        }
        try {
            File archivo = new File(rutaRelativa);
            if (archivo.exists() && archivo.isFile()) {
                archivo.delete();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
