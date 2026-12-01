package pl.eventowki;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.DragonFireball;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class AnarchiaEventowki extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {

    /** Wszystkie eventowki. */
    public enum Ev {
        TOTEM("totem_ulaskawienia", Material.ECHO_SHARD, "Totem ułaskawienia", NamedTextColor.GOLD,
                "Chroni Twój sprzęt po śmierci.", "Zużywa się przy śmierci (wystarczy mieć w ekwipunku)."),
        CROWN("korona_anarchii", Material.GOLDEN_HELMET, "Korona ANARCHII", NamedTextColor.DARK_RED,
                "Załóż na głowę: stałe bonusy bojowe.", "Siła I, Odporność I, Szybkość I."),
        HELL_SWORD("piekielny_miecz", Material.NETHERITE_SWORD, "Piekielny miecz", NamedTextColor.RED,
                "Podpala trafionego przeciwnika.", "Zadaje dodatkowe obrażenia."),
        DRAGON_SWORD("smoczy_miecz", Material.DIAMOND_SWORD, "Smoczy miecz", NamedTextColor.LIGHT_PURPLE,
                "Trafienie nakłada Osłabienie i Blask.", "PPM: smocza kula ognia."),
        EXCALIBUR("excalibur", Material.NETHERITE_SWORD, "Excalibur", NamedTextColor.AQUA,
                "Ostrość rośnie z każdym zabitym graczem."),
        HELL_SHIELD("piekielna_tarcza", Material.SHIELD, "Piekielna tarcza", NamedTextColor.GOLD,
                "Odporność na ogień w ręce.", "Zablokowany atak podpala atakującego."),
        GRINCH_AXE("siekiera_grincha", Material.NETHERITE_AXE, "Siekiera Grincha", NamedTextColor.GREEN,
                "Spowalnia trafionego.", "Szansa na wytrącenie przedmiotu z jego ręki."),
        SCYTHE("kosa", Material.NETHERITE_HOE, "Kosa", NamedTextColor.DARK_PURPLE,
                "Obrażenia obszarowe wokół celu.", "Nakłada Withera."),
        UNICORN_HORN("rog_jednorozca", Material.GOAT_HORN, "Róg Jednorożca", NamedTextColor.LIGHT_PURPLE,
                "PPM: Szybkość, Regeneracja i Skok.", "Długi cooldown."),
        SURFER_ROD("wedka_surferka", Material.FISHING_ROD, "Wędka surferka", NamedTextColor.DARK_AQUA,
                "Zarzuć i zwiń: przyciąga Cię do haczyka."),
        ILLUSION_WAND("rozdzka_iluzjonisty", Material.BLAZE_ROD, "Różdżka iluzjonisty", NamedTextColor.BLUE,
                "PPM: skok do przodu, niewidzialność,", "oślepia graczy w pobliżu."),
        FOUNTAIN("legendarna_fontanna", Material.HEART_OF_THE_SEA, "Legendarna Fontanna", NamedTextColor.AQUA,
                "PPM: stawia fontannę, która leczy", "graczy w pobliżu przez kilkanaście sekund."),
        POUCH("sakiewka_dropu", Material.RABBIT_HIDE, "Sakiewka dropu", NamedTextColor.YELLOW,
                "PPM: otwórz i wylosuj nagrodę."),
        BOOK("ksiega_ulaskawienie", Material.BOOK, "Księga: Ułaskawienie", NamedTextColor.GOLD,
                "PPM: zużyj, aby zabezpieczyć sprzęt", "przy następnej śmierci.");

        final String id;
        final Material material;
        final String name;
        final TextColor color;
        final String[] lore;

        Ev(String id, Material material, String name, TextColor color, String... lore) {
            this.id = id;
            this.material = material;
            this.name = name;
            this.color = color;
            this.lore = lore;
        }
    }

    private NamespacedKey keyId;
    private NamespacedKey keyKills;
    private NamespacedKey keyPardon;
    private final Map<String, Long> cooldowns = new HashMap<>();
    private final Random random = new Random();
    private boolean aoeGuard = false;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        keyId = new NamespacedKey(this, "eventowka");
        keyKills = new NamespacedKey(this, "kills");
        keyPardon = new NamespacedKey(this, "pardon");

        Bukkit.getPluginManager().registerEvents(this, this);
        getCommand("eventowka").setExecutor(this);
        getCommand("eventowka").setTabCompleter(this);

        // pasywne efekty (korona, tarcza)
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    PlayerInventory inv = p.getInventory();
                    if (idOf(inv.getHelmet()) == Ev.CROWN) {
                        p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 60, 0, true, false, true));
                        p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 60, 0, true, false, true));
                        p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 0, true, false, true));
                    }
                    if (idOf(inv.getItemInMainHand()) == Ev.HELL_SHIELD || idOf(inv.getItemInOffHand()) == Ev.HELL_SHIELD) {
                        p.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 60, 0, true, false, true));
                    }
                }
            }
        }.runTaskTimer(this, 20L, 20L);
    }

    // ------------------------------------------------------------------ itemy

    public ItemStack create(Ev ev, int amount) {
        ItemStack item = new ItemStack(ev.material, Math.max(1, amount));
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(ev.name, ev.color, TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false));
        meta.setUnbreakable(true);
        meta.getPersistentDataContainer().set(keyId, PersistentDataType.STRING, ev.id);

        if (ev == Ev.EXCALIBUR) {
            int base = getConfig().getInt("excalibur.base-sharpness", 5);
            meta.addEnchant(Enchantment.SHARPNESS, base, true);
            meta.getPersistentDataContainer().set(keyKills, PersistentDataType.INTEGER, 0);
            meta.lore(excaliburLore(0, base));
        } else {
            List<Component> lore = new ArrayList<>();
            for (String line : ev.lore) {
                lore.add(Component.text(line, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            }
            lore.add(Component.text("EVENTÓWKA", NamedTextColor.DARK_GRAY, TextDecoration.BOLD)
                    .decoration(TextDecoration.ITALIC, false));
            meta.lore(lore);
        }
        item.setItemMeta(meta);
        return item;
    }

    private List<Component> excaliburLore(int kills, int level) {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.text("Ostrość rośnie z każdym zabitym graczem.", NamedTextColor.GRAY)
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("Zabici gracze: " + kills, NamedTextColor.YELLOW)
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("Ostrość: " + level, NamedTextColor.YELLOW)
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("EVENTÓWKA", NamedTextColor.DARK_GRAY, TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false));
        return lore;
    }

    public Ev idOf(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return null;
        String id = item.getItemMeta().getPersistentDataContainer().get(keyId, PersistentDataType.STRING);
        if (id == null) return null;
        for (Ev ev : Ev.values()) {
            if (ev.id.equals(id)) return ev;
        }
        return null;
    }

    private boolean onCooldown(Player p, Ev ev, int seconds) {
        String k = p.getUniqueId() + ":" + ev.id;
        long now = System.currentTimeMillis();
        Long until = cooldowns.get(k);
        if (until != null && until > now) {
            p.sendActionBar(Component.text("Odczekaj jeszcze " + ((until - now) / 1000 + 1) + "s", NamedTextColor.RED));
            return true;
        }
        cooldowns.put(k, now + seconds * 1000L);
        return false;
    }

    private void consumeOne(Player p) {
        ItemStack hand = p.getInventory().getItemInMainHand().clone();
        int left = hand.getAmount() - 1;
        if (left <= 0) {
            p.getInventory().setItemInMainHand(null);
        } else {
            hand.setAmount(left);
            p.getInventory().setItemInMainHand(hand);
        }
    }

    // ------------------------------------------------------------ walka

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onHit(EntityDamageByEntityEvent e) {
        if (aoeGuard) return;

        // Piekielna tarcza: zablokowany atak podpala atakujacego
        if (e.getEntity() instanceof Player victim && victim.isBlocking()) {
            if (idOf(victim.getInventory().getItemInMainHand()) == Ev.HELL_SHIELD
                    || idOf(victim.getInventory().getItemInOffHand()) == Ev.HELL_SHIELD) {
                Entity attacker = e.getDamager();
                if (attacker instanceof Projectile pr && pr.getShooter() instanceof Entity shooter) {
                    attacker = shooter;
                }
                attacker.setFireTicks(100);
            }
        }

        if (!(e.getDamager() instanceof Player att)) return;
        if (!(e.getEntity() instanceof LivingEntity target)) return;
        Ev held = idOf(att.getInventory().getItemInMainHand());
        if (held == null) return;

        switch (held) {
            case HELL_SWORD -> {
                target.setFireTicks(120);
                e.setDamage(e.getDamage() + 2.0);
            }
            case DRAGON_SWORD -> {
                target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 80, 1));
                target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 100, 0));
            }
            case GRINCH_AXE -> {
                target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 1));
                if (random.nextDouble() < 0.15 && target instanceof Player tp) {
                    ItemStack stolen = tp.getInventory().getItemInMainHand();
                    if (stolen != null && !stolen.getType().isAir()) {
                        tp.getWorld().dropItemNaturally(tp.getLocation(), stolen.clone());
                        tp.getInventory().setItemInMainHand(null);
                    }
                }
            }
            case SCYTHE -> {
                target.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 60, 0));
                double dmg = e.getDamage() * 0.5;
                aoeGuard = true;
                try {
                    for (Entity near : target.getNearbyEntities(3, 2, 3)) {
                        if (near instanceof LivingEntity le && near != att && !(near instanceof ArmorStand)) {
                            le.damage(dmg, att);
                        }
                    }
                } finally {
                    aoeGuard = false;
                }
            }
            default -> {
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(PlayerDeathEvent e) {
        Player p = e.getEntity();

        // Excalibur: licznik zabitych graczy
        Player killer = p.getKiller();
        if (killer != null) {
            ItemStack weapon = killer.getInventory().getItemInMainHand();
            if (idOf(weapon) == Ev.EXCALIBUR) {
                addKill(killer, weapon.clone());
            }
        }

        if (e.getKeepInventory()) return;

        // Totem ulaskawienia (zuzywa 1 szt. z dropow) albo Ksiega: Ulaskawienie
        boolean protect = false;
        Iterator<ItemStack> it = e.getDrops().iterator();
        while (it.hasNext()) {
            ItemStack d = it.next();
            if (idOf(d) == Ev.TOTEM) {
                if (d.getAmount() > 1) {
                    d.setAmount(d.getAmount() - 1);
                } else {
                    it.remove();
                }
                protect = true;
                break;
            }
        }
        if (!protect && p.getPersistentDataContainer().has(keyPardon, PersistentDataType.BYTE)) {
            p.getPersistentDataContainer().remove(keyPardon);
            protect = true;
        }
        if (!protect) return;

        // chroniony sprzet: zbroja, druga reka i hotbar
        PlayerInventory inv = p.getInventory();
        List<ItemStack> gear = new ArrayList<>(Arrays.asList(inv.getArmorContents()));
        gear.add(inv.getItemInOffHand());
        for (int i = 0; i < 9; i++) gear.add(inv.getItem(i));
        for (ItemStack s : gear) {
            if (s == null || s.getType().isAir()) continue;
            if (e.getDrops().remove(s)) {
                e.getItemsToKeep().add(s);
            }
        }
        p.sendMessage(Component.text("Ułaskawienie ochroniło Twój sprzęt!", NamedTextColor.GOLD));
    }

    private void addKill(Player p, ItemStack sword) {
        ItemMeta meta = sword.getItemMeta();
        int kills = meta.getPersistentDataContainer().getOrDefault(keyKills, PersistentDataType.INTEGER, 0) + 1;
        meta.getPersistentDataContainer().set(keyKills, PersistentDataType.INTEGER, kills);
        int level = Math.min(getConfig().getInt("excalibur.base-sharpness", 5) + kills,
                getConfig().getInt("excalibur.max-sharpness", 30));
        meta.addEnchant(Enchantment.SHARPNESS, level, true);
        meta.lore(excaliburLore(kills, level));
        sword.setItemMeta(meta);
        p.getInventory().setItemInMainHand(sword);
        p.sendMessage(Component.text("Excalibur: Ostrość " + level + " (zabici gracze: " + kills + ")", NamedTextColor.AQUA));
    }

    // ------------------------------------------------------------ PPM

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return;
        Action a = e.getAction();
        if (a != Action.RIGHT_CLICK_AIR && a != Action.RIGHT_CLICK_BLOCK) return;

        Player p = e.getPlayer();
        Ev ev = idOf(p.getInventory().getItemInMainHand());
        if (ev == null) return;

        switch (ev) {
            case DRAGON_SWORD -> {
                e.setCancelled(true);
                if (onCooldown(p, ev, getConfig().getInt("cooldowns.smoczy-miecz", 8))) return;
                p.launchProjectile(DragonFireball.class);
                p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_SHOOT, 1f, 1f);
            }
            case UNICORN_HORN -> {
                if (onCooldown(p, ev, getConfig().getInt("cooldowns.rog-jednorozca", 60))) return;
                p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 300, 1));
                p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 300, 1));
                p.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 300, 1));
                p.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, p.getLocation().add(0, 1, 0), 30, 0.5, 0.8, 0.5, 0.1);
            }
            case ILLUSION_WAND -> {
                e.setCancelled(true);
                if (onCooldown(p, ev, getConfig().getInt("cooldowns.rozdzka-iluzjonisty", 12))) return;
                blink(p);
            }
            case FOUNTAIN -> {
                e.setCancelled(true);
                Location loc = e.getClickedBlock() != null
                        ? e.getClickedBlock().getLocation().add(0.5, 1, 0.5)
                        : p.getLocation();
                consumeOne(p);
                spawnFountain(loc);
            }
            case POUCH -> {
                e.setCancelled(true);
                consumeOne(p);
                giveLoot(p);
            }
            case BOOK -> {
                e.setCancelled(true);
                if (p.getPersistentDataContainer().has(keyPardon, PersistentDataType.BYTE)) {
                    p.sendMessage(Component.text("Masz już aktywne ułaskawienie.", NamedTextColor.RED));
                    return;
                }
                consumeOne(p);
                p.getPersistentDataContainer().set(keyPardon, PersistentDataType.BYTE, (byte) 1);
                p.sendMessage(Component.text("Następna śmierć nie odbierze Ci sprzętu.", NamedTextColor.GOLD));
                p.getWorld().playSound(p.getLocation(), Sound.ITEM_TOTEM_USE, 0.6f, 1.2f);
            }
            default -> {
            }
        }
    }

    private void blink(Player p) {
        World w = p.getWorld();
        Location eye = p.getEyeLocation();
        Vector dir = eye.getDirection();
        double max = 8.0;
        RayTraceResult r = w.rayTraceBlocks(eye, dir, max, FluidCollisionMode.NEVER, true);
        double dist = max;
        if (r != null) {
            dist = Math.max(0, eye.toVector().distance(r.getHitPosition()) - 1.0);
        }
        // niewidzialnosc i oslepienie graczy w poblizu (przed teleportem)
        for (Player other : w.getPlayers()) {
            if (other != p && other.getLocation().distanceSquared(p.getLocation()) <= 36) {
                other.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 0));
            }
        }
        w.spawnParticle(Particle.PORTAL, p.getLocation().add(0, 1, 0), 40, 0.4, 0.8, 0.4, 0.5);
        Location dest = p.getLocation().add(dir.clone().multiply(dist));
        p.teleport(dest);
        p.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 60, 0));
        w.spawnParticle(Particle.PORTAL, dest.clone().add(0, 1, 0), 40, 0.4, 0.8, 0.4, 0.5);
        w.playSound(dest, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
    }

    private void spawnFountain(final Location loc) {
        final World w = loc.getWorld();
        final double radius = getConfig().getInt("fontanna.radius", 6);
        final int durationTicks = getConfig().getInt("fontanna.duration-seconds", 15) * 20;
        w.playSound(loc, Sound.BLOCK_BEACON_ACTIVATE, 1f, 1.4f);
        new BukkitRunnable() {
            int t = 0;

            @Override
            public void run() {
                t += 5;
                if (t > durationTicks) {
                    cancel();
                    return;
                }
                w.spawnParticle(Particle.SPLASH, loc.clone().add(0, 1.5, 0), 60, 0.4, 0.9, 0.4, 0.1);
                w.spawnParticle(Particle.HAPPY_VILLAGER, loc.clone().add(0, 1, 0), 6, radius / 2, 0.5, radius / 2, 0);
                for (Player pl : w.getPlayers()) {
                    if (pl.getLocation().distanceSquared(loc) <= radius * radius) {
                        pl.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 60, 1, true, true, true));
                    }
                }
            }
        }.runTaskTimer(this, 0L, 5L);
    }

    private void giveLoot(Player p) {
        List<String[]> rows = new ArrayList<>();
        int total = 0;
        for (String line : getConfig().getStringList("sakiewka.loot")) {
            String[] parts = line.split(":");
            if (parts.length < 4) continue;
            Material m = Material.matchMaterial(parts[0]);
            if (m == null) continue;
            try {
                total += Integer.parseInt(parts[3].trim());
            } catch (NumberFormatException ex) {
                continue;
            }
            rows.add(parts);
        }
        if (rows.isEmpty() || total <= 0) {
            p.sendMessage(Component.text("Sakiewka jest pusta (sprawdź config.yml).", NamedTextColor.RED));
            return;
        }
        int roll = random.nextInt(total);
        for (String[] r : rows) {
            roll -= Integer.parseInt(r[3].trim());
            if (roll < 0) {
                Material m = Material.matchMaterial(r[0]);
                int min = Integer.parseInt(r[1].trim());
                int max = Integer.parseInt(r[2].trim());
                int amount = min + (max > min ? random.nextInt(max - min + 1) : 0);
                ItemStack reward = new ItemStack(m, amount);
                Map<Integer, ItemStack> left = p.getInventory().addItem(reward);
                for (ItemStack l : left.values()) {
                    p.getWorld().dropItemNaturally(p.getLocation(), l);
                }
                p.sendMessage(Component.text("Z sakiewki wypadło: " + amount + "x " + m.name().toLowerCase(Locale.ROOT).replace('_', ' '),
                        NamedTextColor.YELLOW));
                p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1f, 1f);
                return;
            }
        }
    }

    // ------------------------------------------------------------ wedka

    @EventHandler
    public void onFish(PlayerFishEvent e) {
        Player p = e.getPlayer();
        if (idOf(p.getInventory().getItemInMainHand()) != Ev.SURFER_ROD
                && idOf(p.getInventory().getItemInOffHand()) != Ev.SURFER_ROD) return;

        PlayerFishEvent.State s = e.getState();
        if (s != PlayerFishEvent.State.IN_GROUND && s != PlayerFishEvent.State.REEL_IN
                && s != PlayerFishEvent.State.CAUGHT_ENTITY) return;
        if (e.getHook() == null) return;
        if (onCooldown(p, Ev.SURFER_ROD, getConfig().getInt("cooldowns.wedka-surferka", 2))) return;

        Location hook = e.getHook().getLocation();
        Vector v = hook.toVector().subtract(p.getLocation().toVector());
        double len = v.length();
        if (len < 1.5) return;
        v.normalize().multiply(Math.min(0.5 + len * 0.12, 2.2));
        v.setY(v.getY() + 0.35);
        p.setVelocity(v);
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 1f, 0.8f);
    }

    // ------------------------------------------------------------ komendy

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("eventowki.admin")) {
            sender.sendMessage(Component.text("Brak uprawnień.", NamedTextColor.RED));
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(Component.text("Użycie: /eventowka <give <nick> <id> [ilość] | list | reload>", NamedTextColor.YELLOW));
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("list")) {
            sender.sendMessage(Component.text("Eventówki:", NamedTextColor.GOLD));
            for (Ev ev : Ev.values()) {
                sender.sendMessage(Component.text(" - " + ev.id + "  (" + ev.name + ")", NamedTextColor.GRAY));
            }
            return true;
        }
        if (sub.equals("reload")) {
            reloadConfig();
            sender.sendMessage(Component.text("Przeładowano config.", NamedTextColor.GREEN));
            return true;
        }
        if (sub.equals("give")) {
            if (args.length < 3) {
                sender.sendMessage(Component.text("Użycie: /eventowka give <nick> <id> [ilość]", NamedTextColor.YELLOW));
                return true;
            }
            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage(Component.text("Gracz offline.", NamedTextColor.RED));
                return true;
            }
            Ev ev = find(args[2]);
            if (ev == null) {
                sender.sendMessage(Component.text("Nie ma takiej eventówki. /eventowka list", NamedTextColor.RED));
                return true;
            }
            int amount = 1;
            if (args.length >= 4) {
                try {
                    amount = Math.max(1, Math.min(64, Integer.parseInt(args[3])));
                } catch (NumberFormatException ex) {
                    amount = 1;
                }
            }
            Map<Integer, ItemStack> left = target.getInventory().addItem(create(ev, amount));
            for (ItemStack l : left.values()) {
                target.getWorld().dropItemNaturally(target.getLocation(), l);
            }
            sender.sendMessage(Component.text("Dano " + target.getName() + ": " + amount + "x " + ev.name, NamedTextColor.GREEN));
            return true;
        }
        sender.sendMessage(Component.text("Użycie: /eventowka <give|list|reload>", NamedTextColor.YELLOW));
        return true;
    }

    private Ev find(String s) {
        for (Ev ev : Ev.values()) {
            if (ev.id.equalsIgnoreCase(s) || ev.name().equalsIgnoreCase(s)) return ev;
        }
        return null;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (!sender.hasPermission("eventowki.admin")) return out;
        if (args.length == 1) {
            for (String s : new String[]{"give", "list", "reload"}) out.add(s);
        } else if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            for (Player pl : Bukkit.getOnlinePlayers()) out.add(pl.getName());
        } else if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            for (Ev ev : Ev.values()) out.add(ev.id);
        }
        String last = args[args.length - 1].toLowerCase(Locale.ROOT);
        out.removeIf(s -> !s.toLowerCase(Locale.ROOT).startsWith(last));
        return out;
    }
}
