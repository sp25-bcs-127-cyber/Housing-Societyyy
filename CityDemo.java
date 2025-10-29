public class CityDemo {
    public static void main(String[] args) {
        // small unit demo
        PlotDemo.run();

        // build city and preload two societies
        CityHousing lahore = new CityHousing("Lahore");
        lahore.preloadDefaultSocieties();

        // print reports for each society
        for (int i=0;i<lahore.size;i++) {
            lahore.societies[i].printReport();
        }

        // perform workflow: book plot 3-007 in LDA Avenue 1, Block A
        String societyName = "LDA Avenue 1";
        String blockName = "A";
        String plotId = "3-007";

        System.out.println("=== Workflow: Book " + plotId + " in " + societyName + " Block " + blockName + " ===");
        boolean ok = lahore.book(societyName, blockName, plotId);
        System.out.println("First booking attempt returned: " + ok);
        // attempt to book again
        boolean ok2 = lahore.book(societyName, blockName, plotId);
        System.out.println("Second booking attempt (should be rejected) returned: " + ok2);
        // cancel booking
        boolean canceled = lahore.cancel(societyName, blockName, plotId);
        System.out.println("Cancellation returned: " + canceled);

        // print affected street layout for block A in LDA Avenue 1
        HousingSociety s1 = lahore.findSocietyByName(societyName);
        if (s1 != null) {
            Block b = s1.findBlockByName(blockName);
            if (b != null) {
                System.out.println("Compact layout for " + societyName + " Block " + blockName + " after operations:");
                b.printCompactLayout();
            }
        }

        // Search 1: first available RES_1_KANAL CornerPlot in LDA Avenue 2
        System.out.println();
        String search1 = lahore.findFirstAvailableRes1KanalCornerAcrossCity(); // across both societies, but we want specifically LDA Avenue 2
        // if user explicitly wants Avenue 2, run that:
        HousingSociety s2 = lahore.findSocietyByName("LDA Avenue 2");
        String resAvenue2 = (s2 != null) ? s2.findFirstAvailableRes1KanalCorner() : null;
        System.out.println("First available RES_1_KANAL CornerPlot in LDA Avenue 2:");
        if (resAvenue2 != null) System.out.println("  " + resAvenue2); else System.out.println("  (none found)");

        // Search 2: list first three vacant shops in Block C market of LDA Avenue 1
        System.out.println();
        System.out.println("First three vacant shops in Block C market of LDA Avenue 1:");
        Block blockC = (s1 != null) ? s1.findBlockByName("C") : null;
        if (blockC != null && blockC.market != null) {
            Shop[] vac = blockC.market.findFirstNVacant(3);
            if (vac.length == 0) System.out.println("  (no vacant shops)");
            else {
                for (int i=0;i<vac.length;i++) System.out.println("  " + vac[i]);
            }
        } else {
            System.out.println("  (block or market missing)");
        }

        // Extra demo of society-level helpers
        System.out.println();
        System.out.println("First available COMM_SHOP facing the market in LDA Avenue 1: ");
        Plot firstShop = s1.findFirstAvailableCommShopFacingMarket();
        if (firstShop != null) System.out.println("  " + firstShop.shortSummary()); else System.out.println("  (none)");

        System.out.println();
        Plot largest = s1.findLargestAvailableResidential();
        System.out.println("Largest available residential plot in LDA Avenue 1:");
        if (largest != null) System.out.println("  " + largest); else System.out.println("  (none)");
    }
}