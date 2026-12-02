package pl.eventowki;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Panel (GUI): brania eventowek oraz zmiany cooldownow i "hitow". Komenda: /eventowka (lub /eventowka panel). */
public class Panel implements Listener {

    private static final int PER_PAGE = 45;

    private final AnarchiaEventowki pl;

    static class PanelHolder implements InventoryHolder {
        final int page;
        Inventory inv;

        PanelHolder(int page) {
            this.page = page;
        }

        @Override
        public Inventory getInventory() {
            return inv;
        }
    }

    static class EditHolder implements InventoryHolder {
        final Ev ev;
        final int backPage;
        Inventory inv;

        EditHolder(Ev ev, int backPage) {
            this.ev = ev;
            this.backPage = backPage;
        }

        @Override
        public Inventory getInventory() {
            return inv;
        }
    }

    Panel(AnarchiaEventowki pl) {
        this.pl = pl;
    }

    // ================================================================ budowa

    private String fmt(double v) {
        if (Math.abs(v - Math.rint(v)) < 0.0001) {
            return String.valueOf((long) Math.rint(v));
        }
        return String.format(Locale.ROOT, "%.2f", v);
    }

    private ItemStack btn(Material m, String name, String... lore) {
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

    /** Przedmiot z opisem panelu (cooldown, hity, instrukcja). */
    private ItemStack display(Ev ev) {
        ItemStack it = pl.create(ev, 1);
        ItemMeta m = it.getItemMeta();
        List<Component> base = m.lore();
        List<Component> lore = base == null ? new ArrayList<Component>() : new ArrayList<Component>(base);
        lore.add(pl.legacy("&r"));
        lore.add(pl.legacy("&e&lPANEL"));
        lore.add(pl.legacy("&7Cooldown: &f" + pl.cdOf(ev) + "s"));
        if (ev.hasValue()) {
            lore.add(pl.legacy("&7Hity: &f" + fmt(pl.valOf(ev)) + " &8(" + ev.valLabel + ")"));
        } else {
            lore.add(pl.legacy("&7Hity: &8brak"));
        }
        lore.add(pl.legacy("&aLPM &7- weź przedmiot &8(Shift+LPM: 8 szt.)"));
        lore.add(pl.legacy("&bPPM &7- edytuj cooldown i hity"));
        m.lore(lore);
        it.setItemMeta(m);
        return it;
    }

    void open(Player p, int page) {
        Ev[] all = Ev.values();
        int pages = (all.length + PER_PAGE - 1) / PER_PAGE;
        final int pg = Math.max(0, Math.min(page, pages - 1));
        PanelHolder h = new PanelHolder(pg);
        Inventory inv = Bukkit.createInventory(h, 54, pl.legacy("&8Panel eventówek &7(" + (pg + 1) + "/" + pages + ")"));
        h.inv = inv;
        for (int i = 0; i < PER_PAGE; i++) {
            int idx = pg * PER_PAGE + i;
            if (idx >= all.length) break;
            inv.setItem(i, display(all[idx]));
        }
        ItemStack filler = btn(Material.GRAY_STAINED_GLASS_PANE, "&7");
        for (int i = 45; i < 54; i++) inv.setItem(i, filler);
        if (pg > 0) inv.setItem(45, btn(Material.ARROW, "&aPoprzednia strona"));
        if (pg < pages - 1) inv.setItem(53, btn(Material.ARROW, "&aNastępna strona"));
        inv.setItem(49, btn(Material.BARRIER, "&cZamknij"));
        p.openInventory(inv);
    }

    void openEdit(Player p, Ev ev, int backPage) {
        EditHolder h = new EditHolder(ev, backPage);
        Inventory inv = Bukkit.createInventory(h, 36, pl.legacy("&8Edycja: " + ev.name));
        h.inv = inv;
        renderEdit(h);
        p.openInventory(inv);
    }

    private void renderEdit(EditHolder h) {
        Inventory inv = h.inv;
        Ev ev = h.ev;
        ItemStack filler = btn(Material.GRAY_STAINED_GLASS_PANE, "&7");
        for (int i = 0; i < 36; i++) inv.setItem(i, filler);

        inv.setItem(4, display(ev));

        // cooldown
        inv.setItem(9, btn(Material.RED_STAINED_GLASS_PANE, "&c-60s"));
        inv.setItem(10, btn(Material.RED_STAINED_GLASS_PANE, "&c-10s"));
        inv.setItem(11, btn(Material.RED_STAINED_GLASS_PANE, "&c-1s"));
        inv.setItem(13, btn(Material.CLOCK, "&eCooldown: &f" + pl.cdOf(ev) + "s",
                "&8 » &7Czas oczekiwania po użyciu", "&8 » &70 = brak cooldownu"));
        inv.setItem(15, btn(Material.LIME_STAINED_GLASS_PANE, "&a+1s"));
        inv.setItem(16, btn(Material.LIME_STAINED_GLASS_PANE, "&a+10s"));
        inv.setItem(17, btn(Material.LIME_STAINED_GLASS_PANE, "&a+60s"));

        // hity
        if (ev.hasValue()) {
            double fine = ev.step;
            double coarse = ev.step * 10;
            inv.setItem(19, btn(Material.RED_STAINED_GLASS_PANE, "&c-" + fmt(coarse)));
            inv.setItem(20, btn(Material.RED_STAINED_GLASS_PANE, "&c-" + fmt(fine)));
            inv.setItem(22, btn(Material.PAPER, "&eHity: &f" + fmt(pl.valOf(ev)),
                    "&8 » &7" + ev.valLabel, "&8 » &7Domyślnie: &f" + fmt(ev.val)));
            inv.setItem(24, btn(Material.LIME_STAINED_GLASS_PANE, "&a+" + fmt(fine)));
            inv.setItem(25, btn(Material.LIME_STAINED_GLASS_PANE, "&a+" + fmt(coarse)));
        } else {
            inv.setItem(22, btn(Material.BARRIER, "&7Ten przedmiot nie ma hitów"));
        }

        inv.setItem(27, btn(Material.ARROW, "&7Wróć do listy"));
        inv.setItem(31, btn(Material.LAVA_BUCKET, "&cPrzywróć domyślne",
                "&8 » &7Cooldown: &f" + (ev.cd < 0 ? 0 : ev.cd) + "s",
                "&8 » &7Hity: &f" + (ev.hasValue() ? fmt(ev.val) : "brak")));
        inv.setItem(35, btn(Material.CHEST, "&aWeź przedmiot"));
    }

    // ================================================================ klikniecia

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        InventoryHolder holder = e.getView().getTopInventory().getHolder();
        if (!(holder instanceof PanelHolder) && !(holder instanceof EditHolder)) return;
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (!p.hasPermission("eventowki.admin")) {
            p.closeInventory();
            return;
        }
        if (e.getClickedInventory() == null || e.getClickedInventory() != e.getView().getTopInventory()) return;
        int slot = e.getSlot();
        if (holder instanceof PanelHolder ph) {
            handlePanel(p, ph, slot, e.getClick());
        } else if (holder instanceof EditHolder eh) {
            handleEdit(p, eh, slot);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        InventoryHolder holder = e.getView().getTopInventory().getHolder();
        if (holder instanceof PanelHolder || holder instanceof EditHolder) {
            e.setCancelled(true);
        }
    }

    private void click(Player p) {
        p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 1.2f);
    }

    private void handlePanel(Player p, PanelHolder h, int slot, ClickType type) {
        Ev[] all = Ev.values();
        if (slot < PER_PAGE) {
            int idx = h.page * PER_PAGE + slot;
            if (idx >= all.length) return;
            Ev ev = all[idx];
            if (type == ClickType.LEFT) {
                pl.giveEv(p, ev, 1);
                click(p);
            } else if (type == ClickType.SHIFT_LEFT) {
                pl.giveEv(p, ev, 8);
                click(p);
            } else if (type == ClickType.RIGHT || type == ClickType.SHIFT_RIGHT) {
                click(p);
                openEdit(p, ev, h.page);
            }
            return;
        }
        if (slot == 45 && h.page > 0) {
            click(p);
            open(p, h.page - 1);
        } else if (slot == 53) {
            int pages = (all.length + PER_PAGE - 1) / PER_PAGE;
            if (h.page < pages - 1) {
                click(p);
                open(p, h.page + 1);
            }
        } else if (slot == 49) {
            p.closeInventory();
        }
    }

    private void handleEdit(Player p, EditHolder h, int slot) {
        Ev ev = h.ev;
        int cdDelta = 0;
        switch (slot) {
            case 9 -> cdDelta = -60;
            case 10 -> cdDelta = -10;
            case 11 -> cdDelta = -1;
            case 15 -> cdDelta = 1;
            case 16 -> cdDelta = 10;
            case 17 -> cdDelta = 60;
            default -> {
            }
        }
        if (cdDelta != 0) {
            pl.setCd(ev, pl.cdOf(ev) + cdDelta);
            click(p);
            renderEdit(h);
            return;
        }

        double valDelta = 0;
        if (ev.hasValue()) {
            switch (slot) {
                case 19 -> valDelta = -ev.step * 10;
                case 20 -> valDelta = -ev.step;
                case 24 -> valDelta = ev.step;
                case 25 -> valDelta = ev.step * 10;
                default -> {
                }
            }
        }
        if (valDelta != 0) {
            pl.setVal(ev, Math.max(ev.step, pl.valOf(ev) + valDelta));
            click(p);
            renderEdit(h);
            return;
        }

        if (slot == 27) {
            click(p);
            open(p, h.backPage);
        } else if (slot == 31) {
            pl.resetItem(ev);
            click(p);
            renderEdit(h);
        } else if (slot == 35) {
            pl.giveEv(p, ev, 1);
            click(p);
        }
    }
}
