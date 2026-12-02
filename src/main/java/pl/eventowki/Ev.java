package pl.eventowki;

import org.bukkit.Material;

import java.util.EnumSet;
import java.util.Set;

/**
 * Wszystkie eventowki. Pierwsze 27 pochodzi z plikow konfiguracyjnych oryginalnego pluginu (eve_info.zip),
 * reszta to dodatkowe przedmioty dopisane wczesniej.
 * Pola: id, material, nazwa (kody &), customModelData (-1 brak), domyslny cooldown w s (-1 brak),
 * domyslna wartosc "hity" (-1 brak), krok zmiany w panelu, opis wartosci, enchanty, opis (lore).
 */
public enum Ev {
    // ================= z oryginalnych plikow (eve_info.zip) =================
    EXCALIBUR("excalibur", Material.NETHERITE_SWORD, "&e&lExcalibur", 5, -1, 1000.0, 50.0, "Zabójstwa do pełnego paska", new String[]{"DURABILITY:3", "FIRE_ASPECT:2"},
            "&r", "&8» &7Jest to przedmiot zdobyty z", "&8» &fwydarzenia wakacyjnego 2024&7!", "&r", "&8» &7Aktualnie zabójstw: &f{KILLS}", "&8» {PROGRESS_BAR}", "&r", "&8» &7Zapełnienie paska zapewnia", "&8» &7Ci &f12 punktów obrażeń&7, co", "&8» &7jest równoznaczne z &eostrością {MAX_SHARPNESS}&7!"),
    SMOCZY_MIECZ("smoczy_miecz", Material.NETHERITE_SWORD, "&d&lSmoczy miecz", 1, 80, -1.0, 1.0, "", new String[]{"FIRE_ASPECT:2", "LOOTING:3", "MENDING:1", "DAMAGE_ALL:6", "DURABILITY:3"},
            "&8 » &7Posiada on możliwość strzelania", "&8 » &dperłami kresu&7!"),
    BOSKI_TOPOR("boski_topor", Material.IRON_AXE, "&b&lBoski topór", 3462232, 60, 3.0, 1.0, "Nieśmiertelność (s)", new String[]{"DURABILITY:3", "EFFICIENCY:2"},
            "&8 » &7Jest to przedmiot z:", "&8 » &fspecjalnego wydarzenia (2025)", "&r", "&8 » &7Po kliknięciu prawym przyciskiem", "&8 » &7aktywujesz &epotężną fale uderzeniową", "&8 » &7która zapewnia Tobie &cnieśmiertelność&7!"),
    SIEKIERA_GRINCHA("siekiera_grincha", Material.GOLDEN_AXE, "&2Siekiera Grincha", 1, 60, 30.0, 5.0, "Obrażenia (% życia)", new String[]{"DURABILITY:3", "EFFICIENCY:5"},
            "&8 » &7Jest to przedmiot z:", "&8 » &feventu świątecznego (2023)", "&r", "&8 » &7Po &auderzeniu &7strzela &fpiorun", "&8 » &7w przeciwnika zadając mu &c30%", "&8 » &7jego życia! &fUmiejętność&7 działa", "&8 » &7raz na 1 minute."),
    ROG_JEDNOROZCA("rog_jednorozca", Material.GOAT_HORN, "&d&lRóg jednorożca", 1, 60, 5.0, 1.0, "Czas jednorożca (s)", new String[]{},
            "&8 » &7Jest to przedmiot z:", "&8 » &feventu walentynkowego (2026)", "&7", "&8 » &7Po użyciu przywołujesz &djednorożca&7,", "&8 » &7którym możesz jeździć! Niszczy bloki", "&8 » &7na swojej drodze i &cogłusza graczy&7,", "&8 » &7w których wjedziesz!"),
    KORONA_ANARCHII("korona_anarchii", Material.GOLDEN_HELMET, "&6Korona ANARCHII", 1, -1, -1.0, 1.0, "", new String[]{"AQUA_AFFINITY:1", "MENDING:1", "PROJECTILE_PROTECTION:4", "THORNS:3", "CURSE_OF_VANISHING:1"},
            "&8 » &eTen przedmiot jest wyjątkowy!", "&8 » &7Na serwerze znajduje się tylko jedna", "&8 » &7taka korona! Która nigdy nie zostanie", "&8 » &7zniszczona.", "&r", "&8 » &eZalety przedmiotu:", "&f  Stałe efekty:", "&8  - &fSzybkość II", "&8  - &fOdporność na ogień I", "&8  - &fSiła II", "&8  - &fOdporność III", "&8  - &fSzczęście I"),
    WEDKA_NIELOTA("wedka_nielota", Material.FISHING_ROD, "&5&lWędka nielota", 2, 30, 15.0, 1.0, "Czas klątwy (s)", new String[]{},
            "&8 » &7Wędka nielota była do zdobycia", "&8 » &7w &f2024 roku &7podczas &adnia dziecka&7.", "&r", "&8 » &7Po złapaniu gracza na haczyk", "&8 » &7nie może on odlecieć &delytrą&7!"),
    WYRZUTNIA_HYDRO_KLATKI("wyrzutnia_hydro_klatki", Material.BLAZE_ROD, "&3&lWyrzutnia Hydro Klatki", 2, 60, 15.0, 1.0, "Czas klatki (s)", new String[]{"DURABILITY:3"},
            "&8 » &7Jest to przedmiot zdobyty podczas", "&8 » &fwydarzenia wakacyjnego 2025&7!", "&7", "&8 » &7Po użyciu wystrzeliwuje pocisk, który", "&8 » &7tworzy &3wodną klatkę&7 uwięziającą", "&8 » &7przeciwników w miejscu!"),
    HYDRO_TROJZAB("hydro_trojzab", Material.BOW, "&3&lHydro Trójząb", 6000, 20, 15.0, 1.0, "Obrażenia AoE", new String[]{"ARROW_INFINITE:1", "DURABILITY:3"},
            "&8 » &7Jest to przedmiot zdobyty podczas", "&8 » &feventu wakacyjnego 2025&7!", "&7", "&8 » &7Po rzuceniu trójzębem w miejsce", "&8 » &7uderzenia &buderza piorun&7, który", "&8 » &7zadaje obrażenia i odpycha", "&8 » &7pobliskich przeciwników!", "&7", "&8 » &7Klikając &fSHIFT &7mozesz się", "&8 » &7wystrzelić w dowolnym miejscu!"),
    ZLAMANE_SERCE("zlamane_serce", Material.PURPLE_DYE, "&5&lZłamane serce", 56463534, 40, 10.0, 1.0, "Czas efektów (s)", new String[]{},
            "&8 » &7Jest to przedmiot z:", "&8 » &feventu walentynkowego (2026)", "&r", "&8 » &7Uderz nim w przeciwnika, aby", "&8 » &7złamać jego &dserduszko&7!"),
    TURBO_TRAP("turbo_trap", Material.EGG, "&a&lTurbo-Trap", 50, 120, -1.0, 1.0, "", new String[]{"DURABILITY:1"},
            "&8 » &7Jest to przedmiot zdobyty podczas", "&8 » &fWielkanocnego Wydarzenia 2025&7!", "&r", "&8 » &7Podczas wystrzelenia Turbotrapu&7", "&8 » &fbudujesz prostą pułapkę&7 w miejscu ekspozji!"),
    SNIEZKA("sniezka", Material.SNOWBALL, "&fŚnieżka", 0, 50, -1.0, 1.0, "", new String[]{"DURABILITY:1"},
            "&8 » &7Jest to przedmiot z:", "&8 » &feventu świątecznego (2023)", "&r", "&8 » &7Po trafieniu &ezamieniasz się", "&8 » &7z przeciwnikiem miejscem!"),
    BOMBARDA_MAXIMA("bombarda_maxima", Material.FIRE_CHARGE, "&5&lBombarda maxima", 1, 2, 5.0, 1.0, "Promień wybuchu", new String[]{},
            "&8 » &7Po wystrzeleniu wybucha w okolicy", "&8 » &7i niszczy każdy możliwy blok oprócz", "&8 » &fskały macierzystej&7!"),
    DYNAMIT("dynamit", Material.RED_CANDLE, "&4&lDynamit", 523, 60, 3.0, 1.0, "Promień (bedrock)", new String[]{},
            "&8 » &7Ten przedmiot umożliwi tobie zniszczenie", "&8 » &7skały macierzystej! Wystarczy kliknąć", "&8 » &7tylko &cprawy &7przycisk!"),
    KOSTKA_RUBIKA("kostka_rubika", Material.PLAYER_HEAD, "&e&lKostka rubika", -1, 5, -1.0, 1.0, "", new String[]{},
            "&8 » &7Kostka rubika była do zdobycia", "&8 » &7w &f2024 roku&7 podczas &adnia dziecka&7.", "&r", "&8 » &7Uderz gracza, aby jego ekwipunek", "&8 » &7został &fprzemieszany&7!"),
    SAKIEWKA_DROPU("sakiewka_dropu", Material.RABBIT_FOOT, "&a&lSakiewka dropu", 1, -1, -1.0, 1.0, "", new String[]{},
            "&7", "&8 » &7Posiadając ten przedmiot w", "&8 » &7ekwipunku po &czabiciu &7dowolnego", "&8 » &fgracza &7jego przedmioty trafiają", "&8 » &7do twojej &asakiewki&7!", "&7", "&8 » &eKliknij PRAWYM, aby otworzyć sakiewkę!", "&7"),
    BLOK_WIDMO("blok_widmo", Material.STRUCTURE_BLOCK, "&c&lBlok widmo", 0, 300, 10.0, 1.0, "Odjęte serca", new String[]{},
            "&8 » &7Jest to przedmiot zdobyty podczas", "&8 » &fDnia Dziecka 2025&7!", "&7", "&8 » &7Po postawieniu na ziemi,", "&8 » &7uwalnia &eenergię&7, która obniża", "&8 » &fmaksymalny limit &7serc pobliskim", "&8 » &7graczom na określony czas."),
    ROZGA("rozga", Material.STICK, "&8Rózga", 0, -1, -1.0, 1.0, "", new String[]{"KNOCKBACK:4"},
            "&8 » &7Jest to przetmiot z:", "&8 » &feventu świąteczego (2023)", "&r", "&8 » &cOdrzuca &7z potęzną siłą", "&8 » &7niegrzecznych graczy!"),
    ZACZAROWANIE("zaczarowanie", Material.STONE, "&fzaczarowanie", 0, -1, -1.0, 1.0, "", new String[]{},
            "&r", "&8 » &7Domyślny przedmiot", "&r"),
    SUPER_MARCHEWKA("super_nieskonczona_marchewka", Material.GOLDEN_CARROT, "&6&lSuper Nieskończona Marchewka", 2026, 60, 30.0, 5.0, "Czas działania (s)", new String[]{"DURABILITY:1"},
            "&8 » &7Jest to przedmiot zdobyty podczas", "&8 » &fwielkanocnego wydarzenia 2026&7!", "&r", "&8 » &7Po użyciu &fpowiększa cię do &6ogromnej wielkości&7,", "&8 » &7nakłada &cSpowolnienie II &7i &aOdporność III", "&8 » &7oraz &czwiększa &dobrażenia krytyczne&7!"),
    WATA_CUKROWA("wata_cukrowa", Material.PINK_DYE, "&b&lWata cukrowa", 1, 0, 3.0, 1.0, "Czas naprawy (s)", new String[]{"DURABILITY:1"},
            "&8 » &7Jest to przedmiot zdobyty podczas", "&8 » &fwydarzenia cyrkowego 2025&7!", "&7", "&8 » &7Po użyciu rozpoczyna &dnaprawę &7jednego", "&8 » &7z elementów twojej zbroi do &apełnej trwałości&7."),
    TOTEM("totem_ulaskawienia", Material.TOTEM_OF_UNDYING, "&5&lTotem ułaskawienia", 1, -1, -1.0, 1.0, "", new String[]{},
            "&8 » &7Jest to przedmiot z:", "&8 » &feventu halloween (2023)", "&r", "&8 » &7Trzymając go po śmierci &dnie", "&8 » &dstracisz &7swoich przedmiotów!"),
    CUDOWNA_LATARNIA("cudowna_latarnia", Material.BEACON, "&d&lCudowna Latarnia", 0, 120, 30.0, 5.0, "Czas działania (s)", new String[]{},
            "&8 » &7Przedmiot z &fświątecznego wydarzenia 2025&7!", "&7", "&8 » &7Po postawieniu otrzymujesz:", "&8 » &dRegeneracje V &8(20s)", "&8 » &eAbsorbcje VI &8(10s)", "&8 » &cSiłę II &8(10s)", "&7", "&8 » &7Fontanna pozostanie przez &f30 sekund&7.", "&8 » &7Efekty działają w zasięgu &f30 kratek&7.", "&8 » &7Zniszczenie fontanny usuwa efekty."),
    BALONIK_Z_HELEM("balonik_z_helem", Material.PLAYER_HEAD, "&3&lBalonik z helem", 811, 60, 30.0, 5.0, "Bloki do pęknięcia", new String[]{},
            "&8 » &7Jest to przedmiot zdobyty podczas", "&8 » &fDnia Dziecka 2025&7!", "&7", "&8 » &7Po aktywacji unosi się, niszcząc", "&8 » &7wszystkie bloki znajdujące się nad nim."),
    KREW_WAMPIRA("krew_wampira", Material.BEETROOT_SOUP, "&c&lKrew wampira", 1, 80, -1.0, 1.0, "", new String[]{},
            "&8 » &7Jest to przedmiot z:", "&8 » &feventu halloween (2023)", "&r", "&8 » &7Po kliknięciu uleczy Cię", "&8 » &7do &cpełnego HP&7!"),
    LIZAK("lizak", Material.ALLIUM, "&d&lLizak", 1, -1, 0.65, 0.05, "Skala postaci", new String[]{},
            "&8 » &7Jest to przedmiot zdobyty podczas", "&8 » &fDnia dziecka 2026&7!", "&7", "&8 » &7Trzymając go w ręce zyskujesz &fsiłe I&7,", "&8 » &7a Twoja postać &dzmniejsza się &7do", "&8 » &d0.65x &7swojego normalnego rozmiaru!"),
    WZMOCNIONA_ELYTRA("wzmocniona_elytra", Material.ELYTRA, "&5&lWzmocniona elytra", 10000, -1, 20.0, 2.0, "Obrażenia przy lądowaniu", new String[]{"DURABILITY:3", "PROTECTION_FALL:4"},
            "&8 » &7Jest to przedmiot zdobyty podczas", "&8 » &fWielkanocnego Wydarzenia 2025&7!", "&r", "&8 » &7Po naładowaniu elytry do &f100%&7, zyskujesz", "&8 » &cpotężną moc&7, która przy uderzeniu w ziemię", "&8 » &7zadaje stałe &c8 HP &7obrażeń wszystkim graczom", "&8 » &7w promieniu &f5 bloków&7! Bloki wylatują w powietrze!"),

    // ================= dodatkowe =================
    KSIEGA_ULASKAWIENIE("ksiega_ulaskawienie", Material.BOOK, "&6&lKsięga: Ułaskawienie", -1, -1, -1.0, 1.0, "", new String[]{},
            "&8 » &7Po kliknięciu &6PPM &7chronisz sprzęt", "&8 » &7przy następnej śmierci!"),
    PLECAK_DRAKULI("plecak_drakuli", Material.LEATHER, "&4&lPlecak Drakuli", -1, -1, -1.0, 1.0, "", new String[]{},
            "&8 » &7PPM otwiera przenośny schowek", "&8 » &7na &f27 &7miejsc!"),
    KUPA_ANARCHII("kupa_anarchii", Material.COCOA_BEANS, "&2&lKupa Anarchii", -1, -1, -1.0, 1.0, "", new String[]{},
            "&8 » &7W ręce daje &fSiłę I &7i &fOdporność I&7."),
    ROZA_KUPIDYNA("roza_kupidyna", Material.POPPY, "&c&lRóża Kupidyna", -1, -1, -1.0, 1.0, "", new String[]{},
            "&8 » &7W ręce daje &fRegenerację I&7."),
    NIESKONCZONA_FAJERWERKA("nieskonczona_fajerwerka", Material.FIREWORK_ROCKET, "&e&lNieskończona fajerwerka", -1, 1, -1.0, 1.0, "", new String[]{},
            "&8 » &7PPM w locie na elytrze przyspiesza.", "&8 » &7Nigdy się nie kończy!"),
    PIEKIELNY_MIECZ("piekielny_miecz", Material.NETHERITE_SWORD, "&c&lPiekielny miecz", -1, -1, 6.0, 1.0, "Czas podpalenia (s)", new String[]{},
            "&8 » &7Podpala trafionego przeciwnika."),
    ZAJECZY_MIECZ("zajeczy_miecz", Material.GOLDEN_SWORD, "&f&lZajęczy miecz", -1, -1, 4.0, 1.0, "Czas blokady skoku (s)", new String[]{},
            "&8 » &7Po uderzeniu blokuje skakanie", "&8 » &7przeciwnika na &f4 sekundy&7."),
    MARCHEWKOWY_MIECZ("marchewkowy_miecz", Material.IRON_SWORD, "&6&lMarchewkowy miecz", -1, -1, 1.0, 1.0, "Czas zamrożenia (s)", new String[]{},
            "&8 » &7Zamraża trafionego w miejscu", "&8 » &7na &f1 sekundę&7."),
    KOSA("kosa", Material.NETHERITE_HOE, "&5&lKosa", -1, -1, 4.0, 1.0, "Czas ślepoty (s)", new String[]{},
            "&8 » &7Przy trafieniu nakłada &fŚlepotę&7."),
    PIEKIELNA_TARCZA("piekielna_tarcza", Material.SHIELD, "&6&lPiekielna tarcza", -1, -1, 25.0, 5.0, "Szansa odbicia (%)", new String[]{},
            "&8 » &7Daje &f25% szans &7na odbicie ataku.", "&8 » &7W ręce: odporność na ogień."),
    LUK_KUPIDYNA("luk_kupidyna", Material.BOW, "&d&lŁuk Kupidyna", -1, -1, 30.0, 5.0, "Szansa oślepienia (%)", new String[]{},
            "&8 » &7Daje szansę na oślepienie", "&8 » &7trafionego gracza."),
    ARCUS_MAGNUS("arcus_magnus", Material.BOW, "&4&lArcus Magnus", -1, -1, 6.0, 1.0, "Dodatkowe obrażenia", new String[]{},
            "&8 » &7Trafienie: podrzut, piorun i Wither", "&8 » &7(niszczycielskie kombo)."),
    MARCHEWKOWA_KUSZA("marchewkowa_kusza", Material.CROSSBOW, "&6&lMarchewkowa kusza", -1, -1, -1.0, 1.0, "", new String[]{},
            "&8 » &7Przy trafieniu przyciąga", "&8 » &7przeciwnika prosto do Ciebie."),
    ROZDZKA_ILUZJONISTY("rozdzka_iluzjonisty", Material.BLAZE_ROD, "&9&lRóżdżka iluzjonisty", -1, 12, -1.0, 1.0, "", new String[]{},
            "&8 » &7PPM: skok do przodu, klony-wabiki", "&8 » &7i niewidzialność."),
    WEDKA_SURFERKA("wedka_surferka", Material.FISHING_ROD, "&3&lWędka surferka", -1, 2, -1.0, 1.0, "", new String[]{},
            "&8 » &7Zarzuć i zwiń, aby przyciągnąć", "&8 » &7się do haczyka."),
    WEDKA_GUARDIANA("wedka_guardiana", Material.FISHING_ROD, "&b&lWędka Guardiana", -1, 15, 10.0, 1.0, "Czas strażnika (s)", new String[]{},
            "&8 » &7Trafiony przeciwnik jest atakowany", "&8 » &7przez przyzwanego strażnika."),
    LEGENDARNA_FONTANNA("legendarna_fontanna", Material.HEART_OF_THE_SEA, "&b&lLegendarna Fontanna", -1, -1, 15.0, 1.0, "Czas fontanny (s)", new String[]{},
            "&8 » &7PPM stawia fontannę, która leczy", "&8 » &7graczy w pobliżu."),
    LOPATA_GRINCHA("lopata_grincha", Material.NETHERITE_SHOVEL, "&a&lŁopata Grincha", -1, -1, 3.0, 1.0, "Czas spowolnienia (s)", new String[]{},
            "&8 » &7Trafienie: silne spowolnienie i głód."),
    ZATRUTY_OLOWEK("zatruty_olowek", Material.FEATHER, "&2&lZatruty ołówek", -1, -1, 5.0, 1.0, "Czas trucizny (s)", new String[]{},
            "&8 » &7Trafienie: Trucizna i Nudności."),
    SPLESNIALA_KANAPKA("splesniala_kanapka", Material.WHEAT, "&2&lSpleśniała kanapka", -1, -1, -1.0, 1.0, "", new String[]{},
            "&8 » &7Trafienie: Głód, Nudności i Osłabienie."),
    PARAWAN("parawan", Material.WHITE_BANNER, "&f&lParawan", -1, 10, 8.0, 1.0, "Czas ściany (s)", new String[]{},
            "&8 » &7PPM stawia tymczasową ścianę", "&8 » &7przed Tobą."),
    ANTY_COBWEB("anty_cobweb", Material.SHEARS, "&7&lAnty cobweb", -1, 5, -1.0, 1.0, "", new String[]{},
            "&8 » &7PPM usuwa pajęczyny w pobliżu."),
    TURBO_DOMEK("turbo_domek", Material.CLAY_BALL, "&6&lTurbo-domek", -1, -1, 30.0, 5.0, "Czas domku (s)", new String[]{},
            "&8 » &7PPM buduje domek wokół Ciebie."),
    CIEPLE_MLEKO("cieple_mleko", Material.WHITE_DYE, "&f&lCiepłe mleko", -1, 3, -1.0, 1.0, "", new String[]{},
            "&8 » &7PPM usuwa negatywne efekty i leczy."),
    WAMPIRZE_JABLKO("wampirze_jablko", Material.RED_DYE, "&4&lWampirze jabłko", -1, 3, -1.0, 1.0, "", new String[]{},
            "&8 » &7PPM: pełne zdrowie i Absorpcja."),
    MAGICZNY_CUKIEREK("magiczny_cukierek", Material.AMETHYST_SHARD, "&d&lMagiczny cukierek", -1, 3, -1.0, 1.0, "", new String[]{},
            "&8 » &7PPM: skrajna Szybkość i Pośpiech."),
    PIERNIK("piernik", Material.BROWN_DYE, "&6&lPiernik", -1, 3, -1.0, 1.0, "", new String[]{},
            "&8 » &7PPM naprawia zbroję i leczy."),
    SNIEZYNKA("sniezynka", Material.SNOWBALL, "&b&lŚnieżynka", -1, -1, 5.0, 1.0, "Czas spowolnienia (s)", new String[]{},
            "&8 » &7Trafienie zamraża i spowalnia."),
    LEWE_JAJKO("lewe_jajko", Material.EGG, "&e&lLewe jajko", -1, -1, -1.0, 1.0, "", new String[]{},
            "&8 » &7Trafienie: lewitacja i nudności", "&8 » &7w okolicy."),
    JAJKO_CREEPERA("jajko_zmutowanego_creepera", Material.CREEPER_SPAWN_EGG, "&a&lJajko zmutowanego creepera", -1, -1, -1.0, 1.0, "", new String[]{},
            "&8 » &7PPM przyzywa naładowanego creepera.");

    public final String id;
    public final Material material;
    public final String name;
    public final int cmd;
    public final int cd;
    public final double val;
    public final double step;
    public final String valLabel;
    public final String[] ench;
    public final String[] lore;

    Ev(String id, Material material, String name, int cmd, int cd, double val, double step,
       String valLabel, String[] ench, String... lore) {
        this.id = id;
        this.material = material;
        this.name = name;
        this.cmd = cmd;
        this.cd = cd;
        this.val = val;
        this.step = step;
        this.valLabel = valLabel;
        this.ench = ench;
        this.lore = lore;
    }

    private static final Set<Ev> ZIP = EnumSet.of(EXCALIBUR, SMOCZY_MIECZ, BOSKI_TOPOR, SIEKIERA_GRINCHA, ROG_JEDNOROZCA, KORONA_ANARCHII, WEDKA_NIELOTA, WYRZUTNIA_HYDRO_KLATKI, HYDRO_TROJZAB, ZLAMANE_SERCE, TURBO_TRAP, SNIEZKA, BOMBARDA_MAXIMA, DYNAMIT, KOSTKA_RUBIKA, SAKIEWKA_DROPU, BLOK_WIDMO, ROZGA, ZACZAROWANIE, SUPER_MARCHEWKA, WATA_CUKROWA, TOTEM, CUDOWNA_LATARNIA, BALONIK_Z_HELEM, KREW_WAMPIRA, LIZAK, WZMOCNIONA_ELYTRA);
    private static final Set<Ev> NOT_UNBREAKABLE = EnumSet.of(EXCALIBUR, BOSKI_TOPOR, ROG_JEDNOROZCA, KOSTKA_RUBIKA, BLOK_WIDMO, ROZGA, ZACZAROWANIE, CUDOWNA_LATARNIA, BALONIK_Z_HELEM, KREW_WAMPIRA, WZMOCNIONA_ELYTRA);

    public boolean isZip() {
        return ZIP.contains(this);
    }

    public boolean unbreakable() {
        return !NOT_UNBREAKABLE.contains(this);
    }

    public boolean hasValue() {
        return val >= 0;
    }

    /** Tekstura glowy (base64) albo null. */
    public String skin() {
        if (this == KOSTKA_RUBIKA) return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODUxM2YwZjFkYzA2MzJkYjhmYzFjMjc5MmE2NjI5ZTA5ZDQ3YzdiMTJjNjM4MjRhNzVjOTRiZjRjZDdlODFkYyJ9fX0=";
        if (this == BALONIK_Z_HELEM) return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGY4NTUyMmVlODE1ZDExMDU4N2ZmZmM3NDExM2Y0MTlkOTI5NTk4ZTI0NjNiOGNlOWQzOWNhYTlmYjZmZjVhYiJ9fX0=";
        return null;
    }

    public static Ev byId(String id) {
        if (id == null) return null;
        for (Ev ev : values()) {
            if (ev.id.equals(id)) return ev;
        }
        return null;
    }
}
