package fr.chris.LauncherCopain.utils;

import com.google.gson.Gson;

import java.io.FileReader;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;

public class CredentialsManager {
    private static final Path FILE;

    static {
        String appData = System.getenv("APPDATA"); // chemin vers AppData\Roaming
        if (appData == null) {
            appData = System.getProperty("user.home"); // fallback si APPDATA introuvable
        }
        Path launcherDir = Path.of(appData, ".LauncherCopain");
        try {
            Files.createDirectories(launcherDir); // créer le dossier si inexistant
        } catch (Exception e) {
            e.printStackTrace();
        }
        FILE = launcherDir.resolve("credentials.json"); // fichier complet
    }

    private static final Gson gson = new Gson();

    public static class Credentials {
        public String username;
        public String password;
    }

    // Sauvegarder
    public static void save(String username, String password) {
        try (FileWriter writer = new FileWriter(FILE.toFile())) {
            Credentials creds = new Credentials();
            creds.username = username;
            creds.password = password;
            gson.toJson(creds, writer);
            System.out.println("✅ Credentials sauvegardés dans : " + FILE.toAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Charger
    public static Credentials load() {
        try (FileReader reader = new FileReader(FILE.toFile())) {
            return gson.fromJson(reader, Credentials.class);
        } catch (Exception e) {
            System.out.println("⚠️ Aucun fichier credentials trouvé");
            return null; // Pas de fichier ou erreur
        }
    }
}