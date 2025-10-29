class CommercialMarket {
    String name;
    Shop[] shops;
    int size;       // logical size (number of shops present)

    CommercialMarket(String name, int initialShops) {
        this.name = name;
        shops = new Shop[initialShops];
        size = 0;
    }

    // populate with N shops (12..20) using two-pass style maybe not required here
    void preloadShops(int count, String blockName, int streetIndex) {
        if (count < 12) count = 12;
        if (count > 20) count = 20;
        // ensure capacity
        if (shops.length < count) {
            Shop[] n = new Shop[count];
            for (int i = 0; i < shops.length && i < n.length; i++) n[i] = shops[i];
            shops = n;
        }
        size = 0;
        for (int i = 1; i <= count; i++) {
            String id = blockName + "-M" + String.format("%02d", i);
            // shops are small rectangles
            Shape s = Shape.rectangle(4 + (i % 3), 6); // simple dims
            shops[size++] = new Shop(id, s);
        }
    }

    // find first N vacant shops (two-pass)
    Shop[] findFirstNVacant(int n) {
        // count
        int cnt = 0;
        for (int i = 0; i < size; i++) if (shops[i].available) cnt++;
        if (cnt == 0) return new Shop[0];
        int take = Math.min(cnt, n);
        Shop[] result = new Shop[take];
        int idx = 0;
        for (int i = 0; i < size && idx < take; i++) {
            if (shops[i].available) result[idx++] = shops[i];
        }
        return result;
    }

    public String toString() {
        int vacant = 0;
        for (int i=0;i<size;i++) if (shops[i].available) vacant++;
        return name + " | Shops: " + size + " | Vacant: " + vacant;
    }
}