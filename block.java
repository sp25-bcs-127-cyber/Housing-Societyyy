class Block {
    String name;            // "Block A"
    Plot[][] plots;         // jagged 2D: streets x plots
    int streetsCount = 5;
    // parks
    Park[] parks;
    int parksCount = 0;
    CommercialMarket market;

    // constants/policies for jagged lengths default (5 streets lengths 10..14)
    static final int[] DEFAULT_STREET_LENGTHS = {10,11,12,13,14};

    Block(String name) {
        this.name = name;
        this.parks = new Park[2]; // 1-2 parks capacity
        parksCount = 0;
        // default market will be created in preload
    }

    void materializeDefaultGrid() {
        materializeGrid(DEFAULT_STREET_LENGTHS);
    }

    void materializeGrid(int[] streetLengths) {
        streetsCount = streetLengths.length;
        plots = new Plot[streetsCount][];
        for (int s = 0; s < streetsCount; s++) {
            int len = streetLengths[s];
            plots[s] = new Plot[len];
        }
    }

    // Preload policy: street 1->RES_5_MARLA RECTANGLE, 2->RES_10_MARLA RECTANGLE,
    // 3->RES_1_KANAL TRAPEZOID, 4->COMM_SHOP RECTANGLE, 5->COMM_OFFICE RECTANGLE
    void preloadPlots() {
        for (int s = 0; s < streetsCount; s++) {
            int streetIndex = s + 1;
            for (int p = 0; p < plots[s].length; p++) {
                int plotNum = p + 1;
                String id = streetIndex + "-" + String.format("%03d", plotNum);
                // assign PARKING every 5th plot
                if ((plotNum % 5) == 0) {
                    plots[s][p] = new Plot(id, PlotType.PARKING, Shape.rectangle(2, 3));
                    continue;
                }
                // street mapping
                PlotType t;
                Shape shape;
                if (streetIndex == 1) {
                    t = PlotType.RES_5_MARLA;
                    shape = Shape.rectangle(20, 20);           // simple dims
                } else if (streetIndex == 2) {
                    t = PlotType.RES_10_MARLA;
                    shape = Shape.rectangle(30, 25);
                } else if (streetIndex == 3) {
                    t = PlotType.RES_1_KANAL;
                    // use trapezoid to vary shapes
                    shape = Shape.trapezoid(45, 55, 30);
                } else if (streetIndex == 4) {
                    t = PlotType.COMM_SHOP;
                    shape = Shape.rectangle(10, 12);
                } else { // 5
                    t = PlotType.COMM_OFFICE;
                    shape = Shape.rectangle(18, 20);
                }
                // every 4th plot on streets 1-3 -> corner plot
                if (streetIndex >=1 && streetIndex <=3 && (plotNum % 4) == 0) {
                    // make a corner shape (L_SHAPE or double-frontage representation)
                    Shape cornerShape = Shape.lshape(shape.w, shape.d, 5.0, shape.d / 2.0);
                    plots[s][p] = new CornerPlot(id, t, cornerShape);
                } else {
                    plots[s][p] = new Plot(id, t, shape);
                }
            }
        }
    }

    // add park (1 or 2)
    boolean addPark(Park p) {
        if (parksCount >= parks.length) {
            Park[] n = new Park[parks.length * 2];
            for (int i = 0; i < parks.length; i++) n[i] = parks[i];
            parks = n;
        }
        parks[parksCount++] = p;
        return true;
    }

    void createMarketAndShops(int shopCount) {
        market = new CommercialMarket(name + "-Market", Math.max(12, Math.min(20, shopCount)));
        market.preloadShops(shopCount, name, 4);
    }

    // find plot by ID (format "street-###")
    Plot findPlotById(String id) {
        for (int s = 0; s < plots.length; s++) {
            for (int p = 0; p < plots[s].length; p++) {
                if (plots[s][p].id.equals(id)) return plots[s][p];
            }
        }
        return null;
    }

    // counts and returns totals for block
    int totalPlots() {
        int tot = 0;
        for (int s=0;s<plots.length;s++) tot += plots[s].length;
        return tot;
    }

    int availablePlots() {
        int cnt = 0;
        for (int s=0;s<plots.length;s++) for (int p=0;p<plots[s].length;p++) if (plots[s][p].available) cnt++;
        return cnt;
    }

    // compact street layout print: IDs with A/X markers (A available, X booked)
    void printCompactLayout() {
        System.out.println("Block " + name + " compact layout:");
        for (int s=0;s<plots.length;s++) {
            System.out.print("Street " + (s+1) + " : ");
            for (int p=0;p<plots[s].length;p++) {
                System.out.print(plots[s][p].id + "(" + (plots[s][p].available ? "A" : "X") + ") ");
            }
            System.out.println();
        }
    }

    void printDetailedPlots() {
        System.out.println("Detailed plots in Block " + name + ":");
        for (int s=0;s<plots.length;s++) {
            for (int p=0;p<plots[s].length;p++) {
                System.out.println("  " + plots[s][p]);
            }
        }
    }

    void printAmenities() {
        System.out.println("Amenities in Block " + name + ":");
        System.out.println(" Parks:");
        for (int i = 0; i < parksCount; i++) System.out.println("   " + parks[i]);
        System.out.println(" Market:");
        if (market != null) {
            System.out.println("   " + market);
        } else {
            System.out.println("   (none)");
        }
    }

    // two-pass filter: find all available residential plots (RES_1_KANAL) that are corner
    Plot[] findCornerPlotsByType(PlotType t) {
        int cnt = 0;
        for (int s=0;s<plots.length;s++) for (int p=0;p<plots[s].length;p++) {
            Plot pl = plots[s][p];
            if (pl instanceof CornerPlot && pl.type == t && pl.available) cnt++;
        }
        if (cnt == 0) return new Plot[0];
        Plot[] res = new Plot[cnt];
        int idx = 0;
        for (int s=0;s<plots.length;s++) for (int p=0;p<plots[s].length;p++) {
            Plot pl = plots[s][p];
            if (pl instanceof CornerPlot && pl.type == t && pl.available) res[idx++] = pl;
        }
        return res;
    }

    // find first available COMM_SHOP on street 4 (market-facing)
    Plot findFirstAvailableCommShopFacingMarket() {
        int streetIndex = 4 - 1;
        if (streetIndex < 0 || streetIndex >= plots.length) return null;
        for (int p=0;p<plots[streetIndex].length;p++) {
            Plot pl = plots[streetIndex][p];
            if (pl.type == PlotType.COMM_SHOP && pl.available) return pl;
        }
        return null;
    }

    // find largest available residential plot (RES_* types) by area
    Plot findLargestAvailableResidential() {
        Plot best = null;
        for (int s=0;s<plots.length;s++) for (int p=0;p<plots[s].length;p++) {
            Plot pl = plots[s][p];
            if ((pl.type == PlotType.RES_5_MARLA || pl.type == PlotType.RES_10_MARLA || pl.type == PlotType.RES_1_KANAL)
                    && pl.available) {
                if (best == null || pl.area > best.area) best = pl;
            }
        }
        return best;
    }

}