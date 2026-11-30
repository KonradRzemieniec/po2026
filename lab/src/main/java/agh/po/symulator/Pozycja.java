package agh.po.symulator;

public class Pozycja {
    private double x;



    private double y;

    public void aktualizujPozycję(double deltaX, double deltaY) {
        x = x + deltaX;
        y = y + deltaY;
    }
    public String getPozycja() {
        return "(" + x + ", " + y + ")";
    }

    public double getY() {
        return y;
    }

    public double getX() {
        return x;
    }

    public void przemiesc(double dt, double V, Pozycja cel) {
        double dx = cel.x - x;
        double dy = cel.y - y;

        double odleglosc = Math.sqrt(dx * dx + dy * dy);
        double droga = V * dt;

        if (droga >= odleglosc) {
            x = cel.x;
            y = cel.y;
        } else {
            x += droga * dx / odleglosc;
            y += droga * dy / odleglosc;
        }
    }
    public Pozycja(double x, double y) {
        this.x = x;
        this.y = y;


    }
    public Pozycja() {

    }
}
