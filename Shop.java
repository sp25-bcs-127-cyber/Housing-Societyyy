class Shop extends Plot {
    // Shop is a small rentable unit; type forced to COMM_SHOP
    Shop(String id, Shape shape) {
        super(id, PlotType.COMM_SHOP, shape);
    }

    @Override
    public String toString() {
        return "Shop " + id + " - " + (available ? "Vacant" : "Rented") + " - " + formatPKR(price) + " - Area: " + (long)area + " su";
    }
}