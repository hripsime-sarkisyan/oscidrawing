package de.uniwue.jpp.oscidrawing.generation.pathutils;

public class Point {
    private double x;
    private double y;
    public Point(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double distanceTo(Point p) {
        double x_2 = p.getX();
        double y_2 = p.getY();
        return Math.sqrt(Math.pow((x - x_2),2) + Math.pow((y - y_2), 2));
    }

    @Override
    public String toString() {
        return "Point{x="+ x + ", y="+ y +"}";
    }

    public Point interpolateTo(Point p, double factor) {
        if(factor == 0 ){
            return new Point(x,y);
        }
        else if(factor == 1 ){
            return p;
        }
        Point xd = new Point((p.getX() -x)* factor, (p.getY() -y)*factor);             // xd * factor
        Point finalPoint = new Point(xd.getX() + x, xd.getY() + y);
        return finalPoint;
    }
}
