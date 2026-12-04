package pl.eventowki;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EvokerFangs;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Mechaniki z oryginalnych konfiguracji (eve_info.zip), ktore potrzebuja wlasnego stanu. */
public class Mechanics implements Listener {

    private final AnarchiaEventowki pl;

    final NamespacedKey keyPouchId;
    private final NamespacedKey keyScaled;
    private final NamespacedKey keyWidmo;
    private final NamespacedKey keyFall;
    private final NamespacedKey keyClone;
    private final NamespacedKey keyFang;

    private final Map<UUID, Long> noGlideUntil = new HashMap<>();
    private final Map<UUID, Long> critUntil = new HashMap<>();
    private final Map<UUID, Long> carrotUntil = new HashMap<>();
    private final Map<UUID, Long> stunUntil = new HashMap<>();
    private final Set<UUID> lizakScaled = new HashSet<>();
    private final Set<UUID> repairing = new HashSet<>();
    private final Map<UUID, Double> elytraCharge = new HashMap<>();
    private final Map<UUID, Double> widmoOrig = new HashMap<>();
    private final Map<UUID, BossBar> widmoBars = new HashMap<>();
    private final Map<UUID, BossBar> curseBars = new HashMap<>();
    private final List<Cage> cages = new ArrayList<>();
    private final Map<String, Lantern> lanterns = new HashMap<>();
    private final Map<UUID, Dim> dims = new HashMap<>();
    private final Map<UUID, BukkitRunnable> fireTasks = new HashMap<>();

    private File pouchFile;
    private YamlConfiguration pouchData;
    private BukkitRunnable passiveTask;

    private static class Cage {
        final Location center;
        final double radius;
        final Set<String> shell = new HashSet<>();

        Cage(Location center, double radius) {
            this.center = center;
            this.radius = radius;
        }
    }

    private static class Dim {
        Player a;
        Player b;
        double cx;
        double cz;
        double cy;
        BossBar bar;
        BukkitRunnable task;
        boolean ended = false;
    }

    private static class Lantern {
        Location loc;
        BossBar bar;
        BukkitRunnable task;
        boolean ended = false;
    }

    static class PouchHolder implements InventoryHolder {
        final String id;
        Inventory inv;

        PouchHolder(String id) {
            this.id = id;
        }

        @Override
        public Inventory getInventory() {
            return inv;
        }
    }

    Mechanics(AnarchiaEventowki pl) {
        this.pl = pl;
        keyPouchId = new NamespacedKey(pl, "pouch");
        keyScaled = new NamespacedKey(pl, "scaled");
        keyWidmo = new NamespacedKey(pl, "widmo");
        keyFall = new NamespacedKey(pl, "fall");
        keyClone = new NamespacedKey(pl, "clone");
        keyFang = new NamespacedKey(pl, "fang");
        pouchFile = new File(pl.getDataFolder(), "pouches.yml");
        pouchData = YamlConfiguration.loadConfiguration(pouchFile);
    }

    // ================================================================ start / stop

    void start() {
        passiveTask = new BukkitRunnable() {
            @Override
            public void run() {
                double perSecond = pl.getConfig().getDouble("elytra.charge-per-second", 15.0);
                for (Player p : Bukkit.getOnlinePlayers()) {
                    UUID id = p.getUniqueId();
                    PlayerInventory inv = p.getInventory();

                    // Lizak: Sila I i zmniejszenie postaci podczas trzymania
                    Ev main = pl.idOf(inv.getItemInMainHand());
                    if (main == Ev.LIZAK) {
                        pl.eff(p, PotionEffectType.STRENGTH, 60, 0);
                        if (!lizakScaled.contains(id) && !carrotActive(p)) {
                            lizakScaled.add(id);
                            setScale(p, pl.valOf(Ev.LIZAK));
                        }
                    } else if (lizakScaled.contains(id)) {
                        lizakScaled.remove(id);
                        if (!carrotActive(p)) {
                            setScale(p, 1.0);
                        }
                    }

                    // Wzmocniona elytra: ladowanie podczas lotu
                    if (p.isGliding() && pl.idOf(inv.getChestplate()) == Ev.WZMOCNIONA_ELYTRA) {
                        double c = Math.min(100.0, elytraCharge.getOrDefault(id, 0.0) + perSecond * 0.5);
                        elytraCharge.put(id, c);
                        p.sendActionBar(Component.text("Wzmocniona elytra " + (int) c + "%",
                                c >= 100.0 ? NamedTextColor.GREEN : NamedTextColor.YELLOW));
                    }
                }
            }
        };
        passiveTask.runTaskTimer(pl, 10L, 10L);
    }

    void stop() {
        if (passiveTask != null) passiveTask.cancel();
        for (String key : new ArrayList<>(lanterns.keySet())) {
            endLantern(key, false);
        }
        for (Player p : Bukkit.getOnlinePlayers()) {
            restoreWidmo(p);
            if (p.getPersistentDataContainer().has(keyScaled, PersistentDataType.BYTE)) {
                setScale(p, 1.0);
            }
        }
        for (BossBar b : curseBars.values()) b.removeAll();
        for (Dim d : new ArrayList<>(new HashSet<>(dims.values()))) {
            endDimension(d);
        }
    }

    // ================================================================ skala postaci

    void setScale(Player p, double v) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                "attribute " + p.getName() + " minecraft:scale base set " + v);
        if (Math.abs(v - 1.0) < 0.001) {
            p.getPersistentDataContainer().remove(keyScaled);
        } else {
            p.getPersistentDataContainer().set(keyScaled, PersistentDataType.BYTE, (byte) 1);
        }
    }

    // ================================================================ Rog jednorozca

    void unicorn(final Player p) {
        if (pl.onCd(p, Ev.ROG_JEDNOROZCA)) return;
        if (p.isInsideVehicle()) {
            p.sendActionBar(Component.text("Jesteś już na wierzchowcu.", NamedTextColor.RED));
            return;
        }
        final int seconds = Math.max(1, (int) Math.round(pl.valOf(Ev.ROG_JEDNOROZCA)));
        final boolean destroy = pl.getConfig().getBoolean("unicorn.destroy-blocks", true);
        Location loc = p.getLocation();
        final Horse horse = loc.getWorld().spawn(loc, Horse.class, h -> {
            h.setAdult();
            h.setTamed(true);
            h.setOwner(p);
            h.setColor(Horse.Color.WHITE);
            h.setStyle(Horse.Style.NONE);
            h.getInventory().setSaddle(new ItemStack(Material.SADDLE));
            h.setMaxHealth(8.0);
            h.setHealth(8.0);
            h.customName(Component.text("Jednorożec", NamedTextColor.LIGHT_PURPLE));
        });
        pl.eff(horse, PotionEffectType.SPEED, seconds * 20 + 40, 3);
        horse.addPassenger(p);
        p.getWorld().playSound(loc, Sound.ENTITY_HORSE_BREATHE, 1f, 1.5f);

        new BukkitRunnable() {
            int t = 0;

            @Override
            public void run() {
                t += 2;
                boolean expired = t > seconds * 20;
                if (!horse.isValid() || horse.getPassengers().isEmpty() || expired) {
                    if (expired && p.isOnline()) {
                        pl.title(p, "", "&7Czas jednorożca &cminął&7!");
                    }
                    horse.eject();
                    horse.remove();
                    cancel();
                    return;
                }
                Location hl = horse.getLocation();
                Vector dir = hl.getDirection();
                dir.setY(0);
                if (dir.lengthSquared() > 0.01) dir.normalize();
                if (destroy) {
                    Block fb = hl.clone().add(dir.multiply(1.5)).getBlock();
                    for (int dx = -1; dx <= 1; dx++) {
                        for (int dy = 0; dy <= 2; dy++) {
                            for (int dz = -1; dz <= 1; dz++) {
                                Block b = fb.getRelative(dx, dy, dz);
                                Material m = b.getType();
                                if (!m.isAir() && m != Material.BEDROCK && m.getHardness() >= 0 && !isShell(b)) {
                                    b.setType(Material.AIR);
                                }
                            }
                        }
                    }
                }
                for (Entity n : horse.getNearbyEntities(1.6, 1.6, 1.6)) {
                    if (n instanceof Player o && o != p && !isStunned(o)) {
                        stun(o);
                    }
                }
            }
        }.runTaskTimer(pl, 0L, 2L);
    }

    private boolean isStunned(Player o) {
        Long u = stunUntil.get(o.getUniqueId());
        return u != null && u > System.currentTimeMillis();
    }

    private void stun(final Player o) {
        final int ticks = 60;
        stunUntil.put(o.getUniqueId(), System.currentTimeMillis() + ticks * 50L);
        pl.eff(o, PotionEffectType.SLOWNESS, ticks, 6);
        pl.eff(o, PotionEffectType.JUMP_BOOST, ticks, 250);
        o.setVelocity(new Vector(0, 0, 0));
        pl.title(o, "&c&lOGŁUSZONY!", "&7Jednorożec Cię staranował!");
        Bukkit.getScheduler().runTaskLater(pl, () -> {
            if (o.isOnline()) pl.title(o, "", "&aOgłuszenie minęło!");
        }, ticks);
    }

    // ================================================================ Sakiewka dropu

    private List<ItemStack> loadPouch(String id) {
        List<ItemStack> out = new ArrayList<>();
        List<?> raw = pouchData.getList(id + ".items");
        if (raw != null) {
            for (Object o : raw) {
                if (o instanceof ItemStack s) out.add(s);
            }
        }
        return out;
    }

    private void savePouch(String id, List<ItemStack> items) {
        pouchData.set(id + ".items", items);
        try {
            pouchData.save(pouchFile);
        } catch (IOException ex) {
            pl.getLogger().warning("Nie udało się zapisać pouches.yml: " + ex.getMessage());
        }
    }

    private ItemStack named(Material m, String name, String... lore) {
        ItemStack it = new ItemStack(m);
        ItemMeta meta = it.getItemMeta();
        meta.displayName(pl.legacy(name));
        if (lore.length > 0) {
            List<Component> l = new ArrayList<>();
            for (String s : lore) l.add(pl.legacy(s));
            meta.lore(l);
        }
        it.setItemMeta(meta);
        return it;
    }

    void openPouch(Player p, ItemStack item) {
        ItemMeta m = item.getItemMeta();
        String id = m.getPersistentDataContainer().get(keyPouchId, PersistentDataType.STRING);
        if (id == null) {
            id = UUID.randomUUID().toString();
            m.getPersistentDataContainer().set(keyPouchId, PersistentDataType.STRING, id);
            item.setItemMeta(m);
            p.getInventory().setItemInMainHand(item);
        }
        PouchHolder h = new PouchHolder(id);
        Inventory inv = Bukkit.createInventory(h, 54, pl.legacy("&8Sakiewka dropu"));
        h.inv = inv;
        refreshPouch(h);
        p.openInventory(inv);
        p.playSound(p.getLocation(), Sound.BLOCK_BARREL_OPEN, 1f, 1f);
    }

    private void refreshPouch(PouchHolder h) {
        Inventory inv = h.inv;
        inv.clear();
        List<ItemStack> items = loadPouch(h.id);
        for (int i = 0; i < items.size() && i < 45; i++) {
            inv.setItem(i, items.get(i));
        }
        ItemStack filler = named(Material.GRAY_STAINED_GLASS_PANE, "&7");
        for (int i = 45; i < 54; i++) inv.setItem(i, filler);
        inv.setItem(49, named(Material.LIME_DYE, "&aWypłać wszystko", "&8 » &7Kliknij, aby odebrać przedmioty!"));
        inv.setItem(53, named(Material.BARRIER, "&cWyjście", "&8 » &7Kliknij, aby zamknąć sakiewkę!"));
    }

    /** Po zabiciu gracza jego przedmioty trafiaja do sakiewki zabojcy (jesli ja ma w ekwipunku). */
    void pouchCollect(Player killer, List<ItemStack> drops) {
        if (drops.isEmpty()) return;
        ItemStack pouchItem = null;
        for (ItemStack s : killer.getInventory().getContents()) {
            if (pl.idOf(s) == Ev.SAKIEWKA_DROPU) {
                pouchItem = s;
                break;
            }
        }
        if (pouchItem == null) return;
        String id = pouchItem.getItemMeta().getPersistentDataContainer().get(keyPouchId, PersistentDataType.STRING);
        if (id == null) return;
        List<ItemStack> stored = loadPouch(id);
        int moved = 0;
        Iterator<ItemStack> it = drops.iterator();
        while (it.hasNext() && stored.size() < 45) {
            ItemStack d = it.next();
            if (d == null || d.getType().isAir()) continue;
            stored.add(d.clone());
            it.remove();
            moved++;
        }
        if (moved > 0) {
            savePouch(id, stored);
            killer.sendActionBar(Component.text("Dropy trafiły do sakiewki (" + moved + ")", NamedTextColor.GREEN));
        }
    }

    @EventHandler
    public void onPouchClick(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof PouchHolder h)) return;
        e.setCancelled(true);
        if (e.getClickedInventory() == null || e.getClickedInventory() != e.getView().getTopInventory()) return;
        if (!(e.getWhoClicked() instanceof Player p)) return;
        int slot = e.getSlot();
        if (slot == 49) {
            List<ItemStack> items = loadPouch(h.id);
            if (items.isEmpty()) return;
            for (ItemStack it : items) {
                pl.giveItem(p, it);
            }
            savePouch(h.id, new ArrayList<>());
            refreshPouch(h);
            pl.title(p, "&a&lSAKIEWKA DROPU", "&7Odebrałeś wszystkie dropy do &fEQ&7!");
            p.playSound(p.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1f, 1f);
        } else if (slot == 53) {
            p.closeInventory();
        }
    }

    @EventHandler
    public void onPouchDrag(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder() instanceof PouchHolder) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onPouchClose(InventoryCloseEvent e) {
        if (e.getInventory().getHolder() instanceof PouchHolder && e.getPlayer() instanceof Player p) {
            p.playSound(p.getLocation(), Sound.BLOCK_BARREL_CLOSE, 1f, 1f);
        }
    }

    // ================================================================ Wyrzutnia Hydro Klatki

    private Material cageMat(Material m) {
        String n = m.name();
        if (m.isAir() || m == Material.WATER || m == Material.LAVA) return Material.BLUE_GLAZED_TERRACOTTA;
        if (n.endsWith("_LEAVES")) return Material.BLUE_TERRACOTTA;
        if (n.endsWith("_LOG") || n.endsWith("_WOOD")) return Material.BUBBLE_CORAL_BLOCK;
        if (n.endsWith("_PLANKS")) return Material.PRISMARINE_BRICKS;
        if (m == Material.GRASS_BLOCK || m == Material.DIRT || m == Material.SAND || m == Material.GRAVEL) {
            return Material.LIGHT_BLUE_TERRACOTTA;
        }
        if (n.contains("STONE") || n.contains("DEEPSLATE") || n.endsWith("_ORE")) return Material.PRISMARINE;
        return Material.LIGHT_BLUE_TERRACOTTA;
    }

    void hydroCage(final Location loc) {
        final int radius = pl.getConfig().getInt("hydro-klatka.radius", 8);
        final int seconds = Math.max(1, (int) Math.round(pl.valOf(Ev.WYRZUTNIA_HYDRO_KLATKI)));
        final World w = loc.getWorld();
        for (Cage other : cages) {
            if (other.center.getWorld() == w && other.center.distanceSquared(loc) < 4) return;
        }
        final Cage cage = new Cage(loc.clone(), radius);
        final List<BlockState> saved = new ArrayList<>();
        int cx = loc.getBlockX();
        int cy = loc.getBlockY();
        int cz = loc.getBlockZ();
        for (int dx = -radius - 1; dx <= radius + 1; dx++) {
            for (int dy = -radius - 1; dy <= radius + 1; dy++) {
                for (int dz = -radius - 1; dz <= radius + 1; dz++) {
                    double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (d > radius) continue;
                    boolean outer = d >= radius - 1.0;
                    int y = cy + dy;
                    if (y < w.getMinHeight() || y >= w.getMaxHeight()) continue;
                    Block b = w.getBlockAt(cx + dx, y, cz + dz);
                    Material orig = b.getType();
                    if (!orig.isAir() && orig.getHardness() < 0) continue;
                    // wnetrze: zamieniamy wszystkie bloki, powietrze zostaje; powloka: takze powietrze
                    if (!outer && orig.isAir()) continue;
                    BlockState st = b.getState();
                    if (st instanceof InventoryHolder) continue;   // skrzynki, piece itp. zostaja bez zmian
                    saved.add(st);
                    if (outer) cage.shell.add(blockKey(b));
                    b.setType(cageMat(orig), false);
                }
            }
        }
        cages.add(cage);
        pl.pendingRestores.add(saved);
        w.playSound(loc, Sound.BLOCK_CONDUIT_ACTIVATE, 1f, 1f);
        Bukkit.getScheduler().runTaskLater(pl, () -> {
            for (BlockState s : saved) {
                s.update(true, false);
            }
            pl.pendingRestores.remove(saved);
            cages.remove(cage);
            w.playSound(loc, Sound.BLOCK_CONDUIT_DEACTIVATE, 1f, 1f);
        }, seconds * 20L);
    }

    private String blockKey(Block b) {
        return b.getWorld().getName() + ":" + b.getX() + ":" + b.getY() + ":" + b.getZ();
    }

    /** Czy ten blok to powloka aktywnej Hydro Klatki (nie mozna go zniszczyc). */
    boolean isShell(Block b) {
        if (cages.isEmpty()) return false;
        String k = blockKey(b);
        for (Cage c : cages) {
            if (c.shell.contains(k)) return true;
        }
        return false;
    }

    private Cage cageAt(Location l) {
        if (l == null || l.getWorld() == null) return null;
        for (Cage c : cages) {
            if (c.center.getWorld() == l.getWorld() && c.center.distanceSquared(l) <= c.radius * c.radius) {
                return c;
            }
        }
        return null;
    }

    boolean cageBlocksPlace(BlockPlaceEvent e) {
        if (cageAt(e.getBlock().getLocation()) != null) {
            e.setCancelled(true);
            pl.title(e.getPlayer(), "", "&cNie możesz stawiać bloków w Hydro Klatce!");
            return true;
        }
        return false;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        Location bl = e.getBlock().getLocation();
        if (isShell(e.getBlock())) {
            e.setCancelled(true);
            pl.title(e.getPlayer(), "", "&cNie możesz zniszczyć granicy podwodnej klatki!");
            return;
        }
        String key = key(bl);
        if (lanterns.containsKey(key)) {
            e.setDropItems(false);
            endLantern(key, true);
        }
    }

    @EventHandler
    public void onExplodeEntity(EntityExplodeEvent e) {
        e.blockList().removeIf(b -> isShell(b));
    }

    @EventHandler
    public void onExplodeBlock(BlockExplodeEvent e) {
        e.blockList().removeIf(b -> isShell(b));
    }

    @EventHandler
    public void onTeleport(PlayerTeleportEvent e) {
        Player p = e.getPlayer();
        Dim dm = dims.get(p.getUniqueId());
        if (dm != null && e.getTo() != null && !insideDim(dm, e.getTo())) {
            e.setCancelled(true);
            pl.title(p, "", "&cNie możesz uciec z &5innego wymiaru&c!");
            return;
        }
        if (e.getTo() != null && cageAt(e.getTo()) != null && cageAt(e.getFrom()) == null) {
            e.setCancelled(true);
            pl.title(p, "", "&cNie można się teleportować do Hydro Klatki!");
            return;
        }
        if (carrotUntil.containsKey(p.getUniqueId())) {
            endCarrot(p);
        }
    }

    // ================================================================ Cudowna Latarnia

    private String key(Location l) {
        return l.getWorld().getName() + ":" + l.getBlockX() + ":" + l.getBlockY() + ":" + l.getBlockZ();
    }

    void placeLantern(BlockPlaceEvent e) {
        Player p = e.getPlayer();
        final Location loc = e.getBlock().getLocation();
        for (Lantern other : lanterns.values()) {
            if (other.loc.getWorld() == loc.getWorld() && other.loc.distanceSquared(loc) < 25) {
                e.setCancelled(true);
                pl.title(p, "", "&cW tym miejscu jest już aktywna &4latarnia&c!");
                return;
            }
        }
        if (pl.onCd(p, Ev.CUDOWNA_LATARNIA)) {
            e.setCancelled(true);
            return;
        }
        final String key = key(loc);
        final int total = Math.max(1, (int) Math.round(pl.valOf(Ev.CUDOWNA_LATARNIA)));
        final double radius = pl.getConfig().getInt("latarnia.radius", 30);
        final Lantern l = new Lantern();
        l.loc = loc;
        l.bar = Bukkit.createBossBar(pl.color("&5Cudowna Latarnia aktywna! &8(&d" + total + "s&8)"),
                BarColor.PINK, BarStyle.SEGMENTED_10);
        lanterns.put(key, l);
        pl.title(p, "", "&5Cudowna Latarnia! Aktywowana na &d" + total + " sekund&7!");
        l.task = new BukkitRunnable() {
            int left = total;

            @Override
            public void run() {
                if (l.ended) {
                    cancel();
                    return;
                }
                if (left <= 0 || loc.getBlock().getType() != Material.BEACON) {
                    endLantern(key, left > 0);
                    cancel();
                    return;
                }
                for (Player o : loc.getWorld().getPlayers()) {
                    if (o.getLocation().distanceSquared(loc) <= radius * radius) {
                        l.bar.addPlayer(o);
                        if (!o.hasPotionEffect(PotionEffectType.REGENERATION)) pl.eff(o, PotionEffectType.REGENERATION, 400, 4);
                        if (!o.hasPotionEffect(PotionEffectType.ABSORPTION)) pl.eff(o, PotionEffectType.ABSORPTION, 200, 5);
                        if (!o.hasPotionEffect(PotionEffectType.STRENGTH)) pl.eff(o, PotionEffectType.STRENGTH, 200, 1);
                    } else {
                        l.bar.removePlayer(o);
                    }
                }
                l.bar.setTitle(pl.color("&5Cudowna Latarnia aktywna! &8(&d" + left + "s&8)"));
                l.bar.setProgress(Math.max(0.0, Math.min(1.0, (double) left / total)));
                left--;
            }
        };
        l.task.runTaskTimer(pl, 20L, 20L);
    }

    private void endLantern(String key, boolean destroyed) {
        Lantern l = lanterns.remove(key);
        if (l == null) return;
        l.ended = true;
        if (l.task != null) l.task.cancel();
        l.bar.removeAll();
        double r = pl.getConfig().getInt("latarnia.radius", 30);
        for (Player o : l.loc.getWorld().getPlayers()) {
            if (o.getLocation().distanceSquared(l.loc) <= r * r) {
                o.removePotionEffect(PotionEffectType.REGENERATION);
                o.removePotionEffect(PotionEffectType.ABSORPTION);
                o.removePotionEffect(PotionEffectType.STRENGTH);
                if (destroyed) pl.title(o, "", "&cFontanna została zniszczona!");
            }
        }
        if (!destroyed && l.loc.getBlock().getType() == Material.BEACON) {
            l.loc.getBlock().setType(Material.AIR);
        }
    }

    // ================================================================ Blok widmo

    boolean widmo(Player p, Location loc) {
        if (pl.onCd(p, Ev.BLOK_WIDMO)) return false;
        int hearts = (int) Math.round(pl.valOf(Ev.BLOK_WIDMO));
        int duration = pl.getConfig().getInt("widmo.duration", 150);
        double radius = pl.getConfig().getInt("widmo.radius", 20);
        World w = loc.getWorld();
        w.playSound(loc, Sound.BLOCK_SCULK_SHRIEKER_SHRIEK, 1f, 1f);
        pl.title(p, "", "&cPostawiłeś blok widmo");
        for (Player o : w.getPlayers()) {
            if (o == p) continue;
            if (o.getLocation().distanceSquared(loc) > radius * radius) continue;
            applyWidmo(o, hearts, duration);
        }
        return true;
    }

    private String fmtTime(int s) {
        return String.format(Locale.ROOT, "%d:%02d", s / 60, s % 60);
    }

    private void applyWidmo(final Player o, int hearts, final int duration) {
        final UUID id = o.getUniqueId();
        if (widmoOrig.containsKey(id)) return;
        double orig = o.getMaxHealth();
        widmoOrig.put(id, orig);
        o.getPersistentDataContainer().set(keyWidmo, PersistentDataType.DOUBLE, orig);
        double nm = Math.max(2.0, orig - hearts * 2.0);
        o.setMaxHealth(nm);
        if (o.getHealth() > nm) o.setHealth(nm);
        final BossBar bar = Bukkit.createBossBar(
                pl.color("&cBlok widmo: &fPosiadasz obniżony limit serc przez " + fmtTime(duration) + "!"),
                BarColor.PURPLE, BarStyle.SOLID);
        bar.addPlayer(o);
        widmoBars.put(id, bar);
        pl.title(o, "&cBLOK WIDMO", "&7Coś się dzieje z twoim zdrowiem...");
        new BukkitRunnable() {
            int left = duration;

            @Override
            public void run() {
                if (!o.isOnline() || !widmoOrig.containsKey(id)) {
                    cancel();
                    return;
                }
                if (left <= 0) {
                    restoreWidmo(o);
                    cancel();
                    return;
                }
                bar.setTitle(pl.color("&cBlok widmo: &fPosiadasz obniżony limit serc przez " + fmtTime(left) + "!"));
                bar.setProgress(Math.max(0.0, Math.min(1.0, (double) left / duration)));
                left--;
            }
        }.runTaskTimer(pl, 0L, 20L);
    }

    private void restoreWidmo(Player o) {
        UUID id = o.getUniqueId();
        Double orig = widmoOrig.remove(id);
        if (orig == null) {
            orig = o.getPersistentDataContainer().get(keyWidmo, PersistentDataType.DOUBLE);
        }
        if (orig != null) {
            o.setMaxHealth(orig);
            pl.title(o, "", "&aLimit serc został przywrócony!");
        }
        o.getPersistentDataContainer().remove(keyWidmo);
        BossBar bar = widmoBars.remove(id);
        if (bar != null) bar.removeAll();
    }

    // ================================================================ Balonik z helem

    void balloon(Player p) {
        if (pl.onCd(p, Ev.BALONIK_Z_HELEM)) return;
        pl.consumeOne(p);
        final int pop = Math.max(1, (int) Math.round(pl.valOf(Ev.BALONIK_Z_HELEM)));
        final double speed = pl.getConfig().getDouble("balonik.speed-blocks-per-second", 3.0);
        final double step = speed * 4.0 / 20.0;
        Location start = p.getLocation().add(0, 2.5, 0);
        final World w = start.getWorld();
        ItemStack head = pl.headFromBase64(Ev.BALONIK_Z_HELEM.activeSkin());
        final ArmorStand stand = w.spawn(start, ArmorStand.class, a -> {
            a.setInvisible(true);
            a.setGravity(false);
            a.setMarker(true);
            a.setInvulnerable(true);
        });
        stand.getEquipment().setHelmet(head);
        new BukkitRunnable() {
            double risen = 0;

            @Override
            public void run() {
                if (!stand.isValid()) {
                    cancel();
                    return;
                }
                Location l = stand.getLocation();
                if (risen >= pop || l.getY() >= w.getMaxHeight() - 3) {
                    w.spawnParticle(Particle.CLOUD, l, 30, 0.3, 0.3, 0.3, 0.05);
                    stand.remove();
                    cancel();
                    return;
                }
                Block base = l.getBlock();
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = 0; dy <= 2; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            Block b = base.getRelative(dx, dy, dz);
                            Material t = b.getType();
                            if (!t.isAir() && t != Material.BEDROCK && t.getHardness() >= 0 && !isShell(b)) {
                                b.setType(Material.AIR);
                            }
                        }
                    }
                }
                stand.teleport(l.add(0, step, 0));
                risen += step;
            }
        }.runTaskTimer(pl, 0L, 4L);
    }

    // ================================================================ Super Nieskonczona Marchewka

    private boolean carrotActive(Player p) {
        Long u = carrotUntil.get(p.getUniqueId());
        return u != null && u > System.currentTimeMillis();
    }

    double critMultiplier(Player p) {
        Long u = critUntil.get(p.getUniqueId());
        if (u != null && u > System.currentTimeMillis()) {
            return pl.getConfig().getDouble("marchewka.crit-multiplier", 1.5);
        }
        return 1.0;
    }

    void carrot(final Player p) {
        if (pl.onCd(p, Ev.SUPER_MARCHEWKA)) return;
        final int seconds = Math.max(1, (int) Math.round(pl.valOf(Ev.SUPER_MARCHEWKA)));
        final UUID id = p.getUniqueId();
        final long until = System.currentTimeMillis() + seconds * 1000L;
        carrotUntil.put(id, until);
        critUntil.put(id, until);
        setScale(p, pl.getConfig().getDouble("marchewka.scale", 2.0));
        pl.eff(p, PotionEffectType.SLOWNESS, seconds * 20, 1);
        pl.eff(p, PotionEffectType.RESISTANCE, seconds * 20, 2);
        pl.title(p, "&6&lSUPER NIESKOŃCZONA MARCHEWKA", "&aAktywowana na " + seconds + " sekund!");
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 0.8f);
        Bukkit.getScheduler().runTaskLater(pl, () -> {
            Long u = carrotUntil.get(id);
            if (u != null && u.longValue() == until) {
                endCarrot(p);
            }
        }, seconds * 20L);
    }

    private void endCarrot(Player p) {
        UUID id = p.getUniqueId();
        if (carrotUntil.remove(id) == null) return;
        critUntil.remove(id);
        double target = lizakScaled.contains(id) ? pl.valOf(Ev.LIZAK) : 1.0;
        setScale(p, target);
        if (p.isOnline()) pl.title(p, "", "&7Działanie marchewki &cminęło&7!");
    }

    // ================================================================ Wata cukrowa

    void wata(final Player p) {
        final UUID id = p.getUniqueId();
        if (repairing.contains(id)) {
            pl.title(p, "&cUmiejętność w odnowieniu", "&7Wata cukrowa już działa!");
            return;
        }
        ItemStack[] armor = p.getInventory().getArmorContents();
        int best = -1;
        int bestDmg = 0;
        for (int i = 0; i < armor.length; i++) {
            ItemStack a = armor[i];
            if (a == null || a.getType().isAir()) continue;
            ItemMeta m = a.getItemMeta();
            if (m instanceof org.bukkit.inventory.meta.Damageable dm && dm.getDamage() > bestDmg) {
                best = i;
                bestDmg = dm.getDamage();
            }
        }
        if (best < 0) {
            pl.title(p, "", "&7Nie masz na sobie &cżadnej&7 zbroi do naprawy!");
            p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return;
        }
        final int slot = best;
        final int seconds = Math.max(1, (int) Math.round(pl.valOf(Ev.WATA_CUKROWA)));
        final String itemName = armor[best].getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
        pl.consumeOne(p);
        repairing.add(id);
        final BossBar bar = Bukkit.createBossBar(pl.color("&dWata cukrowa &8| &7Naprawa: &f" + itemName),
                BarColor.PINK, BarStyle.SEGMENTED_10);
        bar.addPlayer(p);
        pl.title(p, "&dWata cukrowa", "&7Rozpoczęto naprawę: &f" + itemName);
        new BukkitRunnable() {
            int t = 0;

            @Override
            public void run() {
                t += 2;
                if (!p.isOnline()) {
                    bar.removeAll();
                    repairing.remove(id);
                    cancel();
                    return;
                }
                bar.setProgress(Math.min(1.0, t / (seconds * 20.0)));
                if (t >= seconds * 20) {
                    ItemStack[] cur = p.getInventory().getArmorContents();
                    ItemStack a = cur[slot];
                    if (a != null && !a.getType().isAir()) {
                        ItemMeta m = a.getItemMeta();
                        if (m instanceof org.bukkit.inventory.meta.Damageable dm) {
                            dm.setDamage(0);
                            a.setItemMeta(m);
                        }
                    }
                    p.getInventory().setArmorContents(cur);
                    pl.title(p, "&aNaprawiono!", "&7Element: &f" + itemName);
                    p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
                    bar.removeAll();
                    repairing.remove(id);
                    cancel();
                }
            }
        }.runTaskTimer(pl, 0L, 2L);
    }

    // ================================================================ Rozdzka iluzjonisty

    private Location groundAt(Location l) {
        World w = l.getWorld();
        int x = l.getBlockX();
        int z = l.getBlockZ();
        int y0 = l.getBlockY();
        for (int y = y0 + 2; y >= y0 - 3; y--) {
            Block b = w.getBlockAt(x, y, z);
            if (b.getType().isSolid() && !w.getBlockAt(x, y + 1, z).getType().isSolid()) {
                return new Location(w, x + 0.5, y + 1, z + 0.5);
            }
        }
        return null;
    }

    /** LPM: 3 fale Szczek Evokera na wprost. */
    void illusionistFangs(final Player p) {
        final Ev ev = Ev.ROZDZKA_ILUZJONISTY;
        int cdSeconds = Math.max(1, (int) Math.round(pl.valOf(ev)));
        if (pl.onCooldown(p, "lpm:" + ev.id, cdSeconds)) return;
        final int waves = pl.getConfig().getInt("iluzjonista.waves", 3);
        final double gap = pl.getConfig().getDouble("iluzjonista.distance-between-waves", 2.0);
        final int delay = pl.getConfig().getInt("iluzjonista.delay-between-waves", 5);
        Vector dir = p.getLocation().getDirection();
        dir.setY(0);
        if (dir.lengthSquared() < 0.01) dir = new Vector(0, 0, 1);
        dir.normalize();
        final Vector fd = dir;
        final Vector side = new Vector(-fd.getZ(), 0, fd.getX());
        final Location base = p.getLocation();
        final World w = p.getWorld();
        for (int wv = 0; wv < waves; wv++) {
            final int wave = wv;
            Bukkit.getScheduler().runTaskLater(pl, () -> {
                for (int k = -1; k <= 1; k++) {
                    Location l = base.clone().add(fd.clone().multiply(gap * (wave + 1))).add(side.clone().multiply(k));
                    Location g = groundAt(l);
                    if (g == null) continue;
                    w.spawn(g, EvokerFangs.class, f -> {
                        f.setOwner(p);
                        f.getPersistentDataContainer().set(keyFang, PersistentDataType.BYTE, (byte) 1);
                    });
                }
            }, (long) wave * delay);
        }
        w.playSound(p.getLocation(), Sound.ENTITY_ILLUSIONER_CAST_SPELL, 1f, 1f);
        pl.title(p, "", "&aSzczęki Evokera&7 zostały &aaktywowane&7!");
    }

    /** Szczeki zadaja stale obrazenia (ignoruja zbroje i odpornosci). */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFangDamage(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof EvokerFangs f)) return;
        if (!f.getPersistentDataContainer().has(keyFang, PersistentDataType.BYTE)) return;
        if (f.getOwner() != null && f.getOwner().equals(e.getEntity())) {
            e.setCancelled(true);
            return;
        }
        double dmg = pl.getConfig().getDouble("iluzjonista.fangs-damage", 8.0);
        for (EntityDamageEvent.DamageModifier mod : EntityDamageEvent.DamageModifier.values()) {
            if (mod != EntityDamageEvent.DamageModifier.BASE && e.isApplicable(mod)) {
                e.setDamage(mod, 0.0);
            }
        }
        e.setDamage(dmg);
    }

    /** PPM: znikasz na kilka sekund i tworzysz klona biegnacego prosto przed siebie. */
    void illusionistClone(final Player p) {
        if (pl.onCd(p, Ev.ROZDZKA_ILUZJONISTY)) return;
        final int invis = pl.getConfig().getInt("iluzjonista.invisibility-seconds", 4);
        final int runSeconds = pl.getConfig().getInt("iluzjonista.clone-run-seconds", 4);
        final double speed = pl.getConfig().getDouble("iluzjonista.clone-speed", 0.3);
        final World w = p.getWorld();

        final ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta sm = (SkullMeta) head.getItemMeta();
        sm.setOwningPlayer(p);
        head.setItemMeta(sm);
        final ItemStack[] armor = p.getInventory().getArmorContents().clone();
        final ArmorStand stand = w.spawn(p.getLocation(), ArmorStand.class, a -> {
            a.setArms(true);
            a.setBasePlate(false);
            a.setGravity(false);
            a.customName(Component.text(p.getName()));
            a.setCustomNameVisible(true);
            a.getPersistentDataContainer().set(keyClone, PersistentDataType.BYTE, (byte) 1);
        });
        stand.getEquipment().setArmorContents(armor);
        stand.getEquipment().setHelmet(head);
        stand.getEquipment().setHelmetDropChance(0f);
        stand.getEquipment().setChestplateDropChance(0f);
        stand.getEquipment().setLeggingsDropChance(0f);
        stand.getEquipment().setBootsDropChance(0f);

        Vector d0 = p.getLocation().getDirection();
        d0.setY(0);
        if (d0.lengthSquared() < 0.01) d0 = new Vector(0, 0, 1);
        d0.normalize();
        final Vector dir = d0;

        // zniknięcie
        pl.eff(p, PotionEffectType.INVISIBILITY, invis * 20, 0);
        for (Player o : Bukkit.getOnlinePlayers()) {
            if (o != p) o.hidePlayer(pl, p);
        }
        w.spawnParticle(Particle.CLOUD, p.getLocation().add(0, 1, 0), 40, 0.5, 0.8, 0.5, 0.05);
        w.playSound(p.getLocation(), Sound.ENTITY_ILLUSIONER_PREPARE_BLINDNESS, 1f, 1.2f);
        pl.title(p, "", "&aZniknięcie &7zostało &aaktywowane&7!");
        Bukkit.getScheduler().runTaskLater(pl, () -> {
            for (Player o : Bukkit.getOnlinePlayers()) {
                if (o != p) o.showPlayer(pl, p);
            }
            if (p.isOnline()) pl.title(p, "", "&cZnowu jesteś widoczny!");
        }, invis * 20L);

        // bieg klona
        new BukkitRunnable() {
            int t = 0;

            @Override
            public void run() {
                t += 2;
                if (!stand.isValid()) {
                    cancel();
                    return;
                }
                if (t > runSeconds * 20) {
                    w.spawnParticle(Particle.CLOUD, stand.getLocation().add(0, 1, 0), 20, 0.3, 0.5, 0.3, 0.05);
                    stand.remove();
                    cancel();
                    return;
                }
                Location next = stand.getLocation().add(dir.clone().multiply(speed * 2));
                Block feet = next.getBlock();
                boolean blocked = false;
                if (feet.getType().isSolid()) {
                    if (!feet.getRelative(BlockFace.UP).getType().isSolid()) {
                        next.add(0, 1, 0);
                    } else {
                        blocked = true;
                    }
                } else if (!feet.getRelative(BlockFace.DOWN).getType().isSolid()) {
                    next.add(0, -1, 0);
                }
                double swing = Math.sin((t / 2) * 0.9) * 0.9;
                stand.setRightArmPose(new EulerAngle(swing, 0, 0));
                stand.setLeftArmPose(new EulerAngle(-swing, 0, 0));
                stand.setRightLegPose(new EulerAngle(-swing, 0, 0));
                stand.setLeftLegPose(new EulerAngle(swing, 0, 0));
                if (!blocked) {
                    next.setDirection(dir);
                    stand.teleport(next);
                }
            }
        }.runTaskTimer(pl, 2L, 2L);
    }

    // ================================================================ Kosa: inny wymiar

    private boolean insideDim(Dim d, Location l) {
        return Math.abs(l.getX() - d.cx) <= 5.6 && Math.abs(l.getZ() - d.cz) <= 5.6;
    }

    void dimension(final Player attacker, final Player victim) {
        if (dims.containsKey(attacker.getUniqueId()) || dims.containsKey(victim.getUniqueId())) return;
        final int seconds = Math.max(1, (int) Math.round(pl.valOf(Ev.KOSA)));
        final double half = pl.getConfig().getInt("kosa.size", 11) / 2.0 - 0.1;
        final Dim d = new Dim();
        d.a = attacker;
        d.b = victim;
        Location c = attacker.getLocation();
        d.cx = c.getBlockX() + 0.5;
        d.cz = c.getBlockZ() + 0.5;
        d.cy = c.getY();
        d.bar = Bukkit.createBossBar(pl.color("&5&lInny wymiar &8| &7Powrót za &f" + seconds + "s&7!"),
                BarColor.PURPLE, BarStyle.SEGMENTED_12);
        d.bar.addPlayer(attacker);
        d.bar.addPlayer(victim);
        dims.put(attacker.getUniqueId(), d);
        dims.put(victim.getUniqueId(), d);

        // inni gracze znikaja (dla pary i dla nich)
        for (Player o : Bukkit.getOnlinePlayers()) {
            if (o == attacker || o == victim) continue;
            o.hidePlayer(pl, attacker);
            o.hidePlayer(pl, victim);
            attacker.hidePlayer(pl, o);
            victim.hidePlayer(pl, o);
        }
        pl.eff(attacker, PotionEffectType.SPEED, seconds * 20, 0);
        pl.eff(attacker, PotionEffectType.REGENERATION, seconds * 20, 0);
        pl.eff(attacker, PotionEffectType.HASTE, seconds * 20, 0);
        attacker.getWorld().playSound(attacker.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 0.6f);

        d.task = new BukkitRunnable() {
            int t = 0;

            @Override
            public void run() {
                t += 2;
                if (d.ended || !attacker.isOnline() || !victim.isOnline() || t >= seconds * 20) {
                    endDimension(d);
                    cancel();
                    return;
                }
                for (Player pp : new Player[]{attacker, victim}) {
                    Location l = pp.getLocation();
                    double nx = Math.max(d.cx - half, Math.min(d.cx + half, l.getX()));
                    double nz = Math.max(d.cz - half, Math.min(d.cz + half, l.getZ()));
                    if (nx != l.getX() || nz != l.getZ()) {
                        pp.teleport(new Location(l.getWorld(), nx, l.getY(), nz, l.getYaw(), l.getPitch()));
                        pp.sendActionBar(Component.text("Nie możesz uciec z innego wymiaru!", NamedTextColor.RED));
                    }
                }
                if (t % 10 == 0) {
                    int left = (int) Math.ceil(seconds - t / 20.0);
                    d.bar.setTitle(pl.color("&5&lInny wymiar &8| &7Powrót za &f" + left + "s&7!"));
                    d.bar.setProgress(Math.max(0.0, Math.min(1.0, 1.0 - t / (seconds * 20.0))));
                }
                if (t % 6 == 0) {
                    borderParticles(attacker, d, half);
                    borderParticles(victim, d, half);
                }
            }
        };
        d.task.runTaskTimer(pl, 2L, 2L);
    }

    private void borderParticles(Player p, Dim d, double half) {
        for (double h = 0; h <= 3; h += 1.0) {
            for (double o = -half; o <= half; o += 1.5) {
                spawnEdge(p, d.cx + o, d.cy + h, d.cz - half);
                spawnEdge(p, d.cx + o, d.cy + h, d.cz + half);
                spawnEdge(p, d.cx - half, d.cy + h, d.cz + o);
                spawnEdge(p, d.cx + half, d.cy + h, d.cz + o);
            }
        }
    }

    private void spawnEdge(Player p, double x, double y, double z) {
        if (Math.abs(x - p.getLocation().getX()) > 8 || Math.abs(z - p.getLocation().getZ()) > 8) return;
        p.spawnParticle(Particle.PORTAL, x, y, z, 1, 0, 0, 0, 0);
    }

    private void endDimension(Dim d) {
        if (d.ended) return;
        d.ended = true;
        dims.remove(d.a.getUniqueId());
        dims.remove(d.b.getUniqueId());
        if (d.task != null) d.task.cancel();
        d.bar.removeAll();
        for (Player o : Bukkit.getOnlinePlayers()) {
            if (o == d.a || o == d.b) continue;
            o.showPlayer(pl, d.a);
            o.showPlayer(pl, d.b);
            d.a.showPlayer(pl, o);
            d.b.showPlayer(pl, o);
        }
        if (d.a.isOnline()) pl.title(d.a, "", "&5Inny wymiar &7dobiegł końca!");
        if (d.b.isOnline()) pl.title(d.b, "", "&5Inny wymiar &7dobiegł końca!");
    }

    @EventHandler
    public void onDimDeath(PlayerDeathEvent e) {
        Dim d = dims.get(e.getEntity().getUniqueId());
        if (d != null) endDimension(d);
    }

    // ================================================================ Piekielny miecz

    /** Piekielny ogien: obrazenia co sekunde, ktore ignoruja odpornosc na ogien. */
    void hellFire(Player att, final LivingEntity target) {
        final UUID id = target.getUniqueId();
        BukkitRunnable old = fireTasks.remove(id);
        if (old != null) old.cancel();
        final int total = 160;
        final double dps = pl.valOf(Ev.PIEKIELNY_MIECZ);
        target.setFireTicks(total);
        BukkitRunnable r = new BukkitRunnable() {
            int t = 0;

            @Override
            public void run() {
                t += 20;
                if (!target.isValid() || t > total) {
                    fireTasks.remove(id, this);
                    cancel();
                    return;
                }
                target.damage(dps);
                target.setFireTicks(Math.max(20, total - t));
                target.getWorld().spawnParticle(Particle.FLAME, target.getLocation().add(0, 1, 0), 8, 0.3, 0.5, 0.3, 0.02);
            }
        };
        fireTasks.put(id, r);
        r.runTaskTimer(pl, 20L, 20L);
    }

    // ================================================================ Totem ulaskawienia: efekty po wskrzeszeniu

    @EventHandler
    public void onResurrect(EntityResurrectEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        if (e.isCancelled()) return;
        if (pl.idOf(p.getInventory().getItemInMainHand()) != Ev.TOTEM
                && pl.idOf(p.getInventory().getItemInOffHand()) != Ev.TOTEM) return;
        Bukkit.getScheduler().runTaskLater(pl, () -> {
            p.removePotionEffect(PotionEffectType.REGENERATION);
            p.removePotionEffect(PotionEffectType.ABSORPTION);
            p.removePotionEffect(PotionEffectType.FIRE_RESISTANCE);
            pl.eff(p, PotionEffectType.REGENERATION, 100, 2);
            pl.eff(p, PotionEffectType.ABSORPTION, 100, 1);
            pl.eff(p, PotionEffectType.FIRE_RESISTANCE, 800, 0);
        }, 1L);
    }


    /** Klon znika po uderzeniu (bez dropu przedmiotow). */
    @EventHandler
    public void onCloneDamage(EntityDamageEvent e) {
        if (e.getEntity() instanceof ArmorStand s && s.getPersistentDataContainer().has(keyClone, PersistentDataType.BYTE)) {
            e.setCancelled(true);
            s.getWorld().spawnParticle(Particle.CLOUD, s.getLocation().add(0, 1, 0), 20, 0.3, 0.5, 0.3, 0.05);
            s.remove();
        }
    }

    @EventHandler
    public void onCloneManipulate(PlayerArmorStandManipulateEvent e) {
        if (e.getRightClicked().getPersistentDataContainer().has(keyClone, PersistentDataType.BYTE)) {
            e.setCancelled(true);
        }
    }

    // ================================================================ Wedka nielota + lot (elytra)

    boolean isCursed(Player p) {
        Long u = noGlideUntil.get(p.getUniqueId());
        return u != null && u > System.currentTimeMillis();
    }

    void curse(final Player victim, Player shooter) {
        final int dur = Math.max(1, Math.min(15, (int) Math.round(pl.valOf(Ev.WEDKA_NIELOTA))));
        final UUID id = victim.getUniqueId();
        noGlideUntil.put(id, System.currentTimeMillis() + dur * 1000L);
        victim.setGliding(false);
        pl.title(shooter, "&a&lZłapałeś gracza!", "&7Złapany gracz: &e" + victim.getName());
        pl.title(victim, "&c&lZłapany!", "&7Złapany przez: &e" + shooter.getName());
        BossBar old = curseBars.remove(id);
        if (old != null) old.removeAll();
        final BossBar bar = Bukkit.createBossBar(
                pl.color("&cPosiadasz klątwe! Nie możesz latać przez &e" + dur + "s&c!"),
                BarColor.RED, BarStyle.SOLID);
        bar.addPlayer(victim);
        curseBars.put(id, bar);
        // lot jest odcinany co tick, takze dziala tez na gracza, ktory juz leci na elytrze
        new BukkitRunnable() {
            @Override
            public void run() {
                Long until = noGlideUntil.get(id);
                if (!victim.isOnline() || until == null || until <= System.currentTimeMillis()) {
                    cancel();
                    return;
                }
                if (victim.isGliding()) {
                    victim.setGliding(false);
                }
            }
        }.runTaskTimer(pl, 0L, 1L);
        new BukkitRunnable() {
            int left = dur;

            @Override
            public void run() {
                if (!victim.isOnline() || left <= 0) {
                    bar.removeAll();
                    curseBars.remove(id, bar);
                    if (victim.isOnline()) pl.title(victim, "&c&lUwolniony!", "&7Klątwa została zdjęta!");
                    cancel();
                    return;
                }
                bar.setTitle(pl.color("&cPosiadasz klątwę! Nie możesz latać przez &e" + left + "s&c!"));
                bar.setProgress(Math.max(0.0, Math.min(1.0, (double) left / dur)));
                left--;
            }
        }.runTaskTimer(pl, 0L, 20L);
    }

    @EventHandler
    public void onGlide(EntityToggleGlideEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        if (e.isGliding()) {
            Long until = noGlideUntil.get(p.getUniqueId());
            if (until != null && until > System.currentTimeMillis()) {
                e.setCancelled(true);
                return;
            }
            return;
        }
        if (pl.idOf(p.getInventory().getChestplate()) != Ev.WZMOCNIONA_ELYTRA) return;
        final double charge = elytraCharge.getOrDefault(p.getUniqueId(), 0.0);
        Bukkit.getScheduler().runTaskLater(pl, () -> {
            if (p.isOnline() && p.isOnGround()) {
                if (charge >= 100.0) {
                    landing(p);
                }
                elytraCharge.put(p.getUniqueId(), 0.0);
            }
        }, 2L);
    }

    private void landing(Player p) {
        double dmg = pl.valOf(Ev.WZMOCNIONA_ELYTRA);
        World w = p.getWorld();
        Location c = p.getLocation();
        w.spawnParticle(Particle.CLOUD, c, 80, 2.5, 0.3, 2.5, 0.1);
        w.playSound(c, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1f, 0.8f);
        for (Entity n : p.getNearbyEntities(5, 3, 5)) {
            if (n instanceof Player o && o != p) {
                o.damage(dmg, p);
                Vector v = o.getLocation().toVector().subtract(c.toVector());
                v.setY(0);
                if (v.lengthSquared() < 0.01) v = new Vector(0.1, 0, 0.1);
                v.normalize().multiply(1.0).setY(0.5);
                o.setVelocity(v);
                p.sendMessage(pl.color("&7Zadałeś &f" + (dmg / 2.0) + " serc &7graczowi &f" + o.getName() + "&7!"));
            }
        }
        Block base = c.getBlock().getRelative(BlockFace.DOWN);
        for (int i = 0; i < 5; i++) {
            int dx = pl.random.nextInt(5) - 2;
            int dz = pl.random.nextInt(5) - 2;
            Block b = base.getRelative(dx, 0, dz);
            Material t = b.getType();
            if (t.isAir() || !t.isSolid()) continue;
            FallingBlock fb = w.spawnFallingBlock(b.getLocation().add(0.5, 1, 0.5), b.getBlockData());
            fb.setDropItem(false);
            fb.setHurtEntities(false);
            fb.getPersistentDataContainer().set(keyFall, PersistentDataType.BYTE, (byte) 1);
            fb.setVelocity(new Vector((pl.random.nextDouble() - 0.5) * 0.6, 0.6 + pl.random.nextDouble() * 0.4,
                    (pl.random.nextDouble() - 0.5) * 0.6));
        }
    }

    @EventHandler
    public void onFallingBlock(EntityChangeBlockEvent e) {
        if (e.getEntity() instanceof FallingBlock fb
                && fb.getPersistentDataContainer().has(keyFall, PersistentDataType.BYTE)) {
            e.setCancelled(true);
            fb.remove();
        }
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent e) {
        if (!e.isSneaking()) return;
        Player p = e.getPlayer();
        if (pl.idOf(p.getInventory().getChestplate()) != Ev.WZMOCNIONA_ELYTRA) return;
        Double c = elytraCharge.get(p.getUniqueId());
        if (c != null && c > 0) {
            elytraCharge.put(p.getUniqueId(), 0.0);
            pl.title(p, "", "&7Kliknąłeś &bSHIFT&7! Procenty elytry zostały wyczyszczone!");
        }
    }

    // ================================================================ wejscie / wyjscie

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        final Player p = e.getPlayer();
        Bukkit.getScheduler().runTaskLater(pl, () -> {
            if (!p.isOnline()) return;
            Double orig = p.getPersistentDataContainer().get(keyWidmo, PersistentDataType.DOUBLE);
            if (orig != null && !widmoOrig.containsKey(p.getUniqueId())) {
                p.setMaxHealth(orig);
                p.getPersistentDataContainer().remove(keyWidmo);
            }
            if (p.getPersistentDataContainer().has(keyScaled, PersistentDataType.BYTE)
                    && !lizakScaled.contains(p.getUniqueId()) && !carrotActive(p)) {
                setScale(p, 1.0);
            }
        }, 10L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        UUID id = p.getUniqueId();
        Dim dq = dims.get(id);
        if (dq != null) endDimension(dq);
        restoreWidmo(p);
        endCarrot(p);
        if (lizakScaled.remove(id)) {
            setScale(p, 1.0);
        }
        BossBar cb = curseBars.remove(id);
        if (cb != null) cb.removeAll();
        repairing.remove(id);
    }
}
