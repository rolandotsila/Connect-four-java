package puissance4;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

/**
 * Interface graphique événementielle du jeu Puissance 4 (Swing).
 * Gère les 4 modes de jeu : Homme vs Homme, Homme vs Machine,
 * Machine vs Homme, Machine vs Machine.
 */
public class Puissance4GUI extends JFrame {

    private static final int LIGNES = 6;
    private static final int COLONNES = 7;
    private static final int TAILLE_CASE = 80;

    private Grid grille;
    private int joueurActuel;
    private boolean joueur1EstMachine;
    private boolean joueur2EstMachine;
    private boolean partieTerminee;
    private final Random rand = new Random();

    private BoardPanel boardPanel;
    private JLabel statusLabel;
    private JButton[] colonneBoutons;

    public Puissance4GUI() {
        super("Puissance 4");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        initMenu();
        initColonneBoutons();

        boardPanel = new BoardPanel();
        statusLabel = new JLabel("Bienvenue !", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        add(boardPanel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setResizable(false);

        nouvellePartie();
    }

    // ---------- Construction de l'interface ----------

    private void initMenu() {
        JMenuBar menuBar = new JMenuBar();
        JMenu jeuMenu = new JMenu("Jeu");

        JMenuItem nouvelle = new JMenuItem("Nouvelle partie");
        nouvelle.addActionListener(e -> nouvellePartie());

        JMenuItem quitter = new JMenuItem("Quitter");
        quitter.addActionListener(e -> System.exit(0));

        jeuMenu.add(nouvelle);
        jeuMenu.addSeparator();
        jeuMenu.add(quitter);
        menuBar.add(jeuMenu);
        setJMenuBar(menuBar);
    }

    private void initColonneBoutons() {
        JPanel top = new JPanel(new GridLayout(1, COLONNES));
        colonneBoutons = new JButton[COLONNES];
        for (int c = 0; c < COLONNES; c++) {
            JButton bouton = new JButton("\u25BC"); // flèche vers le bas
            bouton.setFont(new Font("Arial", Font.BOLD, 16));
            final int colonne = c;
            bouton.addActionListener(e -> jouerColonne(colonne));
            colonneBoutons[c] = bouton;
            top.add(bouton);
        }
        add(top, BorderLayout.NORTH);
    }

    // ---------- Gestion de la partie ----------

    private void nouvellePartie() {
        String[] options = {
                "Homme vs Homme",
                "Homme vs Machine",
                "Machine vs Homme",
                "Machine vs Machine"
        };
        int choix = JOptionPane.showOptionDialog(
                this,
                "Choisissez le mode de jeu :",
                "Puissance 4",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);
        if (choix == -1) {
            choix = 0; // valeur par défaut si la fenêtre est fermée
        }

        joueur1EstMachine = (choix == 2 || choix == 3);
        joueur2EstMachine = (choix == 1 || choix == 3);

        grille = new Grid();
        joueurActuel = 1;
        partieTerminee = false;

        boardPanel.repaint();
        mettreAJourStatut();
        activerBoutons(true);

        jouerSiMachine();
    }

    // Appelé par le clic sur un bouton de colonne (tour humain)
    private void jouerColonne(int colonne) {
        if (partieTerminee) {
            return;
        }
        if (estAuTourDeLaMachine()) {
            return; // on ignore les clics pendant le tour de la machine
        }

        if (!grille.jouerPion(colonne, joueurActuel)) {
            statusLabel.setText("Colonne pleine, choisissez-en une autre !");
            return;
        }

        boardPanel.repaint();

        if (finDePartie()) {
            return;
        }

        joueurActuel = (joueurActuel == 1) ? 2 : 1;
        mettreAJourStatut();
        jouerSiMachine();
    }

    private boolean estAuTourDeLaMachine() {
        return (joueurActuel == 1 && joueur1EstMachine) || (joueurActuel == 2 && joueur2EstMachine);
    }

    // Déclenche le coup de la machine si c'est son tour (avec un léger délai)
    private void jouerSiMachine() {
        if (partieTerminee || !estAuTourDeLaMachine()) {
            return;
        }

        activerBoutons(false);
        Timer timer = new Timer(600, e -> coupMachine());
        timer.setRepeats(false);
        timer.start();
    }

    // Logique de l'IA : gagner si possible, sinon bloquer l'adversaire, sinon jouer au hasard
    private void coupMachine() {
        int colonne = -1;

        for (int c = 0; c < COLONNES; c++) {
            if (grille.peutGagner(c, joueurActuel)) {
                colonne = c;
                break;
            }
        }

        if (colonne == -1) {
            int adversaire = (joueurActuel == 1) ? 2 : 1;
            for (int c = 0; c < COLONNES; c++) {
                if (grille.peutGagner(c, adversaire)) {
                    colonne = c;
                    break;
                }
            }
        }

        if (colonne == -1) {
            do {
                colonne = rand.nextInt(COLONNES);
            } while (!grille.jouerPion(colonne, joueurActuel));
        } else {
            grille.jouerPion(colonne, joueurActuel);
        }

        boardPanel.repaint();

        if (finDePartie()) {
            return;
        }

        joueurActuel = (joueurActuel == 1) ? 2 : 1;
        mettreAJourStatut();

        if (estAuTourDeLaMachine()) {
            jouerSiMachine();
        } else {
            activerBoutons(true);
        }
    }

    private boolean finDePartie() {
        if (grille.verifierVictoire(joueurActuel)) {
            partieTerminee = true;
            String couleur = (joueurActuel == 1) ? "Rouge" : "Jaune";
            statusLabel.setText("Le joueur " + joueurActuel + " (" + couleur + ") a gagné !");
            activerBoutons(false);
            JOptionPane.showMessageDialog(this, "Le joueur " + joueurActuel + " (" + couleur + ") a gagné la partie !");
            proposerRejouer();
            return true;
        } else if (grille.estPleine()) {
            partieTerminee = true;
            statusLabel.setText("Match nul !");
            activerBoutons(false);
            JOptionPane.showMessageDialog(this, "Match nul !");
            proposerRejouer();
            return true;
        }
        return false;
    }

    private void proposerRejouer() {
        int reponse = JOptionPane.showConfirmDialog(
                this, "Voulez-vous rejouer ?", "Fin de partie", JOptionPane.YES_NO_OPTION);
        if (reponse == JOptionPane.YES_OPTION) {
            nouvellePartie();
        }
    }

    private void activerBoutons(boolean actif) {
        for (JButton b : colonneBoutons) {
            b.setEnabled(actif);
        }
    }

    private void mettreAJourStatut() {
        String couleur = (joueurActuel == 1) ? "Rouge" : "Jaune";
        statusLabel.setText("Au tour du joueur " + joueurActuel + " (" + couleur + ")");
    }

    // ---------- Dessin du plateau ----------

    private class BoardPanel extends JPanel {
        BoardPanel() {
            setPreferredSize(new Dimension(COLONNES * TAILLE_CASE, LIGNES * TAILLE_CASE));
            setBackground(Color.BLUE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            for (int ligne = 0; ligne < LIGNES; ligne++) {
                for (int colonne = 0; colonne < COLONNES; colonne++) {
                    int x = colonne * TAILLE_CASE + 5;
                    int y = ligne * TAILLE_CASE + 5;
                    int diametre = TAILLE_CASE - 10;

                    int valeur = grille.getValeur(ligne, colonne);
                    if (valeur == 1) {
                        g2.setColor(Color.RED);
                    } else if (valeur == 2) {
                        g2.setColor(Color.YELLOW);
                    } else {
                        g2.setColor(Color.WHITE);
                    }

                    g2.fillOval(x, y, diametre, diametre);
                    g2.setColor(Color.BLACK);
                    g2.drawOval(x, y, diametre, diametre);
                }
            }
        }
    }

    // ---------- Point d'entrée ----------

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Puissance4GUI fenetre = new Puissance4GUI();
            fenetre.setVisible(true);
        });
    }
}
