package fr.chris.LauncherCopain;

import club.minnced.discord.rpc.DiscordEventHandlers;
import club.minnced.discord.rpc.DiscordRPC;
import club.minnced.discord.rpc.DiscordRichPresence;
import com.azuriom.azauth.exception.AuthException;
import fr.chris.LauncherCopain.utils.CredentialsManager;
import fr.theshark34.openlauncherlib.util.Saver;
import fr.theshark34.swinger.util.WindowMover;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import static fr.chris.LauncherCopain.Launcher.auth;

public class Frame extends JFrame {

    private static Frame instance;
    private Panel panel;
    private static File ramFile = new File(String.valueOf(Launcher.getPath()), "ram.txt");
    private static File saverFile = new File(String.valueOf(Launcher.getPath()), "user.stock");
    private static Saver saver = new Saver(saverFile);


    public Frame() throws IOException {
        instance = this;
        this.setTitle("LesCopaings");
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setSize(720, 405);
        this.setUndecorated(true);
        this.setLocationRelativeTo(null);
        this.setIconImage(getImage("icon.png"));
        this.setContentPane(panel = new Panel());

        WindowMover mover = new WindowMover(this);
        this.addMouseListener(mover);
        this.addMouseMotionListener(mover);

        this.setVisible(true);
    }

    public static void main(String[] args) throws IOException, AuthException {
        Launcher.crashFile.mkdirs();
        if (!ramFile.exists()){
            ramFile.createNewFile();
        }
        if (!saverFile.exists()){
            saverFile.createNewFile();
        }
        instance = new Frame();
        launchRPC();
        CredentialsManager.Credentials creds = CredentialsManager.load();
        if (creds != null) {
            System.out.println("Connexion auto avec " + creds.username);
            auth(creds.username, creds.password);
        } else {
            // sinon tu affiches la fenêtre de login
        }
    }

    public static void launchRPC() {
        final DiscordRPC lib = DiscordRPC.INSTANCE;
        final String appID = "1419632447984898170";
        final DiscordEventHandlers handlers = new DiscordEventHandlers();
        lib.Discord_Initialize(appID, handlers, true, "");
        DiscordRichPresence discordRichPresence = new DiscordRichPresence();
        discordRichPresence.startTimestamp = System.currentTimeMillis() / 1000;
        discordRichPresence.details = "Joue sur LesCopaings";
        discordRichPresence.state = "en train de jouer";
        discordRichPresence.largeImageKey= "icon.png";

        lib.Discord_UpdatePresence(discordRichPresence);
        lib.Discord_RunCallbacks();
    }


     public static Image getImage(String fichier) throws IOException{
         InputStream inputStream = Frame.getInstance().getClass().getClassLoader().getResourceAsStream(fichier);
         return ImageIO.read(inputStream);
     }

    public static BufferedImage getBufferedImage(String fichier) throws IOException{
        InputStream inputStream = Frame.getInstance().getClass().getClassLoader().getResourceAsStream(fichier);
        return ImageIO.read(inputStream);
    }

     public static Frame getInstance() {
        return instance;
     }

    public Panel getPanel() {
        return this.panel;
    }

    public static File getRamFile() {
        return ramFile;
    }

    public static File getSaverFile() {
        return saverFile;
    }
}
