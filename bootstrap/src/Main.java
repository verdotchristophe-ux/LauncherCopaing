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
    private static CrashReporter reporter = new CrashReporter(String.valueOf(crashFile), path);

    public static void main(String[] args) throws Exception {
        crashFile.mkdirs();
        launcherFile.mkdirs();

        showSplashScreen();
        doUpdate();
        launchLauncher();
    }


    public static void showSplashScreen() throws IOException {
        SplashScreen splashScreen = new SplashScreen("LauncherCopaings Updater", ImageIO.read(Objects.requireNonNull(Main.class.getResourceAsStream("ressources/icon.png"))));
        splashScreen.displayFor(5000L);
    }

    public static void doUpdate() throws Exception {
        FlowUpdater flowUpdater = new FlowUpdater.FlowUpdaterBuilder().withExternalFiles(ExternalFile.getExternalFilesFromJson("http://lescopaings.servegame.com/launcher/launcher.json")).build();
        flowUpdater.update(Paths.get(path + "/launchers"));
    }

    public static void launchLauncher() throws LaunchException {
        ClasspathConstructor constructor = new ClasspathConstructor();

        FileList fileList = new FileList();
        fileList.add(new File(launcherFile, "LauncherCopaings.jar").toPath());
        constructor.add(fileList);

        ExternalLaunchProfile profile = new ExternalLaunchProfile("fr.chris.LauncherCopain.Frame", constructor.make());
        ExternalLauncher launcher = new ExternalLauncher(profile);

        Process p = launcher.launch();
    }


}