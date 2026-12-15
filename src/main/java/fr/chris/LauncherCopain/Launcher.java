package fr.chris.LauncherCopain;

import com.azuriom.azauth.AuthClient;
import com.azuriom.azauth.AuthResult;
import com.azuriom.azauth.exception.AuthException;
import com.azuriom.azauth.model.User;
import fr.chris.LauncherCopain.utils.CredentialsManager;
import fr.flowarg.flowupdater.FlowUpdater;
import fr.flowarg.flowupdater.utils.ModFileDeleter;
import fr.flowarg.flowupdater.utils.UpdaterOptions;
import fr.flowarg.flowupdater.versions.VanillaVersion;
import fr.flowarg.flowupdater.versions.forge.ForgeVersion;
import fr.flowarg.flowupdater.versions.forge.ForgeVersionBuilder;
import fr.flowarg.openlauncherlib.NoFramework;
import fr.theshark34.openlauncherlib.minecraft.*;
import fr.theshark34.openlauncherlib.util.CrashReporter;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static fr.flowarg.openlauncherlib.NoFramework.*;

public class Launcher {
    private static GameInfos gameInfos = new GameInfos("LauncherCopain", new GameVersion("1.20.1", GameType.V1_13_HIGHER_FORGE),new GameTweak[]{GameTweak.FORGE});
    private static Path path = gameInfos.getGameDir();
    public static File crashFile = new File(String.valueOf(path), "crashes");
    private static CrashReporter reporter = new CrashReporter(String.valueOf(crashFile), path);
    private static AuthInfos authInfos;

    public static void auth(String username, String password) throws AuthException {
        AuthClient authenticator = new AuthClient("https://minecraft.latavernedescomplotistes.fr");

        // Récupère le résultat du login
        AuthResult<User> result = authenticator.login(username, password, User.class);

        if (!result.isSuccess()) {
            throw new AuthException("Échec de l'authentification : " + result);
        }

        User user = result.asSuccess().getResult();

        // Conversion User -> AuthInfos
        authInfos = new AuthInfos(
                user.getUsername(),
                user.getUuid().toString(),
                user.getAccessToken()
        );
        CredentialsManager.save(username, password);

        // Debug console
        System.out.println("✅ Auth réussi :");
        System.out.println("   Username: " + authInfos.getUsername());
        System.out.println("   UUID: " + authInfos.getUuid());
        System.out.println("   AccessToken: " + authInfos.getAccessToken());
        System.out.println("   ClientID: " + authInfos.getClientId());
        System.out.println("   XUID: " + authInfos.getAuthXUID());
    }


    public static void update() throws Exception {
        VanillaVersion vanillaVersion = new VanillaVersion.VanillaVersionBuilder().withName("1.20.1").build();
        UpdaterOptions options = new UpdaterOptions.UpdaterOptionsBuilder().build();

        ForgeVersion version = new fr.flowarg.flowupdater.versions.forge.ForgeVersionBuilder().withForgeVersion("1.20.1-47.4.6").withMods("https://minecraft.latavernedescomplotistes.fr/mods/mods.php").withFileDeleter(new ModFileDeleter()).build();

        FlowUpdater updater = new FlowUpdater.FlowUpdaterBuilder().withVanillaVersion(vanillaVersion).withUpdaterOptions(options).withModLoaderVersion(version).build();
        updater.update(path);
    }

    public static void launch() throws Exception {
        NoFramework noFramework = new NoFramework(path, authInfos, GameFolder.FLOW_UPDATER);
        noFramework.getAdditionalVmArgs().addAll(List.of(Frame.getInstance().getPanel().getRamSelector().getRamArguments()));
        Process gameProcess = noFramework.launch("1.20.1", "47.4.6", ModLoader.FORGE);

        // Ferme ton launcher une fois Minecraft lancé
        if (gameProcess != null) {
            System.out.println("✅ Minecraft lancé, fermeture du launcher...");
            System.exit(0);
        }
    }

    public static CrashReporter getReporter() {
        return reporter;
    }

    public static AuthInfos getAuthInfos() {
        return authInfos;
    }

    public static Path getPath() {
        return path;
    }
}
