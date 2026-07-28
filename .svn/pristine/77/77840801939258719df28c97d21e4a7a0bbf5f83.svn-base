package de.uniwue.jpp.oscidrawing.generation.pathutils;

public class Line {
    private Point p1;
    private Point p2;
    public Line(Point p1, Point p2) {
        this.p1 = p1;
        this.p2 = p2;
    }

    public Point getStart() {
        return p1;
    }

    public Point getEnd() {
        return p2;
    }

    public double length() {
        return p1.distanceTo(p2);
    }

    public Point getPointAt(double percentage) {
        if(percentage == 0){
            return p1;
        }
        else if(percentage == 1){
            return p2;
        }
        Point finalPoint = p1.interpolateTo(p2, percentage);
        return finalPoint;
    }

    @Override
    public String toString() {
        return "Line{p1="+ p1.toString() + ", p2=" + p2.toString() +"}";
    }
}
