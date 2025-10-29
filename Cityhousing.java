class CityHousing {
    String cityName;
    HousingSociety[] societies;
    int size;

    CityHousing(String cityName) {
        this.cityName = cityName;
        societies = new HousingSociety[2]; // start with capacity 2
        size = 0;
    }

    void preloadDefaultSocieties() {
        HousingSociety s1 = new HousingSociety("LDA Avenue 1");
        s1.preloadDefaultBlocks();
        addSociety(s1);

        HousingSociety s2 = new HousingSociety("LDA Avenue 2");
        s2.preloadDefaultBlocks();
        addSociety(s2);
    }

    void addSociety(HousingSociety s) {
        if (size >= societies.length) {
            HousingSociety[] n = new HousingSociety[societies.length * 2];
            for (int i=0;i<societies.length;i++) n[i] = societies[i];
            societies = n;
        }
        societies[size++] = s;
    }

    HousingSociety findSocietyByName(String name) {
        for (int i=0;i<size;i++) if (societies[i].name.equalsIgnoreCase(name)) return societies[i];
        return null;
    }

    // coordinate booking at city level: societyName, blockName, plotId
    boolean book(String societyName, String blockName, String plotId) {
        HousingSociety s = findSocietyByName(societyName);
        if (s == null) return false;
        return s.bookPlot(blockName, plotId);
    }

    boolean cancel(String societyName, String blockName, String plotId) {
        HousingSociety s = findSocietyByName(societyName);
        if (s == null) return false;
        return s.cancelPlot(blockName, plotId);
    }

    // discovery helper for first available RES_1_KANAL CornerPlot across city
    String findFirstAvailableRes1KanalCornerAcrossCity() {
        for (int i=0;i<size;i++) {
            String res = societies[i].findFirstAvailableRes1KanalCorner();
            if (res != null) return res;
        }
        return null;
    }
}