package snakeGame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Random;

public class Snake extends JPanel implements ActionListener {

    // Configuration de la grille
    private final int COLONNES = 50;
    private final int LIGNES = 30;
    private final int TAILLE_CELLULE = 15; // Taille en pixels d'une cellule
    private final int MARGE = 30;          // Marge autour de la zone de jeu

    // Entités du jeu
    private ArrayList<Cellule> serpent;
    private Cellule repas;
    private ArrayList<Cellule> obstacles;

    // Mouvement et statut
    private char direction; // 'H' (Haut), 'B' (Bas), 'G' (Gauche), 'D' (Droite)
    private boolean enCours;
    private Timer timer;
    private final int VITESSE = 100; // Délai en millisecondes entre chaque mouvement

    public Snake() {
        // Paramètres du panel
        int largeurFenetre = COLONNES * TAILLE_CELLULE + (MARGE * 2);
        int hauteurFenetre = LIGNES * TAILLE_CELLULE + (MARGE * 2);
        setPreferredSize(new Dimension(largeurFenetre, hauteurFenetre));
        setBackground(new Color(220, 220, 220)); // Fond gris clair de la fenêtre générale
        setFocusable(true);

        // Gestion du clavier
        addKeyListener(new GestionClavier());

        // Initialisation du jeu
        initialiserJeu();
    }

    private void initialiserJeu() {
        enCours = true;
        direction = 'D'; // Direction initiale vers la droite

        // Création du serpent initial au centre (longueur 5)
        serpent = new ArrayList<>();
        int centreX = COLONNES / 2;
        int centreY = LIGNES / 2;
        for (int i = 0; i < 5; i++) {
            serpent.add(new Cellule(centreX - i, centreY));
        }

        // Création des obstacles fixes (comme sur la capture d'écran)
        obstacles = new ArrayList<>();
        // Ligne d'obstacle supérieure
        for (int x = 12; x < 38; x++) {
            obstacles.add(new Cellule(x, 7));
        }
        // Ligne d'obstacle inférieure
        for (int x = 12; x < 38; x++) {
            obstacles.add(new Cellule(x, 22));
        }

        // Génération du premier repas
        genererRepas();

        // Lancement du Timer
        if (timer != null) {
            timer.stop();
        }
        timer = new Timer(VITESSE, this);
        timer.start();
    }

    private void genererRepas() {
        Random random = new Random();
        int x, y;
        Cellule potentielRepas;

        do {
            x = random.nextInt(COLONNES);
            y = random.nextInt(LIGNES);
            potentielRepas = new Cellule(x, y);
        } while (serpent.contains(potentielRepas) || obstacles.contains(potentielRepas));

        repas = potentielRepas;
    }

    private void deplacer() {
        // Récupérer la tête actuelle
        Cellule tete = serpent.get(0);
        int nvxX = tete.getX();
        int nvxY = tete.getY();

        // Calculer la nouvelle position selon la direction
        switch (direction) {
            case 'H': nvxY--; break;
            case 'B': nvxY++; break;
            case 'G': nvxX--; break;
            case 'D': nvxX++; break;
        }

        // Créer la nouvelle tête
        Cellule nouvelleTete = new Cellule(nvxX, nvxY);

        // Insérer la nouvelle tête au début de la liste
        serpent.add(0, nouvelleTete);

        // Vérifier si le serpent mange le repas
        if (nouvelleTete.equals(repas)) {
            genererRepas(); // Le serpent grandit (on ne supprime pas la queue)
        } else {
            serpent.remove(serpent.size() - 1); // Déplacement normal (on retire la queue)
        }
    }

    private void verifierCollisions() {
        Cellule tete = serpent.get(0);

        // 1. Collision avec les bords de la grille
        if (tete.getX() < 0 || tete.getX() >= COLONNES || tete.getY() < 0 || tete.getY() >= LIGNES) {
            enCours = false;
        }

        // 2. Collision avec les obstacles fixes
        if (obstacles.contains(tete)) {
            enCours = false;
        }

        // 3. Collision avec son propre corps (commencer l'index à 1 car 0 est la tête)
        for (int i = 1; i < serpent.size(); i++) {
            if (tete.equals(serpent.get(i))) {
                enCours = false;
                break;
            }
        }

        // Arrêt du timer si fin de partie
        if (!enCours) {
            timer.stop();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // 1. Dessiner la zone de jeu (Grille en noir)
        g.setColor(Color.BLACK);
        g.fillRect(MARGE, MARGE, COLONNES * TAILLE_CELLULE, LIGNES * TAILLE_CELLULE);

        // 2. Dessiner les obstacles (Bleu)
        g.setColor(Color.BLUE);
        for (Cellule obs : obstacles) {
            g.fillRect(MARGE + obs.getX() * TAILLE_CELLULE, MARGE + obs.getY() * TAILLE_CELLULE, TAILLE_CELLULE, TAILLE_CELLULE);
        }

        // 3. Dessiner le repas (Cyan - ou jaune selon les préférences visuelles)
        g.setColor(Color.CYAN); 
        g.fillRect(MARGE + repas.getX() * TAILLE_CELLULE, MARGE + repas.getY() * TAILLE_CELLULE, TAILLE_CELLULE, TAILLE_CELLULE);

        // 4. Dessiner le serpent
        for (int i = 0; i < serpent.size(); i++) {
            Cellule c = serpent.get(i);
            if (i == 0) {
                g.setColor(Color.RED); // Tête du serpent
            } else {
                g.setColor(Color.GREEN); // Corps du serpent
            }
            g.fillRect(MARGE + c.getX() * TAILLE_CELLULE, MARGE + c.getY() * TAILLE_CELLULE, TAILLE_CELLULE, TAILLE_CELLULE);
        }

        // 5. Écran Game Over
        if (!enCours) {
            g.setColor(new Color(0, 0, 0, 180)); // Voile sombre en transparence
            g.fillRect(MARGE, MARGE, COLONNES * TAILLE_CELLULE, LIGNES * TAILLE_CELLULE);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 30));
            String msg = "GAME OVER";
            FontMetrics metrics = g.getFontMetrics();
            int xMsg = MARGE + (COLONNES * TAILLE_CELLULE - metrics.stringWidth(msg)) / 2;
            int yMsg = MARGE + (LIGNES * TAILLE_CELLULE) / 2;
            g.drawString(msg, xMsg, yMsg);

            g.setFont(new Font("Arial", Font.PLAIN, 16));
            String rejouer = "Appuyez sur ESPACE pour recommencer";
            int xRejouer = MARGE + (COLONNES * TAILLE_CELLULE - g.getFontMetrics().stringWidth(rejouer)) / 2;
            g.drawString(rejouer, xRejouer, yMsg + 40);
        }
    }

    // Déclenché à chaque tick du Timer
    @Override
    public void actionPerformed(ActionEvent e) {
        if (enCours) {
            deplacer();
            verifierCollisions();
        }
        repaint(); // Redessine le JPanel
    }

    // Classe interne pour capter les touches directionnelles
    private class GestionClavier extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            int key = e.getKeyCode();

            if (enCours) {
                // Empêche le serpent de faire un demi-tour direct sur lui-même
                if ((key == KeyEvent.VK_LEFT) && (direction != 'D')) {
                    direction = 'G';
                } else if ((key == KeyEvent.VK_RIGHT) && (direction != 'G')) {
                    direction = 'D';
                } else if ((key == KeyEvent.VK_UP) && (direction != 'B')) {
                    direction = 'H';
                } else if ((key == KeyEvent.VK_DOWN) && (direction != 'H')) {
                    direction = 'B';
                }
            } else {
                // Si le jeu est fini, appuyer sur Espace relance la partie
                if (key == KeyEvent.VK_SPACE) {
                    initialiserJeu();
                }
            }
        }
    }

    // Méthode principale (Main) pour lancer l'application
    public static void main(String[] args) {
        JFrame frame = new JFrame("Jeu Snake");
        Snake jeu = new Snake();
        
        frame.add(jeu);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.pack(); // Ajuste la fenêtre à la dimension du JPanel
        frame.setLocationRelativeTo(null); // Centre la fenêtre sur l'écran
        frame.setVisible(true);
    }
}