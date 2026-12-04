package pl.eventowki;

import org.bukkit.Material;

import java.util.EnumSet;
import java.util.Set;

/**
 * Wszystkie eventowki (z plikow konfiguracyjnych oryginalnego pluginu).
 * Pola: id, material, nazwa (kody &), customModelData (-1 brak), domyslny cooldown w s (-1 brak),
 * domyslna wartosc "hity" (-1 brak), krok zmiany w panelu, opis wartosci, enchanty, opis (lore).
 */
public enum Ev {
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
    BOMBARDA_MAXIMA("bombarda_maxima", Material.FIRE_CHARGE, "&5&lBombarda maxima", 1, 2, 3.0, 1.0, "Promień wybuchu", new String[]{},
            "&8 » &7Po wystrzeleniu wybucha w okolicy", "&8 » &7i niszczy każdy możliwy blok oprócz", "&8 » &fskały macierzystej&7!"),
    DYNAMIT("dynamit", Material.RED_CANDLE, "&4&lDynamit", 523, 60, -1.0, 1.0, "", new String[]{},
            "&8 » &7Ten przedmiot umożliwi tobie zniszczenie", "&8 » &7jednego bloku skały macierzystej!", "&8 » &7Kliknij nim &cLPM &7na bedrock!"),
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
            "&8 » &7Jest to przedmiot zdobyty podczas", "&8 » &fWydarzenia Halloweenowego 2026&7!", "&r", "&8 » &7Trzymając go po śmierci &dnie", "&8 » &dstracisz &7swoich przedmiotów!"),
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
    ROZDZKA_ILUZJONISTY("rozdzka_iluzjonisty", Material.GOLDEN_HOE, "&5&lRóżdżka iluzjonisty", 1, 120, 60.0, 5.0, "Cooldown LPM - Szczęki (s)", new String[]{},
            "&8 » &7Jest to przedmiot zdobyty podczas", "&8 » &fwydarzenia cyrkowego 2025&7!", "&7", "&8 » &7LPM: przywołuje &d3 fale Szczęk Evokera", "&8 » &7atakujące przeciwników na wprost.", "&7", "&8 » &7PPM: &dznikasz na &e4s &7i tworzysz", "&8 » &dklona &7biegnącego prosto przed siebie!"),
    KOSA("kosa", Material.NETHERITE_HOE, "&8&lKosa", 1, 60, 12.0, 1.0, "Czas wymiaru (s)", new String[]{"MENDING:1", "DURABILITY:3"},
            "&8 » &7Jest to przedmiot zdobyty podczas", "&8 » &fWydarzenia Halloweenowego 2026&7!", "&r", "&8 » &7Uderz gracza, a oboje trafiacie", "&8 » &7do &5innego wymiaru &7na &f12 sekund.", "&8 » &7Inni gracze znikają, a ty dostajesz", "&8 » &bszybkość&7, &epośpiech &7i &dregenerację&7!"),
    PIEKIELNY_MIECZ("piekielny_miecz", Material.NETHERITE_SWORD, "&c&lPiekielny miecz", 666, -1, 1.0, 0.5, "Obrażenia ognia (HP/s)", new String[]{"DURABILITY:5", "DAMAGE_ALL:6", "FIRE_ASPECT:2"},
            "&8 » &7Po uderzeniu przeciwnika podpalasz", "&8 » &7go &cpiekielnym ogniem&7, który", "&8 » &7ignoruje &fodporność na ogień&7!"),
    ANARCHICZNY_MIECZ("anarchiczny_miecz", Material.NETHERITE_SWORD, "&4Anarchiczny miecz", 0, -1, -1.0, 1.0, "", new String[]{"FIRE_ASPECT:2", "DAMAGE_ALL:6"}),
    ANARCHICZNY_KILOF("anarchiczny_kilof", Material.NETHERITE_PICKAXE, "&4Anarchiczny kilof", 0, -1, -1.0, 1.0, "", new String[]{"DIG_SPEED:10", "LOOT_BONUS_BLOCKS:5", "DURABILITY:5"}),
    ANARCHICZNY_HELM_2("anarchiczny_helm_2", Material.NETHERITE_HELMET, "&4Anarchiczny hełm II", 1, -1, -1.0, 1.0, "", new String[]{"PROTECTION_ENVIRONMENTAL:6", "DURABILITY:6"}),
    ANARCHICZNA_KLATA_2("anarchiczna_klata_2", Material.NETHERITE_CHESTPLATE, "&4Anarchiczna klata II", 1, -1, -1.0, 1.0, "", new String[]{"PROTECTION_ENVIRONMENTAL:6", "DURABILITY:6"}),
    ANARCHICZNE_SPODNIE_2("anarchiczne_spodnie_2", Material.NETHERITE_LEGGINGS, "&4Anarchiczne spodnie II", 1, -1, -1.0, 1.0, "", new String[]{"PROTECTION_ENVIRONMENTAL:6", "DURABILITY:6"}),
    ANARCHICZNE_BUTY_2("anarchiczne_buty_2", Material.NETHERITE_BOOTS, "&4Anarchiczne buty II", 1, -1, -1.0, 1.0, "", new String[]{"PROTECTION_ENVIRONMENTAL:6", "DURABILITY:6"});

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

    private static final Set<Ev> NOT_UNBREAKABLE = EnumSet.of(EXCALIBUR, BOSKI_TOPOR, ROG_JEDNOROZCA, KOSTKA_RUBIKA, BLOK_WIDMO, ROZGA, ZACZAROWANIE, CUDOWNA_LATARNIA, BALONIK_Z_HELEM, KREW_WAMPIRA, WZMOCNIONA_ELYTRA, PIEKIELNY_MIECZ, ANARCHICZNY_MIECZ, ANARCHICZNY_KILOF, ANARCHICZNY_HELM_2, ANARCHICZNA_KLATA_2, ANARCHICZNE_SPODNIE_2, ANARCHICZNE_BUTY_2);
    private static final Set<Ev> SHOW_ENCHANTS = EnumSet.of(EXCALIBUR, ANARCHICZNY_MIECZ, ANARCHICZNY_KILOF);
    private static final Set<Ev> TRIM = EnumSet.of(ANARCHICZNY_HELM_2, ANARCHICZNA_KLATA_2, ANARCHICZNE_SPODNIE_2, ANARCHICZNE_BUTY_2);

    public boolean unbreakable() {
        return !NOT_UNBREAKABLE.contains(this);
    }

    /** Przedmioty, ktorym nie chowamy enchantow w opisie. */
    public boolean showEnchants() {
        return SHOW_ENCHANTS.contains(this);
    }

    /** Czesci zbroi z wzorem (coast + ametyst). */
    public boolean armorTrim() {
        return TRIM.contains(this);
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

    /** Tekstura aktywnego balonika (base64) albo null. */
    public String activeSkin() {
        if (this == BALONIK_Z_HELEM) return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTFiZTQ0ZTg0ZjAxMmY0M2ZhODExNzI3ZDJkNzQ2YTEwYjc1ZGQ5MjQzNzZkZDgwZmJjYjE3NzY4M2QzNTNjZSJ9fX0=";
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
