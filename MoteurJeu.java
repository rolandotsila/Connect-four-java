package puissance4;

import java.util.Scanner;
import java.util.Random;

public class MoteurJeu {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        Random rand = new Random();

        System.out.println("Bienvenue dans le jeu Puissance 4 !");

        boolean rejouer = true;

        // boucle pour rejouer
        while (rejouer) {

            // choix du mode a chaque partie
            int mode = 0;
            while (mode < 1 || mode > 4) {
                System.out.println("Choisissez le mode de jeu :");
                System.out.println("1 - Homme vs Homme");
                System.out.println("2 - Homme vs Machine");
                System.out.println("3 - Machine vs Homme");
                System.out.println("4 - Machine vs Machine");

                if (sc.hasNextInt()) {
                    mode = sc.nextInt();
                    if (mode < 1 || mode > 4) {
                        System.out.println("Mode invalide ! Tapez un nombre entre 1 et 4.");
                    }
                } else {
                    System.out.println("Entrée invalide ! Tapez un nombre entre 1 et 4.");
                    sc.next();
                }
            }

            boolean joueur1EstMachine = false;
            boolean joueur2EstMachine = false;

            switch (mode) {
                case 2:
                    joueur2EstMachine = true;
                    break;
                case 3:
                    joueur1EstMachine = true;
                    break;
                case 4:
                    joueur1EstMachine = true;
                    joueur2EstMachine = true;
                    break;
                default:
                    break;
            }

            Grid grille = new Grid();
            grille.afficher();

            int joueurActuel = 1;
            boolean jeuTermine = false;

            while (!jeuTermine) {

                int colonne;
                boolean machine = (joueurActuel == 1 && joueur1EstMachine) ||
                        (joueurActuel == 2 && joueur2EstMachine);

                if (machine) {
                    colonne = -1;

                    // Essayer de gagner
                    for (int c = 0; c < 7; c++) {
                        if (grille.peutGagner(c, joueurActuel)) {
                            colonne = c;
                            break;
                        }
                    }

                    // Bloquer l'adversaire
                    if (colonne == -1) {
                        int adversaire = (joueurActuel == 1) ? 2 : 1;
                        for (int c = 0; c < 7; c++) {
                            if (grille.peutGagner(c, adversaire)) {
                                colonne = c;
                                break;
                            }
                        }
                    }

                    // Jouer au hasard
                    if (colonne == -1) {
                        do {
                            colonne = rand.nextInt(7);
                        } while (!grille.jouerPion(colonne, joueurActuel));
                    } else {
                        grille.jouerPion(colonne, joueurActuel);
                    }

                    System.out.println("L'ordinateur joue en colonne " + colonne);

                } else {
                    while (true) {
                        System.out.print("Joueur " + joueurActuel + ", colonne (0-6) : ");
                        if (sc.hasNextInt()) {
                            colonne = sc.nextInt();
                            if (grille.jouerPion(colonne, joueurActuel))
                                break;
                            else
                                System.out.println("Colonne pleine !");
                        } else {
                            sc.next();
                            System.out.println("Entrée invalide !");
                        }
                    }
                }

                grille.afficher();

                if (grille.verifierVictoire(joueurActuel)) {
                    System.out.println(" Le joueur " + joueurActuel + " a gagné la partie !");
                    jeuTermine = true;
                } else if (grille.estPleine()) {
                    System.out.println(" Match nul !");
                    jeuTermine = true;
                } else {
                    joueurActuel = (joueurActuel == 1) ? 2 : 1;
                }
            }

            // -empeche de taper autre chose que o ou n
            String choix;
            do {
                System.out.print("Voulez-vous rejouer ? (o/n) : ");
                choix = sc.next();

                if (!choix.equalsIgnoreCase("o") && !choix.equalsIgnoreCase("n")) {
                    System.out.println("Entrée invalide ! Tapez seulement 'o' ou 'n'.");
                }

            } while (!choix.equalsIgnoreCase("o") && !choix.equalsIgnoreCase("n"));

            if (choix.equalsIgnoreCase("n")) {
                rejouer = false;
            }

            System.out.println("Merci d'avoir joué ");
            sc.close();
        }
    }
}
