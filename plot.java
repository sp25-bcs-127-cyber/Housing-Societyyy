class Plot {
    String id;               // "street-###" e.g., "3-007"
    PlotType type;
    Shape shape;
    double area;             // computed from shape, stored
    long price;              // price including any premiums (for base plot this is basePrice)
    boolean available;       // true = available, false = booked

    Plot(String id, PlotType type, Shape shape) {
        this.id = id;
        this.type = type;
        this.shape = shape;
        this.area = Math.round(shape.area()); // store rounded area in "square units"
        this.price = computeBasePrice();
        this.available = true;
    }

    protected long computeBasePrice() {
        return type.basePrice;
    }

    public boolean book() {
        if (!available) return false;
        available = false;
        return true;
    }

    public boolean cancelBooking() {
        if (available) return false;
        available = true;
        return true;
    }

    public String shortSummary() {
        return id + " | " + type + " | " + (long)area + " su | " + formatPKR(price) + " | " + (available ? "A" : "X");
    }

    public String toString() {
        return id + " [" + (available ? "Available" : "Booked") + "] Type: " + type
                + ", Area: " + (long)area + " su, Price: " + formatPKR(price) + ", Shape: " + shape.dimsText();
    }

    public static String formatPKR(long amount) {
        DecimalFormat df = new DecimalFormat("#,###");
        return df.format(amount) + " PKR";
    }
}

class CornerPlot extends Plot {
    double cornerPremiumPercent = 8.0; // +8%
    // corner plot has an extra frontage so we will store shape accordingly (e.g. w1,d1,w2,d2 or w,d)
    CornerPlot(String id, PlotType type, Shape shape) {
        super(id, type, shape);
        this.price = computeBasePrice() + Math.round(computeBasePrice() * cornerPremiumPercent / 100.0);
    }

    @Override
    protected long computeBasePrice() {
        return type.basePrice;
    }

    @Override
    public String toString() {
        return id + " [CORNER - " + (available ? "Available" : "Booked") + "] Type: " + type
                + ", Area: " + (long)area + " su, Price: " + formatPKR(price) + ", Shape: " + shape.dimsText()
                + " (corner +" + cornerPremiumPercent + "%)";
    }
}
