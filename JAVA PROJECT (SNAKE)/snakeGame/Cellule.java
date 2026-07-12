package snakeGame;

import java.util.Objects;

public class Cellule {
    private int x;
    private int y;

    public Cellule(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    // Permet de vérifier facilement si deux cellules se superposent
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Cellule cellule = (Cellule) obj;
        return x == cellule.x && y == cellule.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}