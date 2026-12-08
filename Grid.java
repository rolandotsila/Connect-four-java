package puissance4;

public class Grid {

    private int[][] grille;

    // création d'une grille vide
    public Grid() {
        grille = new int[6][7];
    }

    // affichage de la grille
    public void afficher() {
        System.out.println("0 1 2 3 4 5 6"); // numéros des colonnes dans la grille du jeu
        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 7; j++) {
                int valeur = grille[i][j];
                if (valeur == 0)
                    System.out.print(". "); // vide
                else if (valeur == 1)
                    System.out.print("o "); // joueur 1
                else
                    System.out.print("x "); // joueur 2
            }
            System.out.println();
        }
        System.out.println();
    }

    // place un pion dans la colonne
    public boolean jouerPion(int colonne, int joueur) {
        if (colonne < 0 || colonne > 6)
            return false; // colonne non valide
        for (int ligne = 5; ligne >= 0; ligne--) {
            if (grille[ligne][colonne] == 0) {
                grille[ligne][colonne] = joueur;
                return true;
            }
        }
        return false; // colonne remplie
    }

    // vérifie si un joueur a gagné
    public boolean verifierVictoire(int joueur) {
        // horizontal
        for (int i = 0; i < 6; i++)
            for (int j = 0; j < 4; j++)
                if (grille[i][j] == joueur && grille[i][j + 1] == joueur &&
                        grille[i][j + 2] == joueur && grille[i][j + 3] == joueur)
                    return true;

        // vertical
        for (int j = 0; j < 7; j++)
            for (int i = 0; i < 3; i++)
                if (grille[i][j] == joueur && grille[i + 1][j] == joueur &&
                        grille[i + 2][j] == joueur && grille[i + 3][j] == joueur)
                    return true;

        // diagonale (haut gauche vers bas droite)
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 4; j++)
                if (grille[i][j] == joueur && grille[i + 1][j + 1] == joueur &&
                        grille[i + 2][j + 2] == joueur && grille[i + 3][j + 3] == joueur)
                    return true;

        // diagonale (bas gauche vers haut droite)
        for (int i = 3; i < 6; i++)
            for (int j = 0; j < 4; j++)
                if (grille[i][j] == joueur && grille[i - 1][j + 1] == joueur &&
                        grille[i - 2][j + 2] == joueur && grille[i - 3][j + 3] == joueur)
                    return true;

        return false;
    }

    // vérifie si la grille est pleine (match nul)
    public boolean estPleine() {
        for (int j = 0; j < 7; j++)
            if (grille[0][j] == 0)
                return false;
        return true;
    }

    // renvoie la valeur d'une case (0 = vide, 1 = joueur 1, 2 = joueur 2)
    public int getValeur(int ligne, int colonne) {
        return grille[ligne][colonne];
    }

    // methode pour l'ordinateur
    // Vérifie si le joueur peut gagner en jouant dans cette colonne
    public boolean peutGagner(int colonne, int joueur) {
        int ligne = -1;
        for (int i = 5; i >= 0; i--) { // cherche la première ligne vide en partant du bas
            if (grille[i][colonne] == 0) {
                ligne = i;
                break;
            }
        }
        if (ligne == -1)
            return false; // colonne pleine

        grille[ligne][colonne] = joueur; // simuler le coup
        boolean gagne = verifierVictoire(joueur);
        grille[ligne][colonne] = 0; // annuler le coup
        return gagne;
    }
}