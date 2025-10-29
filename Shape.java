class Shape {
    ShapeType type;
    // minimal stored dims:
    // RECTANGLE: w, d
    // TRAPEZOID: front, back, depth
    // L_SHAPE: w1,d1,w2,d2  (interpreted as two rectangles)
    double w, d, front, back, w1, d1, w2, d2;

    // constructors
    static Shape rectangle(double width, double depth) {
        Shape s = new Shape();
        s.type = ShapeType.RECTANGLE;
        s.w = width; s.d = depth;
        return s;
    }
    static Shape trapezoid(double front, double back, double depth) {
        Shape s = new Shape();
        s.type = ShapeType.TRAPEZOID;
        s.front = front; s.back = back; s.d = depth;
        return s;
    }
    static Shape lshape(double w1, double d1, double w2, double d2) {
        Shape s = new Shape();
        s.type = ShapeType.L_SHAPE;
        s.w1 = w1; s.d1 = d1; s.w2 = w2; s.d2 = d2;
        return s;
    }

    double area() {
        switch(type) {
            case RECTANGLE: return w * d;
            case TRAPEZOID: return ((front + back) / 2.0) * d;
            case L_SHAPE: return (w1 * d1) + (w2 * d2);
            default: return 0;
        }
    }

    String dimsText() {
        DecimalFormat df = new DecimalFormat("#.##");
        switch(type) {
            case RECTANGLE: return "RECT(" + df.format(w) + "x" + df.format(d) + ")";
            case TRAPEZOID: return "TRAP(" + df.format(front) + "," + df.format(back) + "x" + df.format(d) + ")";
            case L_SHAPE: return "L(" + df.format(w1)+"x"+df.format(d1)+"+"+df.format(w2)+"x"+df.format(d2)+")";
            default: return "";
        }
    }
}