package local.titlemenu;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.security.MessageDigest;
import java.util.*;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import static net.kyori.adventure.text.format.NamedTextColor.*;

public final class TitleMenu extends JavaPlugin implements Listener {
    private static final UUID PACK=UUID.fromString("863e0458-655f-4504-9bed-073b32f9645d");
    private static final int RESET=40, HELP=44, VISUALS_SLOT=22, BACK=36;
    private static final String URL="http://127.0.0.1:28463/FG.zip";
    private final Set<UUID> ready=new HashSet<>(), requested=new HashSet<>(), waiting=new HashSet<>();
    private NamespacedKey selected;
    private HttpServer server;
    private byte[] hash;

    private record Choice(int slot, Material material, String name, NamedTextColor color) {}
    private static final List<Choice> CHOICES=List.of(
        new Choice(10,Material.ENCHANTED_GOLDEN_APPLE,"Бессмертный",GOLD),
        new Choice(12,Material.WITHER_ROSE,"Тень",DARK_PURPLE),
        new Choice(14,Material.AMETHYST_SHARD,"Кристалл",LIGHT_PURPLE),
        new Choice(16,Material.SLIME_BALL,"Слайм",GREEN),
        new Choice(28,Material.PINK_TULIP,"Мечтатель",LIGHT_PURPLE),
        new Choice(30,Material.TRIDENT,"Повелитель морей",AQUA),
        new Choice(32,Material.BLAZE_POWDER,"Пламенный",GOLD),
        new Choice(34,Material.SNOWBALL,"Ледяной",BLUE)
    );

    private static final List<Choice> VISUALS=List.of(
        new Choice(10,Material.ENDER_EYE,"ReallyVisuals",GOLD),
        new Choice(12,Material.AMETHYST_CLUSTER,"PulseVisuals",LIGHT_PURPLE),
        new Choice(14,Material.EGG,"MayonezVisuals",YELLOW),
        new Choice(16,Material.ELYTRA,"FlyVisuals",AQUA),
        new Choice(29,Material.SUNFLOWER,"HappyVisuals",GREEN),
        new Choice(31,Material.SWEET_BERRIES,"Ket4upVisuals",RED),
        new Choice(33,Material.QUARTZ,"WhiteVisuals",WHITE)
    );
    private static final LegacyComponentSerializer CHAT=LegacyComponentSerializer.builder()
        .character('§').hexColors().useUnusualXRepeatedCharacterHexFormat().build();

    private static Component label(String name,NamedTextColor fallback){
        int[] colors=switch(name){
            case "ReallyVisuals" -> new int[]{0xff7b1d,0xffffff};
            case "PulseVisuals" -> new int[]{0x937aff,0xd3caff};
            case "MayonezVisuals" -> new int[]{0xffdc77,0xfff8dc};
            case "FlyVisuals" -> new int[]{0x80b9ff,0xd3f1ff};
            case "HappyVisuals" -> new int[]{0xffdf49,0x88fa93};
            case "Ket4upVisuals" -> new int[]{0xff4545,0xffac66};
            case "WhiteVisuals" -> new int[]{0xffffff,0xb6c4da};
            default -> null;
        };
        if(colors==null)return text(name,fallback);
        int split=name.length()-7;
        return text(name.substring(0,split),WHITE).color(TextColor.color(colors[0]))
            .append(text(name.substring(split),WHITE).color(TextColor.color(colors[1])));
    }

    private static Component titleOf(String name){
        for(var list:List.of(CHOICES,VISUALS))
            for(Choice c:list)if(c.name().equals(name))return label(name,c.color());
        return Component.empty();
    }

    // DreamChat can resolve placeholders on an async chat thread.
    private final Map<UUID,String> chatTitles=new java.util.concurrent.ConcurrentHashMap<>();
    private TitleExpansion expansion;

    private final class TitleExpansion extends me.clip.placeholderapi.expansion.PlaceholderExpansion {
        @Override public String getIdentifier(){return "fgtitle";}
        @Override public String getAuthor(){return "FG";}
        @Override public String getVersion(){return getPluginMeta().getVersion();}
        @Override public boolean persist(){return true;}
        @Override public String onRequest(OfflinePlayer player,String parameter){
            if(!"chat".equalsIgnoreCase(parameter))return null;
            return player==null?"":chatTitles.getOrDefault(player.getUniqueId(),"");
        }
    }

    private static String chatText(String name){
        String value=CHAT.serialize(titleOf(name));
        return value.isEmpty()?"":" "+value+"§r";
    }

    private void refresh(Player p){
        var data=p.getPersistentDataContainer();
        String name=data.getOrDefault(selected,PersistentDataType.STRING,"");
        if(name.equals("Всевидящий") || name.equals("REALLYVISUALS")){
            name="ReallyVisuals";
            data.set(selected,PersistentDataType.STRING,name);
        }
        if(name.equals("MayonezVIsuals")){
            name="MayonezVisuals";
            data.set(selected,PersistentDataType.STRING,name);
        }
        chatTitles.put(p.getUniqueId(),chatText(name));
    }

    @EventHandler public void join(org.bukkit.event.player.PlayerJoinEvent e){refresh(e.getPlayer());}

    @Override public void onEnable(){
        selected=new NamespacedKey(this,"title");
        for(Player player:Bukkit.getOnlinePlayers())refresh(player);
        expansion=new TitleExpansion();
        if(!expansion.register())throw new IllegalStateException("Cannot register fgtitle");
        getServer().getPluginManager().registerEvents(this,this);
        Bukkit.getScheduler().runTaskTimer(this,()->{
            for(Player player:Bukkit.getOnlinePlayers()){
                if(player.getOpenInventory().getTopInventory().getHolder() instanceof Menu menu)
                    menu.updateInfo(player);
            }
        },40L,40L);
        try(var in=Objects.requireNonNull(getResource("FG.zip"))){
            byte[] data=in.readAllBytes();
            hash=MessageDigest.getInstance("SHA-1").digest(data);
            server=HttpServer.create(new InetSocketAddress("127.0.0.1",28463),4);
            server.createContext("/FG.zip",exchange->{
                try(exchange){
                    if(!exchange.getRequestURI().getPath().equals("/FG.zip") || !exchange.getRequestMethod().equals("GET")){
                        exchange.sendResponseHeaders(404,-1);return;
                    }
                    exchange.getResponseHeaders().set("Content-Type","application/zip");
                    exchange.sendResponseHeaders(200,data.length);
                    exchange.getResponseBody().write(data);
                }
            });
            server.start();
        }catch(Exception e){
            getLogger().warning("Оформление FG доступно только вручную: "+e.getMessage());
            server=null;
        }
    }

    @Override public boolean onCommand(CommandSender sender,Command command,String label,String[] args){
        if(!(sender instanceof Player p)){
            sender.sendMessage("Открыть меню можно только в игре.");return true;
        }
        UUID id=p.getUniqueId();
        if(args.length==1 && args[0].equalsIgnoreCase("fg")){
            open(p,true);return true; // For clients with the standalone pack installed.
        }
        if(args.length!=0){p.sendMessage(Component.text("/titul или /tituls",YELLOW));return true;}
        if(server!=null && p.getAddress()!=null && p.getAddress().getAddress().getHostAddress().equals("127.0.0.1")
                && requested.add(id)){
            waiting.add(id);
            p.addResourcePack(PACK,URL,hash,"Оформление меню титулов FG",false);
            Bukkit.getScheduler().runTaskLater(this,()->{
                if(waiting.remove(id) && p.isOnline()) open(p,false);
            },240L);
        }else if(!waiting.contains(id)) open(p,ready.contains(id));
        return true;
    }

    private void open(Player p,boolean styled){
        p.openInventory(new Menu(p,styled,false).getInventory());
    }

    @EventHandler public void packStatus(PlayerResourcePackStatusEvent e){
        if(!PACK.equals(e.getID()))return;
        Player p=e.getPlayer();
        UUID id=p.getUniqueId();
        switch(e.getStatus()){
            case ACCEPTED, DOWNLOADED -> {return;}
            case SUCCESSFULLY_LOADED -> ready.add(id);
            default -> ready.remove(id);
        }
        if(waiting.remove(id)) Bukkit.getScheduler().runTask(this,()->{
            if(p.isOnline())open(p,ready.contains(id));
        });
    }

    @EventHandler public void quit(PlayerQuitEvent e){
        UUID id=e.getPlayer().getUniqueId();
        ready.remove(id);requested.remove(id);waiting.remove(id);chatTitles.remove(id);
    }

    @EventHandler public void click(InventoryClickEvent e){
        Inventory top=e.getView().getTopInventory();
        if(!(top.getHolder() instanceof Menu menu))return;
        e.setCancelled(true);
        if(!(e.getWhoClicked() instanceof Player p))return;
        int slot=e.getRawSlot();
        if(slot==(menu.visuals?BACK:VISUALS_SLOT)){
            Bukkit.getScheduler().runTask(this,()->{
                if(p.isOnline() && p.getOpenInventory().getTopInventory().getHolder()==menu)
                    p.openInventory(new Menu(p,menu.styled,!menu.visuals).getInventory());
            });
            return;
        }
        if(slot==HELP){
            p.sendMessage(Component.text("FG • Выбери титул нажатием. Барьер снимает титул. Esc закрывает меню.",GOLD));
            return;
        }
        if(slot==RESET){
            p.getPersistentDataContainer().remove(selected);
            p.sendActionBar(Component.text("Титул снят",RED));
            refresh(p);menu.paint(p);return;
        }
        for(Choice c:menu.choices())if(c.slot()==slot){
            p.getPersistentDataContainer().set(selected,PersistentDataType.STRING,c.name());
            p.sendActionBar(Component.text("Выбран титул «"+c.name()+"»",c.color()));
            refresh(p);menu.paint(p);return;
        }
    }

    @EventHandler public void drag(InventoryDragEvent e){
        if(e.getView().getTopInventory().getHolder() instanceof Menu)e.setCancelled(true);
    }

    @Override public void onDisable(){
        if(expansion!=null && expansion.isRegistered())expansion.unregister();
        if(server!=null)server.stop(0);
        for(Player p:Bukkit.getOnlinePlayers()){
            if(p.getOpenInventory().getTopInventory().getHolder() instanceof Menu)p.closeInventory();
            if(requested.contains(p.getUniqueId()))p.removeResourcePack(PACK);
        }
    }

    private static Component text(String name,NamedTextColor color){
        return Component.text(name,color).decoration(TextDecoration.ITALIC,false);
    }

    private static ItemStack item(Material type,String name,NamedTextColor color,String tip,boolean active){
        ItemStack stack=new ItemStack(type);
        stack.editMeta(meta->{
            Component label=label(name,color);
            meta.displayName(label.decorate(TextDecoration.BOLD));
            meta.lore(List.of(text(tip,active?GREEN:GRAY)));
            meta.setEnchantmentGlintOverride(active);
            meta.addItemFlags(org.bukkit.inventory.ItemFlag.HIDE_ATTRIBUTES);
        });
        return stack;
    }

    private final class Menu implements InventoryHolder {
        private final Inventory inv;
        private final boolean styled,visuals;
        List<Choice> choices(){return visuals?VISUALS:CHOICES;}
        Menu(Player player,boolean styled,boolean visuals){
            this.visuals=visuals;
            this.styled=styled;
            Component title=styled?Component.text(visuals?"\uE100\uE102":"\uE100\uE101",WHITE).font(Key.key("fg:menu"))
                :Component.text("       FG ",GOLD).decorate(TextDecoration.BOLD).append(Component.text(visuals?"• ВИЗУАЛЫ":"• ТИТУЛЫ",DARK_GRAY));
            inv=Bukkit.createInventory(this,54,title);
            if(!styled){
                for(int s=0;s<54;s++){
                    int x=s%9,y=s/9;
                    Material type=x==0||x==8||y==0||y==5?
                        ((x+y)%2==0?Material.ORANGE_STAINED_GLASS_PANE:Material.YELLOW_STAINED_GLASS_PANE)
                        :Material.LIGHT_GRAY_STAINED_GLASS_PANE;
                    ItemStack pane=new ItemStack(type);
                    pane.editMeta(meta->meta.setHideTooltip(true));
                    inv.setItem(s,pane);
                }
            }
            if(visuals)inv.setItem(BACK,item(Material.ARROW,"Назад",GOLD,"К списку титулов",false));
            else inv.setItem(VISUALS_SLOT,item(Material.ENDER_EYE,"Визуалы",GOLD,"Нажми, чтобы открыть",false));
            ItemStack reset=new ItemStack(Material.BARRIER);
            reset.editMeta(meta->{
                meta.displayName(text("Снять титул",RED));
                meta.lore(List.of(text("Купленные титулы сохранятся.",GRAY)));
            });
            inv.setItem(RESET,reset);
            paint(player);
        }
        void paint(Player p){
            String current=p.getPersistentDataContainer().getOrDefault(selected,PersistentDataType.STRING,"");
            for(Choice c:choices()){
                boolean active=current.equals(c.name());
                inv.setItem(c.slot(),item(c.material(),c.name(),c.color(),active?"✓ Выбран":"Нажми, чтобы выбрать",active));
            }
            updateInfo(p);
        }

        private Integer shownBalance;
        private String shownTitle;
        void updateInfo(Player p){
            int points=org.black_ixx.playerpoints.PlayerPoints.getInstance().getAPI().look(p.getUniqueId());
            String current=p.getPersistentDataContainer().getOrDefault(selected,PersistentDataType.STRING,"");
            if(Objects.equals(shownBalance,points) && current.equals(shownTitle))return;
            String balance=java.text.NumberFormat.getIntegerInstance(Locale.US).format(points);
            Component title=current.isEmpty()?text("Нет",GRAY):titleOf(current);
            ItemStack help=new ItemStack(Material.BOOK);
            help.editMeta(meta->{
                if(styled)meta.setItemModel(new NamespacedKey("fg","help"));
                meta.displayName(text("ИНФОРМАЦИЯ",GOLD));
                meta.lore(List.of(Component.empty(),
                    text("Ваш баланс: ",WHITE).append(text(balance,GOLD)).append(text(" \uA403",WHITE)),
                    text("Активный титул: ",WHITE).append(title)));
            });
            shownBalance=points;
            shownTitle=current;
            inv.setItem(HELP,help);
        }
        @Override public Inventory getInventory(){return inv;}
    }
}
