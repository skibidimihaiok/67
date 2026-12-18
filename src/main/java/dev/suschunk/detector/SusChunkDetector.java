package dev.suschunk.detector;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.*;

public final class SusChunkDetector extends JavaPlugin implements Listener {
    private final MiniMessage mm = MiniMessage.miniMessage();
    private NamespacedKey actionKey, toolKey;
    private final Map<UUID, ScanTask> active = new HashMap<>();
    private final Map<UUID, List<Finding>> results = new HashMap<>();

    @Override public void onEnable() {
        saveDefaultConfig();
        actionKey = new NamespacedKey(this, "action");\n        toolKey = new NamespacedKey(this, "suschunk_tool");
        Bukkit.getPluginManager().registerEvents(this, this);
    }
    @Override public void onDisable() { active.values().forEach(BukkitRunnable::cancel); active.clear(); }

    private Component c(String s) { return mm.deserialize(s); }
    private ItemStack item(Material mat, String name, String action, String... lore) {
        ItemStack it = new ItemStack(mat); ItemMeta meta = it.getItemMeta();
        meta.displayName(c(name)); meta.lore(Arrays.stream(lore).map(this::c).toList());
        if (action != null) meta.getPersistentDataContainer().set(actionKey, PersistentDataType.STRING, action);
        it.setItemMeta(meta); return it;
    }
    private void background(Inventory inv) {
        ItemStack pane = item(Material.BLACK_STAINED_GLASS_PANE, " ", null);
        for (int i=0;i<inv.getSize();i++) inv.setItem(i,pane);\n        ItemStack edge = item(Material.RED_STAINED_GLASS_PANE, " ", null);\n        for (int i=0;i<inv.getSize();i++) if(i<9 || i>=inv.getSize()-9 || i%9==0 || i%9==8) inv.setItem(i,edge);
    }
    private Inventory menu(Player p, String title, int size) {
        Inventory inv = Bukkit.createInventory(new Holder(), size, c(title)); background(inv); return inv;
    }
    private void dashboard(Player p) {
        Inventory inv=menu(p,"<gradient:#ff2525:#7a0000><bold>DOOMSDAY</bold></gradient> <dark_gray>»</dark_gray> <white>SUSCHUNK</white>",54);
        inv.setItem(10,item(Material.COMPASS,"<#ff4545><bold>START SCAN</bold>","scan-menu","<gray>Inspect nearby chunks","<yellow>Click to configure"));
        inv.setItem(12,item(Material.WRITABLE_BOOK,"<#ff4545><bold>LATEST FINDINGS</bold>","results","<gray>Review suspicious chunks","<yellow>Click to open"));
        inv.setItem(14,item(Material.REDSTONE_TORCH,"<#ff4545><bold>CONFIGURATION</bold>","settings","<gray>Radius, threshold and workload","<yellow>Click to edit"));
        inv.setItem(16,item(Material.NETHER_STAR,"<white><bold>DETECTION GUIDE</bold>",null,"<gray>Server-side block heuristics","<gray>Findings require admin review"));
        inv.setItem(31,item(Material.OBSERVER,"<white><bold>SCANNER STATUS</bold>",null,
            "<gray>World: <white>"+p.getWorld().getName(),
            "<gray>Chunk: <white>"+p.getLocation().getChunk().getX()+", "+p.getLocation().getChunk().getZ(),
            "<gray>Scanner: "+(active.containsKey(p.getUniqueId())?"<yellow>RUNNING":"<green>IDLE")));
        inv.setItem(49,item(Material.BARRIER,"<red>Close","close"));
        p.openInventory(inv);
    }
    private void scanMenu(Player p) {
        Inventory inv=menu(p,"<dark_red><bold>SCAN CONTROL",27);
        int radius=getConfig().getInt("scan.default-radius",2);
        inv.setItem(11,item(Material.MAP,"<#a78bfa><bold>Radius: "+radius+" chunks</bold>","radius","<gray>Click to cycle radius"));
        inv.setItem(13,item(Material.RED_CONCRETE,"<red><bold>EXECUTE SCAN</bold>","scan","<gray>Scans around your current chunk"));
        inv.setItem(15,item(Material.ARROW,"<white>Back","home"));
        p.openInventory(inv);
    }
    private void settings(Player p) {
        Inventory inv=menu(p,"<dark_red><bold>MODULE SETTINGS",27);
        inv.setItem(10,item(Material.REDSTONE,"<#ff4545><bold>THRESHOLD: "+getConfig().getInt("scan.suspicious-score",14)+"</bold>","threshold","<gray>Lower = more sensitive"));
        inv.setItem(12,item(Material.REPEATER,"<#ff4545><bold>SCAN SPEED: "+getConfig().getInt("scan.blocks-per-tick",1400)+"</bold>","workload","<gray>Blocks inspected per tick"));
        inv.setItem(14,item(Material.DEEPSLATE,"<#ff4545><bold>MINIMUM Y: "+getConfig().getInt("scan.min-y",-50)+"</bold>","depth","<gray>Lowest scanned level"));
        inv.setItem(16,item(Material.ARROW,"<white>Back","home"));
        p.openInventory(inv);
    }
    private void showResults(Player p) {
        Inventory inv=menu(p,"<dark_red><bold>SCAN INTELLIGENCE",54);
        List<Finding> list=results.getOrDefault(p.getUniqueId(),List.of()); int slot=10;
        for(Finding f:list.stream().limit(28).toList()) {
            inv.setItem(slot,item(f.score>=getConfig().getInt("scan.suspicious-score",14)?Material.RED_CONCRETE:Material.YELLOW_CONCRETE,
                (f.score>=getConfig().getInt("scan.suspicious-score",14)?"<red><bold>Flagged chunk":"<yellow><bold>Review chunk")+"</bold>",null,
                "<gray>World: <white>"+f.world,"<gray>Chunk: <white>"+f.x+", "+f.z,
                "<gray>Score: <white>"+f.score,"<gray>Indicators: <white>"+String.join(", ",f.indicators)));
            slot++; if(slot==17||slot==26||slot==35||slot==44) slot+=2;
        }
        inv.setItem(49,item(Material.ARROW,"<white>Back","home")); p.openInventory(inv);
    }

    @Override public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if(!(sender instanceof Player p)){sender.sendMessage("Player only.");return true;}
        if(!p.hasPermission("suschunk.admin")){p.sendMessage(c("<red>No permission."));return true;}
        if(args.length>0&&args[0].equalsIgnoreCase("tool")){p.getInventory().addItem(createTool());p.sendMessage(c("<red>SusChunk Control Unit added to your inventory."));return true;}\n        if(args.length>0&&args[0].equalsIgnoreCase("reload")){reloadConfig();p.sendMessage(c("<green>Configuration reloaded."));return true;}
        if(args.length>0&&args[0].equalsIgnoreCase("scan")){int r=getConfig().getInt("scan.default-radius",2);if(args.length>1)try{r=Integer.parseInt(args[1]);}catch(NumberFormatException ignored){} startScan(p,r);return true;}
        dashboard(p);return true;
    }

    private ItemStack createTool() {\n        Material material; try { material=Material.valueOf(getConfig().getString("tool.material","COMPASS").toUpperCase(Locale.ROOT)); } catch(Exception ex) { material=Material.COMPASS; }\n        ItemStack stack=new ItemStack(material); ItemMeta meta=stack.getItemMeta();\n        meta.displayName(c(getConfig().getString("tool.name","<red><bold>DOOMSDAY // SUSCHUNK UNIT</bold></red>")));\n        meta.lore(getConfig().getStringList("tool.lore").stream().map(this::c).toList());\n        meta.getPersistentDataContainer().set(toolKey,PersistentDataType.BYTE,(byte)1); stack.setItemMeta(meta); return stack;\n    }\n    @EventHandler public void interact(PlayerInteractEvent e) {\n        if(e.getHand()!=org.bukkit.inventory.EquipmentSlot.HAND)return; ItemStack held=e.getItem();\n        if(held==null||!held.hasItemMeta()||!held.getItemMeta().getPersistentDataContainer().has(toolKey,PersistentDataType.BYTE))return;\n        if((e.getAction()==org.bukkit.event.block.Action.RIGHT_CLICK_AIR || e.getAction()==org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK)) { e.setCancelled(true); Player p=e.getPlayer(); if(p.hasPermission("suschunk.admin"))dashboard(p); else p.sendMessage(c("<red>No permission.")); }\n    }\n\n    @EventHandler public void click(InventoryClickEvent e) {
        if(!(e.getInventory().getHolder() instanceof Holder))return;
        e.setCancelled(true); if(!(e.getWhoClicked() instanceof Player p))return;
        ItemStack it=e.getCurrentItem(); if(it==null||!it.hasItemMeta())return;
        String a=it.getItemMeta().getPersistentDataContainer().get(actionKey,PersistentDataType.STRING); if(a==null)return;
        switch(a) {
            case "home" -> dashboard(p); case "scan-menu" -> scanMenu(p); case "settings" -> settings(p);
            case "results" -> showResults(p); case "close" -> p.closeInventory();
            case "radius" -> {int v=getConfig().getInt("scan.default-radius",2),max=getConfig().getInt("scan.max-radius",5);getConfig().set("scan.default-radius",v>=max?0:v+1);saveConfig();scanMenu(p);}
            case "threshold" -> {int v=getConfig().getInt("scan.suspicious-score",14);getConfig().set("scan.suspicious-score",v<=6?24:v-3);saveConfig();settings(p);}
            case "workload" -> {int v=getConfig().getInt("scan.blocks-per-tick",1400);getConfig().set("scan.blocks-per-tick",v>=3200?600:v+400);saveConfig();settings(p);}
            case "depth" -> {int v=getConfig().getInt("scan.min-y",-50);getConfig().set("scan.min-y",v>=-10?-60:v+10);saveConfig();settings(p);}
            case "scan" -> {p.closeInventory();startScan(p,getConfig().getInt("scan.default-radius",2));}
        }
    }
    @EventHandler public void drag(InventoryDragEvent e){if(e.getInventory().getHolder() instanceof Holder)e.setCancelled(true);}

    private void startScan(Player p,int requested) {
        UUID id=p.getUniqueId(); if(active.containsKey(id)){p.sendMessage(c("<yellow>Scan already running."));return;}
        int radius=Math.max(0,Math.min(getConfig().getInt("scan.max-radius",5),requested));
        World w=p.getWorld(); int cx=p.getLocation().getChunk().getX(),cz=p.getLocation().getChunk().getZ();
        List<int[]> chunks=new ArrayList<>(); for(int x=cx-radius;x<=cx+radius;x++)for(int z=cz-radius;z<=cz+radius;z++)chunks.add(new int[]{x,z});
        ScanTask task=new ScanTask(p,w,chunks);active.put(id,task);
        p.sendMessage(c("<#a78bfa>Scan started:</#a78bfa> <white>"+chunks.size()+" chunks"));task.runTaskTimer(this,1L,1L);
    }
    private final class ScanTask extends BukkitRunnable {
        final Player player; final World world; final List<int[]> chunks; final List<Finding> found=new ArrayList<>();
        int ci=0,bi=0,score=0; Chunk chunk; final Set<String> indicators=new LinkedHashSet<>();
        final int minY,maxY,budget;
        ScanTask(Player p,World w,List<int[]> list){player=p;world=w;chunks=list;minY=Math.max(w.getMinHeight(),getConfig().getInt("scan.min-y",-50));maxY=Math.min(w.getMaxHeight()-1,getConfig().getInt("scan.max-y",50));budget=Math.max(100,getConfig().getInt("scan.blocks-per-tick",1400));}
        @Override public void run(){
            if(!player.isOnline()||!player.hasPermission("suschunk.admin")){finish();return;}
            int left=budget;
            while(left>0&&ci<chunks.size()){
                if(chunk==null){int[] xy=chunks.get(ci);chunk=world.getChunkAt(xy[0],xy[1]);bi=0;score=0;indicators.clear();}
                int total=256*Math.max(1,maxY-minY+1),n=Math.min(left,total-bi);
                for(int k=0;k<n;k++,bi++){int y=minY+bi/256,rem=bi%256;Block b=chunk.getBlock(rem%16,y,rem/16);Material m=b.getType();int weight=weight(m);if(weight>0){score+=weight;indicators.add(category(m));}}
                left-=n;
                if(bi>=total){if(score>0)found.add(new Finding(world.getName(),chunk.getX(),chunk.getZ(),score,List.copyOf(indicators)));chunk=null;ci++;}
            }
            if(ci>=chunks.size())finish();
        }
        private int weight(Material m){
            if(m==Material.CHEST||m==Material.TRAPPED_CHEST||m==Material.BARREL||m.name().endsWith("SHULKER_BOX"))return 5;
            if(m==Material.SPAWNER)return 8;
            if(m==Material.HOPPER||m==Material.DROPPER||m==Material.DISPENSER)return 3;
            if(m==Material.FURNACE||m==Material.BLAST_FURNACE||m==Material.SMOKER||m==Material.CRAFTING_TABLE||m==Material.ANVIL||m==Material.ENCHANTING_TABLE||m==Material.BREWING_STAND)return 2;
            if(m==Material.OBSERVER||m==Material.REPEATER||m==Material.COMPARATOR||m==Material.REDSTONE_WIRE)return 1;
            return 0;
        }
        private String category(Material m){if(m==Material.CHEST||m==Material.TRAPPED_CHEST||m==Material.BARREL||m.name().endsWith("SHULKER_BOX"))return "Storage";if(m==Material.SPAWNER)return "Spawner";if(m==Material.HOPPER||m==Material.DROPPER||m==Material.DISPENSER)return "Automation";if(m.name().contains("FURNACE")||m==Material.SMOKER||m==Material.CRAFTING_TABLE||m==Material.BREWING_STAND)return "Utility";return "Redstone";}
        private void finish(){cancel();active.remove(player.getUniqueId());found.sort(Comparator.comparingInt((Finding f)->f.score).reversed());results.put(player.getUniqueId(),List.copyOf(found));if(player.isOnline()){long flagged=found.stream().filter(f->f.score>=getConfig().getInt("scan.suspicious-score",14)).count();player.sendMessage(c("<green>Scan complete.</green> <white>"+chunks.size()+" chunks checked; "+flagged+" flagged; "+found.size()+" with indicators."));player.sendMessage(c("<gray>Open /suschunk → Latest findings."));}}
    }
    private record Finding(String world,int x,int z,int score,List<String> indicators){}
    private static final class Holder implements InventoryHolder { @Override public Inventory getInventory(){return null;} }
}
