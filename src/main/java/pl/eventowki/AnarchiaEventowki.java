package pl.eventowki;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Guardian;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.profile.PlayerTextures;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class AnarchiaEventowki extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {

    NamespacedKey keyId;
    NamespacedKey keyKills;
    NamespacedKey keyPardon;
    NamespacedKey keyProj;
    NamespacedKey keyOwner;
    NamespacedKey keyBag;

    final Map<String, Long> cooldowns = new HashMap<>();
    final Map<UUID, Long> invulnUntil = new HashMap<>();
    final Random random = new Random();
    private boolean reflecting = false;

    private File bagFile;
    private YamlConfiguration bagData;
    private File itemsFile;
    private YamlConfiguration itemsData;

    Mechanics mech;
    Panel panel;
    final List<List<BlockState>> pendingRestores = new ArrayList<>();

    private static final Map<String, String> ENCH_MAP = new HashMap<>();

    static {
        ENCH_MAP.put("DURABILITY", "unbreaking");
        ENCH_MAP.put("DAMAGE_ALL", "sharpness");
        ENCH_MAP.put("FIRE_ASPECT", "fire_aspect");
        ENCH_MAP.put("LOOTING", "looting");
        ENCH_MAP.put("MENDING", "mending");
        ENCH_MAP.put("EFFICIENCY", "efficiency");
        ENCH_MAP.put("ARROW_INFINITE", "infinity");
        ENCH_MAP.put("PROTECTION_FALL", "feather_falling");
        ENCH_MAP.put("PROJECTILE_PROTECTION", "projectile_protection");
        ENCH_MAP.put("THORNS", "thorns");
        ENCH_MAP.put("CURSE_OF_VANISHING", "vanishing_curse");
        ENCH_MAP.put("AQUA_AFFINITY", "aqua_affinity");
        ENCH_MAP.put("KNOCKBACK", "knockback");
    }

    private static final List<PotionEffectType> NEGATIVE = Arrays.asList(
            PotionEffectType.POISON, PotionEffectType.WITHER, PotionEffectType.BLINDNESS,
            PotionEffectType.NAUSEA, PotionEffectType.SLOWNESS, PotionEffectType.WEAKNESS,
            PotionEffectType.HUNGER, PotionEffectType.MINING_FATIGUE, PotionEffectType.LEVITATION);

    /** Holder dla inventory plecaka. */
    static class BackpackHolder implements InventoryHolder {
        final String id;
        Inventory inv;

        BackpackHolder(String id) {
            this.id = id;
        }

        @Override
        public Inventory getInventory() {
            return inv;
        }
    }

    // ================================================================ start / stop

    @Override
    public void onEnable() {
        saveDefaultConfig();
        keyId = new NamespacedKey(this, "eventowka");
        keyKills = new NamespacedKey(this, "kills");
        keyPardon = new NamespacedKey(this, "pardon");
        keyProj = new NamespacedKey(this, "proj");
        keyOwner = new NamespacedKey(this, "owner");
        keyBag = new NamespacedKey(this, "bag");

        bagFile = new File(getDataFolder(), "backpacks.yml");
        bagData = YamlConfiguration.loadConfiguration(bagFile);
        itemsFile = new File(getDataFolder(), "items.yml");
        itemsData = YamlConfiguration.loadConfiguration(itemsFile);

        mech = new Mechanics(this);
        panel = new Panel(this);

        Bukkit.getPluginManager().registerEvents(this, this);
        Bukkit.getPluginManager().registerEvents(mech, this);
        Bukkit.getPluginManager().registerEvents(panel, this);
        mech.start();

        getCommand("eventowka").setExecutor(this);
        getCommand("eventowka").setTabCompleter(this);

        // pasywne efekty: korona, tarcza, przedmioty trzymane w rece
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    PlayerInventory inv = p.getInventory();
                    if (idOf(inv.getHelmet()) == Ev.KORONA_ANARCHII) {
                        eff(p, PotionEffectType.SPEED, 140, 1);
                        eff(p, PotionEffectType.FIRE_RESISTANCE, 140, 0);
                        eff(p, PotionEffectType.STRENGTH, 140, 1);
                        eff(p, PotionEffectType.RESISTANCE, 140, 2);
                        eff(p, PotionEffectType.LUCK, 140, 0);
                    }
                    Ev main = idOf(inv.getItemInMainHand());
                    Ev off = idOf(inv.getItemInOffHand());
                    if (main == Ev.PIEKIELNA_TARCZA || off == Ev.PIEKIELNA_TARCZA) {
                        eff(p, PotionEffectType.FIRE_RESISTANCE, 60, 0);
                    }
                    if (main == Ev.KUPA_ANARCHII) {
                        eff(p, PotionEffectType.STRENGTH, 60, 0);
                        eff(p, PotionEffectType.RESISTANCE, 60, 0);
                    } else if (main == Ev.ROZA_KUPIDYNA) {
                        eff(p, PotionEffectType.REGENERATION, 60, 0);
                    }
                }
            }
        }.runTaskTimer(this, 20L, 20L);
    }

    @Override
    public void onDisable() {
        if (mech != null) mech.stop();
        for (List<BlockState> saved : new ArrayList<>(pendingRestores)) {
            for (BlockState st : saved) {
                st.update(true, false);
            }
        }
        pendingRestores.clear();
    }

    // ================================================================ cooldowny / wartosci (panel)

    public int cdOf(Ev ev) {
        int def = ev.cd < 0 ? 0 : ev.cd;
        return itemsData.getInt(ev.id + ".cooldown", def);
    }

    public double valOf(Ev ev) {
        return itemsData.getDouble(ev.id + ".value", ev.val);
    }

    public void setCd(Ev ev, int seconds) {
        itemsData.set(ev.id + ".cooldown", Math.max(0, seconds));
        saveItems();
    }

    public void setVal(Ev ev, double value) {
        double v = Math.round(Math.max(0, value) * 100.0) / 100.0;
        itemsData.set(ev.id + ".value", v);
        saveItems();
    }

    public void resetItem(Ev ev) {
        itemsData.set(ev.id, null);
        saveItems();
    }

    private void saveItems() {
        try {
            itemsData.save(itemsFile);
        } catch (IOException ex) {
            getLogger().warning("Nie udało się zapisać items.yml: " + ex.getMessage());
        }
    }

    /** true = jest cooldown (z panelu), false = mozna uzyc (i ustawia cooldown). */
    public boolean onCd(Player p, Ev ev) {
        int s = cdOf(ev);
        if (s <= 0) return false;
        return onCooldown(p, ev.id, s);
    }

    public boolean onCooldown(Player p, String key, int seconds) {
        String k = p.getUniqueId() + ":" + key;
        long now = System.currentTimeMillis();
        Long until = cooldowns.get(k);
        if (until != null && until > now) {
            p.sendActionBar(Component.text("Odczekaj jeszcze " + ((until - now) / 1000 + 1) + "s", NamedTextColor.RED));
            return true;
        }
        cooldowns.put(k, now + seconds * 1000L);
        return false;
    }

    // ================================================================ itemy

    public Component legacy(String s) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(s).decoration(TextDecoration.ITALIC, false);
    }

    public String color(String s) {
        return ChatColor.translateAlternateColorCodes('&', s);
    }

    public void title(Player p, String title, String subtitle) {
        p.sendTitle(color(title), color(subtitle), 5, 40, 10);
    }

    private int excaliburLevel(int kills) {
        int start = getConfig().getInt("excalibur.start-sharpness", 6);
        int max = getConfig().getInt("excalibur.max-sharpness", 7);
        int required = Math.max(1, (int) Math.round(valOf(Ev.EXCALIBUR)));
        double progress = Math.min(1.0, (double) kills / required);
        return start + (int) Math.floor((max - start) * progress);
    }

    private List<Component> excaliburLore(int kills) {
        int required = Math.max(1, (int) Math.round(valOf(Ev.EXCALIBUR)));
        double progress = Math.min(1.0, (double) kills / required);
        int total = 10;
        int filled = (int) Math.round(progress * total);
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < total; i++) {
            bar.append(i < filled ? "&a&m-" : "&f&m-");
        }
        bar.append(String.format(Locale.ROOT, " &r &e%.1f%%", progress * 100.0));
        int maxSharp = getConfig().getInt("excalibur.max-sharpness", 7);
        List<Component> out = new ArrayList<>();
        for (String l : Ev.EXCALIBUR.lore) {
            out.add(legacy(l.replace("{KILLS}", String.valueOf(kills))
                    .replace("{PROGRESS_BAR}", bar.toString())
                    .replace("{MAX_SHARPNESS}", String.valueOf(maxSharp))));
        }
        return out;
    }

    private void applySkin(SkullMeta sm, String base64) {
        try {
            String json = new String(Base64.getDecoder().decode(base64), StandardCharsets.UTF_8);
            int i = json.indexOf("\"url\":\"");
            if (i < 0) return;
            int start = i + 7;
            int end = json.indexOf("\"", start);
            String url = json.substring(start, end);
            PlayerProfile profile = Bukkit.createPlayerProfile(UUID.randomUUID(), "eve");
            PlayerTextures textures = profile.getTextures();
            textures.setSkin(new URL(url));
            profile.setTextures(textures);
            sm.setOwnerProfile(profile);
        } catch (Exception ex) {
            getLogger().warning("Nie udało się nałożyć tekstury głowy: " + ex.getMessage());
        }
    }

    public ItemStack create(Ev ev, int amount) {
        ItemStack item = new ItemStack(ev.material, Math.max(1, amount));
        ItemMeta meta = item.getItemMeta();
        meta.displayName(legacy(ev.name));

        List<Component> lore = new ArrayList<>();
        if (ev == Ev.EXCALIBUR) {
            lore.addAll(excaliburLore(0));
            meta.getPersistentDataContainer().set(keyKills, PersistentDataType.INTEGER, 0);
            meta.addEnchant(Enchantment.SHARPNESS, excaliburLevel(0), true);
        } else {
            for (String line : ev.lore) {
                lore.add(legacy(line));
            }
        }
        meta.lore(lore);

        if (ev.cmd >= 0) {
            meta.setCustomModelData(ev.cmd);
        }
        for (String en : ev.ench) {
            String[] parts = en.split(":");
            String key = ENCH_MAP.get(parts[0].toUpperCase(Locale.ROOT));
            if (key == null) continue;
            Enchantment enchantment = Registry.ENCHANTMENT.get(NamespacedKey.minecraft(key));
            if (enchantment == null) continue;
            int level = 1;
            if (parts.length > 1) {
                try {
                    level = Integer.parseInt(parts[1].trim());
                } catch (NumberFormatException ignored) {
                    level = 1;
                }
            }
            meta.addEnchant(enchantment, level, true);
        }
        if (ev == Ev.ROZGA) {
            meta.addEnchant(Enchantment.KNOCKBACK, 4, true);
        }
        meta.setUnbreakable(ev.unbreakable());
        if (ev != Ev.EXCALIBUR) {
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_UNBREAKABLE);
        }
        meta.getPersistentDataContainer().set(keyId, PersistentDataType.STRING, ev.id);
        if (ev == Ev.PLECAK_DRAKULI) {
            meta.getPersistentDataContainer().set(keyBag, PersistentDataType.STRING, UUID.randomUUID().toString());
        }
        if (ev == Ev.SAKIEWKA_DROPU) {
            meta.getPersistentDataContainer().set(mech.keyPouchId, PersistentDataType.STRING, UUID.randomUUID().toString());
        }
        if (meta instanceof SkullMeta sm && ev.skin() != null) {
            applySkin(sm, ev.skin());
        }
        item.setItemMeta(meta);
        return item;
    }

    public Ev idOf(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return null;
        String id = item.getItemMeta().getPersistentDataContainer().get(keyId, PersistentDataType.STRING);
        return Ev.byId(id);
    }

    public void consumeOne(Player p) {
        ItemStack hand = p.getInventory().getItemInMainHand().clone();
        int left = hand.getAmount() - 1;
        if (left <= 0) {
            p.getInventory().setItemInMainHand(null);
        } else {
            hand.setAmount(left);
            p.getInventory().setItemInMainHand(hand);
        }
    }

    public void eff(LivingEntity e, PotionEffectType type, int ticks, int amp) {
        e.addPotionEffect(new PotionEffect(type, ticks, amp, true, false, true));
    }

    public void heal(Player p, double amount) {
        p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + amount));
    }

    public void giveItem(Player target, ItemStack item) {
        Map<Integer, ItemStack> left = target.getInventory().addItem(item);
        for (ItemStack l : left.values()) {
            target.getWorld().dropItemNaturally(target.getLocation(), l);
        }
    }

    /** Daje przedmiot(y); plecak i sakiewka dostaja unikalne id, wiec po 1 sztuce. */
    public void giveEv(Player target, Ev ev, int amount) {
        if (ev == Ev.PLECAK_DRAKULI || ev == Ev.SAKIEWKA_DROPU) {
            for (int i = 0; i < amount; i++) {
                giveItem(target, create(ev, 1));
            }
        } else {
            giveItem(target, create(ev, amount));
        }
    }

    // ================================================================ walka (uderzenia)

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onHit(EntityDamageByEntityEvent e) {
        if (reflecting) return;
        Entity damager = e.getDamager();
        Entity attackerEntity = damager;
        Player shooter = null;
        Ev projEv = null;
        if (damager instanceof Projectile pr) {
            if (pr.getShooter() instanceof Entity sh) attackerEntity = sh;
            if (pr.getShooter() instanceof Player sp) shooter = sp;
            String tag = pr.getPersistentDataContainer().get(keyProj, PersistentDataType.STRING);
            projEv = Ev.byId(tag);
        }

        // Piekielna tarcza: szansa na odbicie ataku
        if (e.getEntity() instanceof Player victim) {
            PlayerInventory vi = victim.getInventory();
            boolean hasShield = idOf(vi.getItemInMainHand()) == Ev.PIEKIELNA_TARCZA
                    || idOf(vi.getItemInOffHand()) == Ev.PIEKIELNA_TARCZA;
            double chance = valOf(Ev.PIEKIELNA_TARCZA) / 100.0;
            if (hasShield && attackerEntity instanceof LivingEntity la && la != victim
                    && random.nextDouble() < chance) {
                e.setCancelled(true);
                reflecting = true;
                try {
                    la.damage(e.getDamage(), victim);
                } finally {
                    reflecting = false;
                }
                victim.getWorld().playSound(victim.getLocation(), Sound.ITEM_SHIELD_BLOCK, 1f, 1.2f);
                victim.sendActionBar(Component.text("Odbito atak!", NamedTextColor.GOLD));
                return;
            }
        }

        // efekty pociskow (luki, kusza)
        if (projEv != null) {
            if (e.getEntity() instanceof LivingEntity pt) {
                switch (projEv) {
                    case LUK_KUPIDYNA -> {
                        if (random.nextDouble() < valOf(Ev.LUK_KUPIDYNA) / 100.0) {
                            eff(pt, PotionEffectType.BLINDNESS, 80, 0);
                        }
                    }
                    case ARCUS_MAGNUS -> {
                        e.setDamage(e.getDamage() + valOf(Ev.ARCUS_MAGNUS));
                        pt.getWorld().strikeLightningEffect(pt.getLocation());
                        pt.setVelocity(new Vector(0, 0.9, 0));
                        eff(pt, PotionEffectType.WITHER, 80, 1);
                        eff(pt, PotionEffectType.SLOWNESS, 40, 2);
                    }
                    case MARCHEWKOWA_KUSZA -> {
                        if (shooter != null) {
                            Vector pull = shooter.getLocation().toVector().subtract(pt.getLocation().toVector());
                            double len = pull.length();
                            if (len > 1.0) {
                                pull.normalize().multiply(Math.min(1.8, 0.4 + len * 0.15)).setY(0.3);
                                pt.setVelocity(pull);
                            }
                        }
                    }
                    default -> {
                    }
                }
            }
            return;
        }

        // efekty broni bialej
        if (!(damager instanceof Player att)) return;
        if (!(e.getEntity() instanceof LivingEntity mt)) return;

        double critMult = mech.critMultiplier(att);
        if (critMult > 1.0 && att.getFallDistance() > 0 && !att.isOnGround()) {
            e.setDamage(e.getDamage() * critMult);
        }

        Ev held = idOf(att.getInventory().getItemInMainHand());
        if (held == null) return;

        switch (held) {
            case PIEKIELNY_MIECZ -> {
                mt.setFireTicks((int) Math.round(valOf(held) * 20));
                e.setDamage(e.getDamage() + 2.0);
            }
            case ZAJECZY_MIECZ -> eff(mt, PotionEffectType.JUMP_BOOST, (int) Math.round(valOf(held) * 20), 250);
            case MARCHEWKOWY_MIECZ -> {
                int ticks = Math.max(1, (int) Math.round(valOf(held) * 20));
                eff(mt, PotionEffectType.SLOWNESS, ticks, 6);
                eff(mt, PotionEffectType.JUMP_BOOST, ticks, 250);
                mt.setVelocity(new Vector(0, 0, 0));
            }
            case SIEKIERA_GRINCHA -> {
                if (!onCd(att, held)) {
                    mt.getWorld().strikeLightningEffect(mt.getLocation());
                    double hp = mt.getHealth();
                    mt.setHealth(Math.max(1.0, hp - hp * (valOf(held) / 100.0)));
                    att.sendActionBar(color("&7Uderzyłeś &f" + mt.getName() + " &7siekierą &agrincha&7!"));
                    if (mt instanceof Player vp) {
                        vp.sendActionBar(color("&7Zostałeś uderzony siekierą &agrincha&7!"));
                    }
                }
            }
            case KOSA -> eff(mt, PotionEffectType.BLINDNESS, (int) Math.round(valOf(held) * 20), 0);
            case LOPATA_GRINCHA -> {
                eff(mt, PotionEffectType.SLOWNESS, (int) Math.round(valOf(held) * 20), 2);
                eff(mt, PotionEffectType.HUNGER, 100, 1);
            }
            case ZATRUTY_OLOWEK -> {
                eff(mt, PotionEffectType.POISON, (int) Math.round(valOf(held) * 20), 1);
                eff(mt, PotionEffectType.NAUSEA, 100, 0);
            }
            case SPLESNIALA_KANAPKA -> {
                eff(mt, PotionEffectType.HUNGER, 200, 2);
                eff(mt, PotionEffectType.NAUSEA, 150, 0);
                eff(mt, PotionEffectType.WEAKNESS, 100, 0);
            }
            case ZLAMANE_SERCE -> {
                if (!onCd(att, held)) {
                    int ticks = (int) Math.round(valOf(held) * 20);
                    eff(mt, PotionEffectType.SLOW_FALLING, ticks, 1);
                    eff(mt, PotionEffectType.SLOWNESS, ticks, 1);
                    mt.getWorld().playSound(mt.getLocation(), Sound.BLOCK_GLASS_BREAK, 1f, 1.5f);
                    att.sendActionBar(color("&7Złamałeś &dserce&7 graczowi &f" + mt.getName()));
                    if (mt instanceof Player vp) {
                        vp.sendActionBar(color("&7Twoje &dserduszko &7zostało złamane!"));
                    }
                }
            }
            case KOSTKA_RUBIKA -> {
                if (mt instanceof Player tp && !onCd(att, held)) {
                    PlayerInventory ti = tp.getInventory();
                    List<ItemStack> contents = new ArrayList<>(Arrays.asList(ti.getStorageContents()));
                    Collections.shuffle(contents);
                    ti.setStorageContents(contents.toArray(new ItemStack[0]));
                    title(att, "&e&lKostka rubika", "&fPrzemieszałeś ekwipunek gracza &6" + tp.getName() + "&f!");
                    title(tp, "&e&lKostka rubika", "&fGracz &6" + att.getName() + "&f przemieszał ci pasek");
                }
            }
            default -> {
            }
        }
    }

    // nieśmiertelność (Boski topór)
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAnyDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        Long until = invulnUntil.get(p.getUniqueId());
        if (until != null && until > System.currentTimeMillis()) {
            e.setCancelled(true);
        }
    }

    // ================================================================ smierc

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(PlayerDeathEvent e) {
        Player p = e.getEntity();

        Player killer = p.getKiller();
        if (killer != null) {
            ItemStack weapon = killer.getInventory().getItemInMainHand();
            if (idOf(weapon) == Ev.EXCALIBUR) {
                addKill(killer, weapon.clone());
            }
        }

        if (e.getKeepInventory()) return;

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
        if (protect) {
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

        // Sakiewka dropu: przedmioty zabitego trafiaja do sakiewki zabojcy
        if (killer != null && killer != p) {
            mech.pouchCollect(killer, e.getDrops());
        }
    }

    private void addKill(Player p, ItemStack sword) {
        ItemMeta meta = sword.getItemMeta();
        int kills = meta.getPersistentDataContainer().getOrDefault(keyKills, PersistentDataType.INTEGER, 0) + 1;
        meta.getPersistentDataContainer().set(keyKills, PersistentDataType.INTEGER, kills);
        int level = excaliburLevel(kills);
        meta.addEnchant(Enchantment.SHARPNESS, level, true);
        meta.lore(excaliburLore(kills));
        sword.setItemMeta(meta);
        p.getInventory().setItemInMainHand(sword);
        p.sendActionBar(Component.text("Excalibur: zabójstwa " + kills + ", ostrość " + level, NamedTextColor.YELLOW));
    }

    // ================================================================ PPM

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return;
        Action a = e.getAction();
        if (a != Action.RIGHT_CLICK_AIR && a != Action.RIGHT_CLICK_BLOCK) return;

        final Player p = e.getPlayer();
        Ev ev = idOf(p.getInventory().getItemInMainHand());
        if (ev == null) return;

        switch (ev) {
            case SMOCZY_MIECZ -> {
                e.setCancelled(true);
                if (onCd(p, ev)) return;
                p.launchProjectile(EnderPearl.class);
                p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ENDER_PEARL_THROW, 1f, 1f);
            }
            case BOSKI_TOPOR -> {
                e.setCancelled(true);
                if (onCd(p, ev)) return;
                double radius = 5.0;
                for (Entity n : p.getNearbyEntities(radius, radius, radius)) {
                    if (n instanceof Player other) {
                        Vector v = other.getLocation().toVector().subtract(p.getLocation().toVector());
                        double dist = v.length();
                        if (dist > radius) continue;
                        v.setY(0);
                        if (v.lengthSquared() < 0.01) v = new Vector(0.1, 0, 0.1);
                        double force = 3.0 - 2.0 * (dist / radius);
                        v.normalize().multiply(force).setY(0.4);
                        other.setVelocity(v);
                        title(other, "", "&b" + p.getName() + " &7aktywował &bboski topór&7!");
                    }
                }
                int seconds = (int) Math.round(valOf(ev));
                invulnUntil.put(p.getUniqueId(), System.currentTimeMillis() + seconds * 1000L);
                p.getWorld().spawnParticle(Particle.FLAME, p.getLocation().add(0, 1, 0), 20, 1, 2, 1, 0.02);
                p.getWorld().spawnParticle(Particle.CLOUD, p.getLocation().add(0, 1, 0), 40, 1.5, 0.5, 1.5, 0.1);
                p.getWorld().playSound(p.getLocation(), Sound.ITEM_TOTEM_USE, 0.6f, 0.6f);
                title(p, "", "&bAktywowałeś boski topór&7!");
            }
            case ROG_JEDNOROZCA -> {
                e.setCancelled(true);
                mech.unicorn(p);
            }
            case ROZDZKA_ILUZJONISTY -> {
                e.setCancelled(true);
                if (onCd(p, ev)) return;
                decoy(p, p.getLocation());
                decoy(p, p.getLocation().add(1.5, 0, 0));
                blink(p);
            }
            case LEGENDARNA_FONTANNA -> {
                e.setCancelled(true);
                Location loc = e.getClickedBlock() != null
                        ? e.getClickedBlock().getLocation().add(0.5, 1, 0.5)
                        : p.getLocation();
                consumeOne(p);
                spawnFountain(loc, (int) Math.round(valOf(ev)));
            }
            case SAKIEWKA_DROPU -> {
                e.setCancelled(true);
                mech.openPouch(p, p.getInventory().getItemInMainHand());
            }
            case KSIEGA_ULASKAWIENIE -> {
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
            case PLECAK_DRAKULI -> {
                e.setCancelled(true);
                openBackpack(p, p.getInventory().getItemInMainHand());
            }
            case WYRZUTNIA_HYDRO_KLATKI -> {
                e.setCancelled(true);
                if (onCd(p, ev)) return;
                p.launchProjectile(Snowball.class, p.getLocation().getDirection().multiply(1.5));
                p.getWorld().playSound(p.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1f, 0.8f);
            }
            case BOMBARDA_MAXIMA -> {
                e.setCancelled(true);
                if (onCd(p, ev)) return;
                p.launchProjectile(Snowball.class, p.getLocation().getDirection().multiply(1.5));
            }
            case HYDRO_TROJZAB -> {
                if (!p.isSneaking()) return;
                e.setCancelled(true);
                if (onCooldown(p, "riptide:" + ev.id, Math.max(1, cdOf(ev)))) return;
                Vector v = p.getLocation().getDirection().multiply(1.8);
                v.setY(v.getY() + 0.5);
                p.setVelocity(v);
                p.getWorld().playSound(p.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.6f, 1.4f);
            }
            case DYNAMIT -> {
                e.setCancelled(true);
                if (onCd(p, ev)) return;
                Block target = e.getClickedBlock() != null ? e.getClickedBlock() : p.getTargetBlockExact(6);
                if (target == null) {
                    p.sendActionBar(Component.text("Spójrz na blok, który ma wybuchnąć.", NamedTextColor.RED));
                    return;
                }
                destroyBedrock(target.getLocation().add(0.5, 0.5, 0.5), (int) Math.round(valOf(ev)));
            }
            case JAJKO_CREEPERA -> {
                e.setCancelled(true);
                Location loc = e.getClickedBlock() != null
                        ? e.getClickedBlock().getRelative(e.getBlockFace()).getLocation().add(0.5, 0, 0.5)
                        : p.getLocation().add(p.getLocation().getDirection().multiply(2));
                consumeOne(p);
                p.getWorld().spawn(loc, Creeper.class, c -> {
                    c.setPowered(true);
                    c.getPersistentDataContainer().set(keyOwner, PersistentDataType.STRING, p.getUniqueId().toString());
                });
            }
            case PARAWAN -> {
                e.setCancelled(true);
                if (onCd(p, ev)) return;
                BlockFace f = p.getFacing();
                Block base = p.getLocation().getBlock().getRelative(f, 2);
                int px = (f == BlockFace.NORTH || f == BlockFace.SOUTH) ? 1 : 0;
                int pz = px == 1 ? 0 : 1;
                List<Block> wall = new ArrayList<>();
                for (int i = -2; i <= 2; i++) {
                    for (int y = 0; y < 3; y++) {
                        wall.add(base.getRelative(px * i, y, pz * i));
                    }
                }
                tempBlocks(wall, Material.WHITE_WOOL, (int) Math.round(valOf(ev)));
            }
            case ANTY_COBWEB -> {
                e.setCancelled(true);
                if (onCd(p, ev)) return;
                Block c = p.getLocation().getBlock();
                for (int dx = -6; dx <= 6; dx++) {
                    for (int dy = -3; dy <= 4; dy++) {
                        for (int dz = -6; dz <= 6; dz++) {
                            Block b = c.getRelative(dx, dy, dz);
                            if (b.getType() == Material.COBWEB) b.setType(Material.AIR);
                        }
                    }
                }
                p.removePotionEffect(PotionEffectType.SLOWNESS);
            }
            case TURBO_DOMEK -> {
                e.setCancelled(true);
                consumeOne(p);
                buildBox(p.getLocation(), 2, -1, 4, Material.COBBLESTONE, null, (int) Math.round(valOf(ev)));
            }
            case NIESKONCZONA_FAJERWERKA -> {
                e.setCancelled(true);
                if (!p.isGliding()) return;
                if (onCd(p, ev)) return;
                Vector v = p.getVelocity().add(p.getLocation().getDirection().multiply(0.8));
                if (v.length() > 2.5) v = v.normalize().multiply(2.5);
                p.setVelocity(v);
                p.getWorld().spawnParticle(Particle.CLOUD, p.getLocation(), 20, 0.2, 0.2, 0.2, 0.05);
            }
            case KREW_WAMPIRA -> {
                e.setCancelled(true);
                if (onCd(p, ev)) return;
                p.setHealth(p.getMaxHealth());
                title(p, "&c&lKrew wampira", "&fZostałeś &auleczony&f!");
                consumeOne(p);
            }
            case WATA_CUKROWA -> {
                e.setCancelled(true);
                mech.wata(p);
            }
            case SUPER_MARCHEWKA -> {
                e.setCancelled(true);
                mech.carrot(p);
            }
            case BALONIK_Z_HELEM -> {
                e.setCancelled(true);
                mech.balloon(p);
            }
            case CIEPLE_MLEKO, WAMPIRZE_JABLKO, MAGICZNY_CUKIEREK, PIERNIK -> {
                e.setCancelled(true);
                if (onCd(p, ev)) return;
                useConsumable(p, ev);
                consumeOne(p);
            }
            default -> {
            }
        }
    }

    private void useConsumable(Player p, Ev ev) {
        switch (ev) {
            case CIEPLE_MLEKO -> {
                for (PotionEffectType t : NEGATIVE) p.removePotionEffect(t);
                heal(p, 6.0);
            }
            case WAMPIRZE_JABLKO -> {
                p.setHealth(p.getMaxHealth());
                eff(p, PotionEffectType.ABSORPTION, 400, 1);
            }
            case MAGICZNY_CUKIEREK -> {
                eff(p, PotionEffectType.SPEED, 400, 3);
                eff(p, PotionEffectType.HASTE, 400, 3);
            }
            case PIERNIK -> {
                PlayerInventory inv = p.getInventory();
                ItemStack[] armor = inv.getArmorContents();
                for (ItemStack piece : armor) {
                    if (piece == null || piece.getType().isAir()) continue;
                    ItemMeta m = piece.getItemMeta();
                    if (m instanceof org.bukkit.inventory.meta.Damageable dm) {
                        dm.setDamage(0);
                        piece.setItemMeta(m);
                    }
                }
                inv.setArmorContents(armor);
                heal(p, 4.0);
            }
            default -> {
            }
        }
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.5f, 1.5f);
    }

    // ================================================================ pomocnicze (bloki, ruch)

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

    private void decoy(Player p, Location loc) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta sm = (SkullMeta) head.getItemMeta();
        sm.setOwningPlayer(p);
        head.setItemMeta(sm);
        ItemStack[] armor = p.getInventory().getArmorContents().clone();
        final ArmorStand stand = loc.getWorld().spawn(loc, ArmorStand.class, a -> {
            a.setArms(true);
            a.setBasePlate(false);
            a.customName(Component.text(p.getName()));
            a.setCustomNameVisible(true);
        });
        stand.getEquipment().setArmorContents(armor);
        stand.getEquipment().setHelmet(head);
        Bukkit.getScheduler().runTaskLater(this, () -> stand.remove(), 100L);
    }

    private void spawnFountain(final Location loc, final int seconds) {
        final World w = loc.getWorld();
        final double radius = getConfig().getInt("fontanna.radius", 6);
        final int durationTicks = Math.max(1, seconds) * 20;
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

    /** Tymczasowo zamienia puste bloki na inny material, potem przywraca. */
    public void tempBlocks(List<Block> blocks, Material mat, int seconds) {
        final List<BlockState> saved = new ArrayList<>();
        for (Block b : blocks) {
            if (!b.getType().isAir()) continue;
            saved.add(b.getState());
            b.setType(mat, false);
        }
        pendingRestores.add(saved);
        Bukkit.getScheduler().runTaskLater(this, () -> {
            for (BlockState s : saved) {
                s.update(true, false);
            }
            pendingRestores.remove(saved);
        }, Math.max(1, seconds) * 20L);
    }

    /** Pusty szescian wokol punktu: z klatka (shell) i opcjonalnym wypelnieniem (inner). */
    public void buildBox(Location center, int half, int below, int above, Material shell, Material inner, int seconds) {
        Block c = center.getBlock();
        List<Block> shellBlocks = new ArrayList<>();
        List<Block> innerBlocks = new ArrayList<>();
        for (int dx = -half; dx <= half; dx++) {
            for (int dz = -half; dz <= half; dz++) {
                for (int dy = below; dy <= above; dy++) {
                    boolean edge = Math.abs(dx) == half || Math.abs(dz) == half || dy == below || dy == above;
                    Block b = c.getRelative(dx, dy, dz);
                    if (edge) {
                        shellBlocks.add(b);
                    } else if (inner != null && dy >= 0 && dy < above) {
                        innerBlocks.add(b);
                    }
                }
            }
        }
        tempBlocks(shellBlocks, shell, seconds);
        if (inner != null) tempBlocks(innerBlocks, inner, seconds);
    }

    /** Turbo-Trap: pulapka budowana warstwa po warstwie od dolu. */
    private void buildTrap(Location center, final Material shell, final int seconds) {
        final Block c = center.getBlock();
        for (int dy = -1; dy <= 3; dy++) {
            final List<Block> layer = new ArrayList<>();
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2 || dy == -1 || dy == 3;
                    if (edge) layer.add(c.getRelative(dx, dy, dz));
                }
            }
            long delay = (dy + 1) * 4L;
            Bukkit.getScheduler().runTaskLater(this, () -> {
                tempBlocks(layer, shell, seconds);
                center.getWorld().playSound(center, Sound.BLOCK_STONE_PLACE, 1f, 0.8f);
            }, delay);
        }
    }

    /** Dynamit: niszczy bedrock w promieniu (z wyjatkiem najnizszej warstwy swiata). */
    private void destroyBedrock(Location c, int r) {
        World w = c.getWorld();
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dy * dy + dz * dz > r * r) continue;
                    Block b = w.getBlockAt(c.getBlockX() + dx, c.getBlockY() + dy, c.getBlockZ() + dz);
                    if (b.getType() == Material.BEDROCK && b.getY() > w.getMinHeight()) {
                        b.setType(Material.AIR);
                    }
                }
            }
        }
        w.createExplosion(c, 0f, false, false);
        w.spawnParticle(Particle.CLOUD, c, 30, 1, 1, 1, 0.1);
    }

    /** Bombarda maxima: wybuch niszczacy wszystko opr. skaly macierzystej, z szansa na ogien. */
    private void bombard(Location c, int r) {
        World w = c.getWorld();
        List<Block> removed = new ArrayList<>();
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dy * dy + dz * dz > r * r) continue;
                    int y = c.getBlockY() + dy;
                    if (y < w.getMinHeight() || y >= w.getMaxHeight()) continue;
                    Block b = w.getBlockAt(c.getBlockX() + dx, y, c.getBlockZ() + dz);
                    Material t = b.getType();
                    if (t.isAir() || t == Material.BEDROCK || t.getHardness() < 0) continue;
                    b.setType(Material.AIR, false);
                    removed.add(b);
                }
            }
        }
        for (Block b : removed) {
            if (random.nextDouble() < 0.3 && b.getRelative(BlockFace.DOWN).getType().isSolid()) {
                b.setType(Material.FIRE, false);
            }
        }
        w.createExplosion(c, 0f, false, false);
    }

    // ================================================================ pociski

    @EventHandler
    public void onLaunch(ProjectileLaunchEvent e) {
        if (!(e.getEntity().getShooter() instanceof Player p)) return;
        Ev ev = idOf(p.getInventory().getItemInMainHand());
        if (ev == null) ev = idOf(p.getInventory().getItemInOffHand());
        if (ev == null) return;
        // cooldown dla zwyklych rzutow / strzalow
        if (ev == Ev.SNIEZKA || ev == Ev.TURBO_TRAP || ev == Ev.HYDRO_TROJZAB
                || ev == Ev.SNIEZYNKA || ev == Ev.LEWE_JAJKO) {
            if (onCd(p, ev)) {
                e.setCancelled(true);
                return;
            }
        }
        e.getEntity().getPersistentDataContainer().set(keyProj, PersistentDataType.STRING, ev.id);
    }

    @EventHandler
    public void onProjHit(ProjectileHitEvent e) {
        Projectile pr = e.getEntity();
        String tag = pr.getPersistentDataContainer().get(keyProj, PersistentDataType.STRING);
        Ev ev = Ev.byId(tag);
        if (ev == null) return;
        Player shooter = pr.getShooter() instanceof Player sp ? sp : null;
        Location loc;
        if (e.getHitEntity() != null) {
            loc = e.getHitEntity().getLocation();
        } else if (e.getHitBlock() != null) {
            loc = e.getHitBlock().getLocation().add(0.5, 1, 0.5);
        } else {
            loc = pr.getLocation();
        }
        World w = loc.getWorld();

        switch (ev) {
            case SNIEZKA -> {
                if (shooter != null && e.getHitEntity() instanceof LivingEntity hit) {
                    Location a = shooter.getLocation();
                    Location b = hit.getLocation();
                    shooter.teleport(b);
                    hit.teleport(a);
                    w.playSound(b, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1.2f);
                    title(shooter, "&f&lŚnieżka", "&fZamieniłeś się z &b" + hit.getName());
                    if (hit instanceof Player hp) {
                        title(hp, "&f&lŚnieżka", "&fZamieniłeś się z &b" + shooter.getName());
                    }
                }
            }
            case SNIEZYNKA -> {
                if (e.getHitEntity() instanceof LivingEntity hit2) {
                    hit2.setFreezeTicks(200);
                    eff(hit2, PotionEffectType.SLOWNESS, (int) Math.round(valOf(ev) * 20), 2);
                }
            }
            case LEWE_JAJKO -> {
                for (Entity n : w.getNearbyEntities(loc, 3, 3, 3)) {
                    if (n instanceof LivingEntity le && le != shooter) {
                        eff(le, PotionEffectType.LEVITATION, 40, 1);
                        eff(le, PotionEffectType.NAUSEA, 100, 0);
                    }
                }
            }
            case TURBO_TRAP -> buildTrap(loc, Material.COBBLESTONE, getConfig().getInt("turbo-trap.seconds", 15));
            case HYDRO_TROJZAB -> {
                w.strikeLightningEffect(loc);
                double dmg = valOf(ev);
                for (Entity n : w.getNearbyEntities(loc, 8, 8, 8)) {
                    if (n instanceof LivingEntity le && le != shooter && !(n instanceof ArmorStand)) {
                        Vector v = le.getLocation().toVector().subtract(loc.toVector());
                        v.setY(0);
                        if (v.lengthSquared() < 0.01) v = new Vector(0.1, 0, 0.1);
                        v.normalize().multiply(1.25).setY(0.5);
                        le.setVelocity(v);
                        if (shooter != null) {
                            le.damage(dmg, shooter);
                        } else {
                            le.damage(dmg);
                        }
                    }
                }
                pr.remove();
            }
            case BOMBARDA_MAXIMA -> {
                bombard(loc, (int) Math.round(valOf(ev)));
                pr.remove();
            }
            case WYRZUTNIA_HYDRO_KLATKI -> {
                mech.hydroCage(loc);
                pr.remove();
            }
            default -> {
            }
        }
    }

    @EventHandler
    public void onCreeperTarget(EntityTargetEvent e) {
        if (!(e.getEntity() instanceof Creeper c)) return;
        String owner = c.getPersistentDataContainer().get(keyOwner, PersistentDataType.STRING);
        if (owner == null) return;
        if (e.getTarget() instanceof Player t && t.getUniqueId().toString().equals(owner)) {
            e.setCancelled(true);
        }
    }

    // ================================================================ wedki

    @EventHandler
    public void onFish(PlayerFishEvent e) {
        Player p = e.getPlayer();
        Ev ev = idOf(p.getInventory().getItemInMainHand());
        if (ev == null) ev = idOf(p.getInventory().getItemInOffHand());
        if (ev == null || e.getHook() == null) return;
        PlayerFishEvent.State s = e.getState();

        if (ev == Ev.WEDKA_SURFERKA) {
            if (s != PlayerFishEvent.State.IN_GROUND && s != PlayerFishEvent.State.REEL_IN
                    && s != PlayerFishEvent.State.CAUGHT_ENTITY) return;
            if (onCd(p, Ev.WEDKA_SURFERKA)) return;
            Location hook = e.getHook().getLocation();
            Vector v = hook.toVector().subtract(p.getLocation().toVector());
            double len = v.length();
            if (len < 1.5) return;
            v.normalize().multiply(Math.min(0.5 + len * 0.12, 2.2));
            v.setY(v.getY() + 0.35);
            p.setVelocity(v);
            p.getWorld().playSound(p.getLocation(), Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 1f, 0.8f);
        } else if (ev == Ev.WEDKA_NIELOTA) {
            if (s == PlayerFishEvent.State.CAUGHT_ENTITY && e.getCaught() instanceof Player victim && victim != p) {
                if (onCd(p, Ev.WEDKA_NIELOTA)) return;
                mech.curse(victim, p);
            }
        } else if (ev == Ev.WEDKA_GUARDIANA) {
            if (s == PlayerFishEvent.State.CAUGHT_ENTITY && e.getCaught() instanceof LivingEntity le && le != p) {
                if (onCd(p, Ev.WEDKA_GUARDIANA)) return;
                final Guardian g = le.getWorld().spawn(le.getLocation().add(0, 2, 0), Guardian.class, gg -> gg.setTarget(le));
                Bukkit.getScheduler().runTaskLater(this, () -> g.remove(), (long) Math.round(valOf(Ev.WEDKA_GUARDIANA) * 20));
            }
        }
    }

    // ================================================================ blokady zwyklych zachowan

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e) {
        if (mech.cageBlocksPlace(e)) return;
        Ev ev = idOf(e.getItemInHand());
        if (ev == null) return;
        if (ev == Ev.CUDOWNA_LATARNIA) {
            mech.placeLantern(e);
            return;
        }
        if (ev == Ev.BLOK_WIDMO) {
            e.setCancelled(true);
            mech.widmo(e.getPlayer(), e.getBlock().getLocation());
            return;
        }
        e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent e) {
        if (idOf(e.getItem()) != null) {
            e.setCancelled(true);
        }
    }

    // ================================================================ plecak

    private void openBackpack(Player p, ItemStack item) {
        ItemMeta m = item.getItemMeta();
        String id = m.getPersistentDataContainer().get(keyBag, PersistentDataType.STRING);
        if (id == null) {
            id = UUID.randomUUID().toString();
            m.getPersistentDataContainer().set(keyBag, PersistentDataType.STRING, id);
            item.setItemMeta(m);
            p.getInventory().setItemInMainHand(item);
        }
        BackpackHolder h = new BackpackHolder(id);
        Inventory inv = Bukkit.createInventory(h, 27, Component.text("Plecak Drakuli", NamedTextColor.DARK_RED));
        h.inv = inv;
        for (int i = 0; i < 27; i++) {
            ItemStack s = bagData.getItemStack(id + "." + i);
            if (s != null) inv.setItem(i, s);
        }
        p.openInventory(inv);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (!(e.getInventory().getHolder() instanceof BackpackHolder h)) return;
        for (int i = 0; i < 27; i++) {
            bagData.set(h.id + "." + i, e.getInventory().getItem(i));
        }
        try {
            bagData.save(bagFile);
        } catch (IOException ex) {
            getLogger().warning("Nie udało się zapisać plecaków: " + ex.getMessage());
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof BackpackHolder)) return;
        if (idOf(e.getCurrentItem()) == Ev.PLECAK_DRAKULI || idOf(e.getCursor()) == Ev.PLECAK_DRAKULI) {
            e.setCancelled(true);
        }
    }

    // ================================================================ komendy

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("eventowki.admin")) {
            sender.sendMessage(Component.text("Brak uprawnień.", NamedTextColor.RED));
            return true;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("panel")) {
            if (sender instanceof Player p) {
                panel.open(p, 0);
            } else {
                sender.sendMessage(Component.text("Panel jest dostępny tylko w grze.", NamedTextColor.RED));
            }
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("list")) {
            sender.sendMessage(Component.text("Eventówki (" + Ev.values().length + "):", NamedTextColor.GOLD));
            for (Ev ev : Ev.values()) {
                sender.sendMessage(Component.text(" - " + ev.id + "  (cooldown " + cdOf(ev) + "s)", NamedTextColor.GRAY));
            }
            return true;
        }
        if (sub.equals("reload")) {
            reloadConfig();
            itemsData = YamlConfiguration.loadConfiguration(itemsFile);
            sender.sendMessage(Component.text("Przeładowano config i items.yml.", NamedTextColor.GREEN));
            return true;
        }
        if (sub.equals("set")) {
            // /eventowka set <id> <cooldown|hity> <liczba>
            if (args.length < 4) {
                sender.sendMessage(Component.text("Użycie: /eventowka set <id> <cooldown|hity> <liczba>", NamedTextColor.YELLOW));
                return true;
            }
            Ev ev = find(args[1]);
            if (ev == null) {
                sender.sendMessage(Component.text("Nie ma takiej eventówki. /eventowka list", NamedTextColor.RED));
                return true;
            }
            double num;
            try {
                num = Double.parseDouble(args[3].replace(',', '.'));
            } catch (NumberFormatException ex) {
                sender.sendMessage(Component.text("Podaj liczbę.", NamedTextColor.RED));
                return true;
            }
            if (args[2].equalsIgnoreCase("cooldown")) {
                setCd(ev, (int) Math.round(num));
                sender.sendMessage(Component.text(ev.name.replaceAll("&.", "") + ": cooldown = " + cdOf(ev) + "s", NamedTextColor.GREEN));
            } else {
                setVal(ev, num);
                sender.sendMessage(Component.text(ev.name.replaceAll("&.", "") + ": hity = " + valOf(ev), NamedTextColor.GREEN));
            }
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
            giveEv(target, ev, amount);
            sender.sendMessage(Component.text("Dano " + target.getName() + ": " + amount + "x " + ev.id, NamedTextColor.GREEN));
            return true;
        }
        sender.sendMessage(Component.text("Użycie: /eventowka [panel | give | set | list | reload]", NamedTextColor.YELLOW));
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
            out.add("panel");
            out.add("give");
            out.add("set");
            out.add("list");
            out.add("reload");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            for (Player pl : Bukkit.getOnlinePlayers()) out.add(pl.getName());
        } else if (args.length == 2 && args[0].equalsIgnoreCase("set")) {
            for (Ev ev : Ev.values()) out.add(ev.id);
        } else if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            for (Ev ev : Ev.values()) out.add(ev.id);
        } else if (args.length == 3 && args[0].equalsIgnoreCase("set")) {
            out.add("cooldown");
            out.add("hity");
        }
        String last = args[args.length - 1].toLowerCase(Locale.ROOT);
        out.removeIf(s -> !s.toLowerCase(Locale.ROOT).startsWith(last));
        return out;
    }
}
