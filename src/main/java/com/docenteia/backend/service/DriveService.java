package com.docenteia.backend.service;

import com.google.api.client.auth.oauth2.TokenResponse;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.google.api.client.auth.oauth2.BearerToken;
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;
import java.io.ByteArrayOutputStream;
import java.util.List;
import com.google.api.client.googleapis.auth.oauth2.GoogleRefreshTokenRequest;
@Service
public class DriveService {

    @Value("${google.client.id}")
    private String clientId;

    @Value("${google.client.secret}")
    private String clientSecret;

    @Value("${google.redirect.uri}")
    private String redirectUri;

    // Permiso de solo lectura sobre Drive
    private static final List<String> SCOPES =
            List.of("https://www.googleapis.com/auth/drive.readonly");

    private final GsonFactory jsonFactory = GsonFactory.getDefaultInstance();

    private GoogleAuthorizationCodeFlow buildFlow() throws Exception {
        NetHttpTransport transport = GoogleNetHttpTransport.newTrustedTransport();

        GoogleClientSecrets.Details details = new GoogleClientSecrets.Details()
                .setClientId(clientId)
                .setClientSecret(clientSecret);
        GoogleClientSecrets secrets = new GoogleClientSecrets().setWeb(details);

        return new GoogleAuthorizationCodeFlow.Builder(
                transport, jsonFactory, secrets, SCOPES)
                .setAccessType("offline")   // para obtener refresh token
                .build();
    }

    /**
     * Genera la URL a la que redirigir al usuario para que autorice el acceso.
     * @param state un identificador (ej. email del usuario) para saber quién volvió
     */
    public String generarUrlAutorizacion(String state) throws Exception {
        return buildFlow().newAuthorizationUrl()
                .setRedirectUri(redirectUri)
                .setState(state)
                .set("prompt", "consent")        // fuerza pantalla de consentimiento (asegura refresh token)
                .build();
    }

    /**
     * Intercambia el código de autorización por tokens (access + refresh).
     */
    public TokenResponse intercambiarCodigo(String codigo) throws Exception {
        return buildFlow().newTokenRequest(codigo)
                .setRedirectUri(redirectUri)
                .execute();
    }
    /**
     * Construye un cliente de Drive autenticado con el access token del usuario.
     */
    private Drive buildDrive(String accessToken) throws Exception {
        NetHttpTransport transport = GoogleNetHttpTransport.newTrustedTransport();

        Credential credential = new Credential(BearerToken.authorizationHeaderAccessMethod())
                .setAccessToken(accessToken);

        return new Drive.Builder(transport, jsonFactory, credential)
                .setApplicationName("Docente IA")
                .build();
    }

    /**
     * Lista los archivos (PDF, imágenes, docs) dentro de una carpeta de Drive.
     * Si folderId es null, lista de la raíz.
     */
    public List<File> listarArchivos(String accessToken, String folderId) throws Exception {
        Drive drive = buildDrive(accessToken);

        // Filtra por tipos relevantes y por carpeta (si se especifica)
        StringBuilder query = new StringBuilder("trashed = false");
        if (folderId != null && !folderId.isBlank()) {
            query.append(" and '").append(folderId).append("' in parents");
        }
        query.append(" and (mimeType contains 'image/' ")
                .append("or mimeType = 'application/pdf' ")
                .append("or mimeType contains 'document')");

        FileList result = drive.files().list()
                .setQ(query.toString())
                .setFields("files(id, name, mimeType, modifiedTime, size)")
                .setPageSize(100)
                .execute();

        return result.getFiles();
    }

    /**
     * Lista las CARPETAS del Drive del usuario (para que elija dónde están los ensayos).
     */
    public List<File> listarCarpetas(String accessToken) throws Exception {
        Drive drive = buildDrive(accessToken);

        FileList result = drive.files().list()
                .setQ("mimeType = 'application/vnd.google-apps.folder' and trashed = false")
                .setFields("files(id, name)")
                .setPageSize(100)
                .execute();

        return result.getFiles();
    }
    /**
     * Descarga el contenido de un archivo de Drive como bytes.
     * @param accessToken token del usuario
     * @param fileId id del archivo en Drive
     */
    public byte[] descargarArchivo(String accessToken, String fileId) throws Exception {
        Drive drive = buildDrive(accessToken);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        drive.files().get(fileId).executeMediaAndDownloadTo(output);
        return output.toByteArray();
    }

    /**
     * Obtiene los metadatos de un archivo (nombre, tipo).
     */
    public File obtenerMetadatos(String accessToken, String fileId) throws Exception {
        Drive drive = buildDrive(accessToken);
        return drive.files().get(fileId)
                .setFields("id, name, mimeType")
                .execute();
    }

    /**
     * Usa el refresh token para obtener un nuevo access token.
     * Devuelve el nuevo access token.
     */
    public String renovarAccessToken(String refreshToken) throws Exception {
        NetHttpTransport transport = GoogleNetHttpTransport.newTrustedTransport();

        TokenResponse response = new GoogleRefreshTokenRequest(
                transport, jsonFactory, refreshToken, clientId, clientSecret)
                .execute();

        return response.getAccessToken();
    }

}