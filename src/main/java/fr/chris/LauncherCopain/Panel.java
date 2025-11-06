package fr.chris.LauncherCopain;

import com.azuriom.azauth.exception.AuthException;
import fr.theshark34.openlauncherlib.util.ramselector.RamSelector;
import fr.theshark34.swinger.event.SwingerEvent;
import fr.theshark34.swinger.event.SwingerEventListener;
import fr.theshark34.swinger.textured.STexturedButton;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

import static fr.chris.LauncherCopain.Frame.*;
import static fr.chris.LauncherCopain.Frame.getBufferedImage;

public class Panel extends JPanel implements SwingerEventListener {

    private Image background = getImage("fond.png");
    private STexturedButton jouer = new STexturedButton(getBufferedImage("jouer.png"), getBufferedImage("jouer.png"));
    private STexturedButton connexion = new STexturedButton(getBufferedImage("connexion.png"), getBufferedImage("connexion.png"));
    private STexturedButton paramètre = new STexturedButton(getBufferedImage("paramètre.png"), getBufferedImage("paramètre.png"));
    private RamSelector ramSelector = new RamSelector(Frame.getRamFile());

    public Panel() throws IOException {
        this.setLayout(null);

        jouer.setBounds(210,66);
        jouer.setLocation(244,285);
        jouer.addEventListener(this);
        this.add(jouer);

        paramètre.setBounds(80,80);
        paramètre.setLocation(0,0);
        paramètre.addEventListener(this);
        this.add(paramètre);

        connexion.setBounds(127, 27);
        connexion.setLocation(284,234);
        connexion.addEventListener(this);
        this.add(connexion);
    }

    @Override
    public void paintComponent (Graphics g) {
        super.paintComponent(g);

        g.drawImage(background, 0, 0, this.getWidth(), this.getHeight(), this);
    }

    @Override
    public void onEvent(SwingerEvent swingerEvent) {
        if (swingerEvent.getSource() == connexion) {
            String username = JOptionPane.showInputDialog("Entrez votre adresse mail");
            String password = JOptionPane.showInputDialog("Entrez votre mot de passe des copaings");

            try {
                Launcher.auth(username, password);
            } catch (AuthException e) {
                Launcher.getReporter().catchError(e,"Impossible de s'indentifier");
            }

            JOptionPane.showMessageDialog(null, "Authentification réussi! Bienvenue "+ Launcher.getAuthInfos().getUsername() +" !");

        } else if (swingerEvent.getSource() == jouer) {
            ramSelector.save();

            if (Launcher.getAuthInfos() == null) {
                JOptionPane.showMessageDialog(null, "Vous devez vous connecter avant de jouer !");
                return;
            }
                try {
                Launcher.update();
            } catch (Exception e) {
                Launcher.getReporter().catchError(e, "Impossible de mettre à jour le launcher");
            }

            try {
                Launcher.launch();
            } catch (Exception e) {
                Launcher.getReporter().catchError(e, "impossible de lancer le jeu");
            }
        }else if (swingerEvent.getSource() == paramètre){
            ramSelector.display();
        }
    }

    public RamSelector getRamSelector() {
        return ramSelector;
    }
}
