class Park {
    String name;
    Shape shape;
    double area;

    Park(String name, Shape shape) {
        this.name = name;
        this.shape = shape;
        this.area = Math.round(shape.area());
    }

    public String toString() {
        return name + " | Area: " + (long)area + " su | Shape: " + shape.dimsText();
    }
}