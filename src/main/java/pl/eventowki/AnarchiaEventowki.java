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
import org.bukkit.entity.Item;
import org.bukkit.entity.LargeFireball;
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
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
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

    final Map<String, Long> cooldowns = new HashMap<>();
    final Map<UUID, Long> invulnUntil = new HashMap<>();
    final Random random = new Random();
    private boolean reflecting = false;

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
        ENCH_MAP.put("DIG_SPEED", "efficiency");
        ENCH_MAP.put("LOOT_BONUS_BLOCKS", "fortune");
        ENCH_MAP.put("PROTECTION_ENVIRONMENTAL", "protection");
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

        // pasywne efekty: Korona Anarchii
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (idOf(p.getInventory().getHelmet()) == Ev.KORONA_ANARCHII) {
                        eff(p, PotionEffectType.SPEED, 140, 1);
                        eff(p, PotionEffectType.FIRE_RESISTANCE, 140, 0);
                        eff(p, PotionEffectType.STRENGTH, 140, 1);
                        eff(p, PotionEffectType.RESISTANCE, 140, 2);
                        eff(p, PotionEffectType.LUCK, 140, 0);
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
            PlayerProfile profile = Bukkit.createPlayerProfile(UUID.nameUUIDFromBytes(base64.getBytes(StandardCharsets.UTF_8)), "eve");
            PlayerTextures textures = profile.getTextures();
            textures.setSkin(new URL(url));
            profile.setTextures(textures);
            sm.setOwnerProfile(profile);
        } catch (Exception ex) {
            getLogger().warning("Nie udało się nałożyć tekstury głowy: " + ex.getMessage());
        }
    }

    /** Glowa gracza z podana tekstura (base64). */
    public ItemStack headFromBase64(String base64) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        if (base64 != null && head.getItemMeta() instanceof SkullMeta sm) {
            applySkin(sm, base64);
            head.setItemMeta(sm);
        }
        return head;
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
        if (ev == Ev.KREW_WAMPIRA) {
            meta.setMaxStackSize(8);
        }
        meta.setUnbreakable(ev.unbreakable());
        if (ev.armorTrim()) {
            meta.addItemFlags(ItemFlag.HIDE_ARMOR_TRIM);
            if (meta instanceof ArmorMeta am) {
                am.setTrim(new ArmorTrim(TrimMaterial.AMETHYST, TrimPattern.COAST));
            }
        } else if (!ev.showEnchants()) {
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_UNBREAKABLE);
        }
        meta.getPersistentDataContainer().set(keyId, PersistentDataType.STRING, ev.id);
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

    /** Zuzywa 1 sztuke z podanej reki (glowna albo druga). */
    private void consumeHand(Player p, EquipmentSlot slot) {
        if (slot == EquipmentSlot.OFF_HAND) {
            ItemStack h = p.getInventory().getItemInOffHand().clone();
            int left = h.getAmount() - 1;
            if (left <= 0) {
                p.getInventory().setItemInOffHand(null);
            } else {
                h.setAmount(left);
                p.getInventory().setItemInOffHand(h);
            }
        } else {
            consumeOne(p);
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

    /** Daje przedmiot(y); sakiewka dostaje unikalne id, wiec po 1 sztuce. */
    public void giveEv(Player target, Ev ev, int amount) {
        if (ev == Ev.SAKIEWKA_DROPU) {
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
        if (!(e.getDamager() instanceof Player att)) return;
        if (!(e.getEntity() instanceof LivingEntity mt)) return;

        double critMult = mech.critMultiplier(att);
        if (critMult > 1.0 && att.getFallDistance() > 0 && !att.isOnGround()) {
            e.setDamage(e.getDamage() * critMult);
        }

        Ev held = idOf(att.getInventory().getItemInMainHand());
        if (held == null) return;

        switch (held) {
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
            case ZLAMANE_SERCE -> {
                if (!onCd(att, held)) {
                    int ticks = (int) Math.round(valOf(held) * 20);
                    eff(mt, PotionEffectType.SLOW_FALLING, ticks, 1);
                    eff(mt, PotionEffectType.SLOWNESS, ticks, 1);
                    mt.getWorld().playSound(mt.getLocation(), Sound.BLOCK_GLASS_BREAK, 1f, 1.5f);
                    consumeOne(att);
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
                    consumeOne(att);
                }
            }
            case KOSA -> {
                if (mt instanceof Player vp && !onCd(att, held)) {
                    mech.dimension(att, vp);
                }
            }
            case PIEKIELNY_MIECZ -> mech.hellFire(att, mt);
            case ROZDZKA_ILUZJONISTY -> mech.illusionistFangs(att);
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
        if (a == Action.LEFT_CLICK_BLOCK || a == Action.LEFT_CLICK_AIR) {
            Player lp = e.getPlayer();
            Ev lev = idOf(lp.getInventory().getItemInMainHand());
            if (lev == Ev.DYNAMIT && a == Action.LEFT_CLICK_BLOCK && e.getClickedBlock() != null) {
                e.setCancelled(true);
                dynamite(lp, e.getClickedBlock());
            } else if (lev == Ev.ROZDZKA_ILUZJONISTY) {
                mech.illusionistFangs(lp);
            }
            return;
        }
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
            case SAKIEWKA_DROPU -> {
                e.setCancelled(true);
                mech.openPouch(p, p.getInventory().getItemInMainHand());
            }
            case WYRZUTNIA_HYDRO_KLATKI -> {
                e.setCancelled(true);
                if (onCd(p, ev)) return;
                launchFire(p);
                consumeOne(p);
                p.getWorld().playSound(p.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1f, 0.8f);
            }
            case BOMBARDA_MAXIMA -> {
                e.setCancelled(true);
                if (onCd(p, ev)) return;
                launchFire(p);
                consumeOne(p);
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
                dynamite(p, e.getClickedBlock() != null ? e.getClickedBlock() : p.getTargetBlockExact(6));
            }
            case KREW_WAMPIRA -> {
                e.setCancelled(true);
                if (onCd(p, ev)) return;
                p.setHealth(p.getMaxHealth());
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
            case ROG_JEDNOROZCA -> {
                e.setCancelled(true);
                mech.unicorn(p);
            }
            case ROZDZKA_ILUZJONISTY -> {
                e.setCancelled(true);
                mech.illusionistClone(p);
            }
            default -> {
            }
        }
    }



    // ================================================================ pomocnicze (bloki, ruch)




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


    /** Dynamit: niszczy dokladnie jeden blok bedrocka (poza najnizsza warstwa swiata). */
    private void dynamite(Player p, Block target) {
        if (target == null) {
            p.sendActionBar(Component.text("Kliknij dynamitem w bedrock.", NamedTextColor.RED));
            return;
        }
        World w = target.getWorld();
        if (target.getType() != Material.BEDROCK) {
            p.sendActionBar(Component.text("To nie jest skała macierzysta!", NamedTextColor.RED));
            return;
        }
        if (target.getY() <= w.getMinHeight()) {
            p.sendActionBar(Component.text("Najniższej warstwy skały macierzystej nie da się zniszczyć!", NamedTextColor.RED));
            return;
        }
        if (onCd(p, Ev.DYNAMIT)) return;
        Location c = target.getLocation().add(0.5, 0.5, 0.5);
        target.setType(Material.AIR);
        consumeOne(p);
        w.createExplosion(c, 0f, false, false);
        w.spawnParticle(Particle.CLOUD, c, 20, 0.3, 0.3, 0.3, 0.05);
    }

    /** Ognista kula (bez wlasnego wybuchu) - pocisk Hydro Klatki i Bombardy. */
    private void launchFire(Player p) {
        LargeFireball fb = p.launchProjectile(LargeFireball.class);
        fb.setYield(0f);
        fb.setIsIncendiary(false);
    }

    /** Bombarda maxima: maly wybuch jak creeper, bloki rozsypuja sie jako przedmioty obok krateru. */
    private void bombard(Location c, int r, Player shooter) {
        World w = c.getWorld();
        double dropChance = getConfig().getDouble("bombarda.drop-chance", 0.7);
        double fireChance = getConfig().getDouble("bombarda.fire-chance", 0.0);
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
                    if (mech.isShell(b)) continue;
                    List<ItemStack> drops = new ArrayList<>(b.getDrops());
                    b.setType(Material.AIR, false);
                    removed.add(b);
                    if (random.nextDouble() < dropChance) {
                        Location dl = b.getLocation().add(0.5, 0.5, 0.5);
                        for (ItemStack d : drops) {
                            Item it = w.dropItem(dl, d);
                            it.setVelocity(new Vector((random.nextDouble() - 0.5) * 0.5,
                                    0.2 + random.nextDouble() * 0.4, (random.nextDouble() - 0.5) * 0.5));
                        }
                    }
                }
            }
        }
        if (fireChance > 0) {
            for (Block b : removed) {
                if (random.nextDouble() < fireChance && b.getRelative(BlockFace.DOWN).getType().isSolid()) {
                    b.setType(Material.FIRE, false);
                }
            }
        }
        if (shooter != null) {
            w.createExplosion(c, 1.5f, false, false, shooter);
        } else {
            w.createExplosion(c, 1.5f, false, false);
        }
    }


    // ================================================================ pociski

    @EventHandler
    public void onLaunch(ProjectileLaunchEvent e) {
        if (!(e.getEntity().getShooter() instanceof Player p)) return;
        Ev ev = idOf(p.getInventory().getItemInMainHand());
        if (ev == null) ev = idOf(p.getInventory().getItemInOffHand());
        if (ev == null) return;
        // cooldown dla zwyklych rzutow / strzalow
        if (ev == Ev.SNIEZKA || ev == Ev.TURBO_TRAP || ev == Ev.HYDRO_TROJZAB) {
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
        // kazdy pocisk dziala tylko raz (zapobiega podwojnym klatkom / wybuchom)
        pr.getPersistentDataContainer().set(keyProj, PersistentDataType.STRING, "done");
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
                e.setCancelled(true);
                bombard(loc, (int) Math.round(valOf(ev)), shooter);
                pr.remove();
            }
            case WYRZUTNIA_HYDRO_KLATKI -> {
                e.setCancelled(true);
                mech.hydroCage(loc);
                pr.remove();
            }
            case WEDKA_NIELOTA -> {
                if (shooter != null && e.getHitEntity() instanceof Player victim && victim != shooter) {
                    if (!mech.isCursed(victim) && !onCd(shooter, ev)) {
                        mech.curse(victim, shooter);
                    }
                }
            }
            default -> {
            }
        }
    }


    // ================================================================ wedki

    @EventHandler
    public void onFish(PlayerFishEvent e) {
        Player p = e.getPlayer();
        Ev ev = idOf(p.getInventory().getItemInMainHand());
        if (ev == null) ev = idOf(p.getInventory().getItemInOffHand());
        if (ev != Ev.WEDKA_NIELOTA || e.getHook() == null) return;
        if (e.getState() == PlayerFishEvent.State.CAUGHT_ENTITY && e.getCaught() instanceof Player victim && victim != p) {
            if (mech.isCursed(victim)) return;
            if (onCd(p, Ev.WEDKA_NIELOTA)) return;
            mech.curse(victim, p);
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
            if (mech.widmo(e.getPlayer(), e.getBlock().getLocation())) {
                consumeHand(e.getPlayer(), e.getHand());
            }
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
