class HousingSociety {
    String name;
    Block[] blocks;
    int blockCount;

    HousingSociety(String name) {
        this.name = name;
        blocks = new Block[3]; // start capacity 3
        blockCount = 0;
    }

    void preloadDefaultBlocks() {
        // blocks A,B,C
        addBlock(new Block("A"));
        addBlock(new Block("B"));
        addBlock(new Block("C"));
        // For each block, materialize grid and preload plots/amenities
        for (int i=0;i<blockCount;i++) {
            Block b = blocks[i];
            b.materializeDefaultGrid();
            b.preloadPlots();
            // add 1 or 2 parks: alternate
            Park p1 = new Park(b.name + "-Park1", Shape.rectangle(20 + i*2, 10));
            b.addPark(p1);
            if ((i % 2) == 0) { // add second park for some blocks
                Park p2 = new Park(b.name + "-Park2", Shape.rectangle(12 + i*3, 8));
                b.addPark(p2);
            }
            // create market with a fixed number of shops (say 15)
            b.createMarketAndShops(15);
        }
    }

    void addBlock(Block b) {
        if (blockCount >= blocks.length) {
            // manual growth: double capacity
            Block[] n = new Block[blocks.length * 2];
            for (int i=0;i<blocks.length;i++) n[i] = blocks[i];
            blocks = n;
        }
        blocks[blockCount++] = b;
    }

    Block findBlockByName(String blockName) {
        for (int i=0;i<blockCount;i++) {
            if (blocks[i].name.equalsIgnoreCase(blockName)) return blocks[i];
        }
        return null;
    }

    // forward booking/cancellation to a block
    boolean bookPlot(String blockName, String plotId) {
        Block b = findBlockByName(blockName);
        if (b == null) return false;
        Plot p = b.findPlotById(plotId);
        if (p == null) return false;
        return p.book();
    }

    boolean cancelPlot(String blockName, String plotId) {
        Block b = findBlockByName(blockName);
        if (b == null) return false;
        Plot p = b.findPlotById(plotId);
        if (p == null) return false;
        return p.cancelBooking();
    }

    // total and available plots across blocks
    int totalPlots() {
        int t=0;
        for (int i=0;i<blockCount;i++) t += blocks[i].totalPlots();
        return t;
    }

    int availablePlots() {
        int t=0;
        for (int i=0;i<blockCount;i++) t += blocks[i].availablePlots();
        return t;
    }

    // print layered report
    void printReport() {
        System.out.println("=== HousingSociety: " + name + " ===");
        for (int i=0;i<blockCount;i++) {
            Block b = blocks[i];
            System.out.println(" Block " + b.name + " | TotalPlots: " + b.totalPlots() + " | Available: " + b.availablePlots());
            b.printCompactLayout();
            // print small separator
            System.out.println("  Amenity summary: " + b.parksCount + " parks, market shops: " + (b.market != null ? b.market.size : 0));
            System.out.println();
        }
    }

    // search for first available RES_1_KANAL CornerPlot
    String findFirstAvailableRes1KanalCorner() {
        for (int i=0;i<blockCount;i++) {
            Block b = blocks[i];
            Plot[] candidates = b.findCornerPlotsByType(PlotType.RES_1_KANAL);
            if (candidates.length > 0) {
                Plot p = candidates[0];
                return name + " > Block " + b.name + " > " + p.id + " (" + p.type + " CORNER, area " + (long)p.area + " su, " + Plot.formatPKR(p.price) + ")";
            }
        }
        return null;
    }

    // find first available COMM_SHOP facing the market across blocks
    Plot findFirstAvailableCommShopFacingMarket() {
        for (int i=0;i<blockCount;i++) {
            Plot p = blocks[i].findFirstAvailableCommShopFacingMarket();
            if (p != null) return p;
        }
        return null;
    }

    // find largest available residential plot by area in this society
    Plot findLargestAvailableResidential() {
        Plot best = null;
        for (int i=0;i<blockCount;i++) {
            Plot p = blocks[i].findLargestAvailableResidential();
            if (p != null) {
                if (best == null || p.area > best.area) best = p;
            }
        }
        return best;
    }

}