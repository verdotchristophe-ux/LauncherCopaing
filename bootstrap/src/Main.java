import fr.flowarg.flowupdater.FlowUpdater;
import fr.flowarg.flowupdater.download.json.ExternalFile;
import fr.theshark34.openlauncherlib.LaunchException;
import fr.theshark34.openlauncherlib.external.ClasspathConstructor;
import fr.theshark34.openlauncherlib.external.ExternalLaunchProfile;
import fr.theshark34.openlauncherlib.external.ExternalLauncher;
import fr.theshark34.openlauncherlib.minecraft.GameInfos;
import fr.theshark34.openlauncherlib.minecraft.GameTweak;
import fr.theshark34.openlauncherlib.minecraft.GameType;
import fr.theshark34.openlauncherlib.minecraft.GameVersion;
import fr.theshark34.openlauncherlib.util.CrashReporter;
import fr.theshark34.openlauncherlib.util.SplashScreen;
import fr.theshark34.openlauncherlib.util.explorer.FileList;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

public class Main {
    private static GameInfos gameInfos = new GameInfos("LauncherCopain", new GameVersion("1.20.1", GameType.V1_13_HIGHER_FORGE),new GameTweak[]{GameTweak.FORGE});
    private static Path path = gameInfos.getGameDir();
    public static File crashFile = new File(String.valueOf(path), "crashes");
    public static File launcherFile = new File(String.valueOf(path), "launchers");
    // Doit correspondre au "path" déclaré dans launcher.json sur le site
    public static File launcherJar = new File(launcherFile, "LauncherCopaings.jar");
    private static CrashReporter reporter = new CrashReporter(String.valueOf(crashFile), path);

    public static void main(String[] args) {
        crashFile.mkdirs();
        launcherFile.mkdirs();

        // L'écran de démarrage est décoratif : son échec ne doit pas bloquer le lancement
        try {
            showSplashScreen();
        } catch (Exception e) {
            System.err.println("⚠️ Impossible d'afficher l'écran de démarrage : " + e);
        }

        try {
            doUpdate();
        } catch (Exception e) {
            if (!launcherJar.exists()) {
                // Aucune version locale : on ne peut rien lancer
                reporter.catchError(e, "Impossible de télécharger le launcher.\nVérifiez votre connexion internet ou réessayez plus tard.");
                return;
            }
            // Site injoignable ou launcher.json invalide : on lance la version déjà installée
            System.err.println("⚠️ Mise à jour du launcher impossible, lancement de la version installée : " + e);
            e.printStackTrace();
        }

        try {
            launchLauncher();
        } catch (Exception e) {
            reporter.catchError(e, "Impossible de démarrer le launcher.");
        }
    }


    public static void showSplashScreen() throws IOException {
        SplashScreen splashScreen = new SplashScreen("LauncherCopaings Updater", ImageIO.read(Objects.requireNonNull(Main.class.getResourceAsStream("ressources/icon.png"))));
        splashScreen.displayFor(5000L);
    }

    public static void doUpdate() throws Exception {
        FlowUpdater flowUpdater = new FlowUpdater.FlowUpdaterBuilder().withExternalFiles(ExternalFile.getExternalFilesFromJson("https://minecraft.latavernedescomplotistes.fr/launcher/launcher.json")).build();
        flowUpdater.update(Paths.get(path + "/launchers"));
    }

    public static void launchLauncher() throws LaunchException {
        ClasspathConstructor constructor = new ClasspathConstructor();

        FileList fileList = new FileList();
        fileList.add(launcherJar.toPath());
        constructor.add(fileList);

        ExternalLaunchProfile profile = new ExternalLaunchProfile("fr.chris.LauncherCopain.Frame", constructor.make());
        ExternalLauncher launcher = new ExternalLauncher(profile);

        Process p = launcher.launch();
    }


}