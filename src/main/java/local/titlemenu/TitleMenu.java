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
    private static final int RESET=40, HELP=44, BACK=36;
    private static final String URL="http://127.0.0.1:28463/FG.zip";
    private final Set<UUID> ready=new HashSet<>(), requested=new HashSet<>(), waiting=new HashSet<>();
    private NamespacedKey selected;
    private HttpServer server;
    private byte[] hash;

    private record Choice(int slot, Material material, String name, NamedTextColor color) {}
    private record Category(int slot, Material icon, String name, NamedTextColor color, List<Choice> choices) {}
    private static final List<Choice> VISUALS=List.of(
        new Choice(10,Material.ENDER_EYE,"ReallyVisuals",GOLD),
        new Choice(12,Material.AMETHYST_CLUSTER,"PulseVisuals",LIGHT_PURPLE),
        new Choice(14,Material.EGG,"MayonezVisuals",YELLOW),
        new Choice(16,Material.ELYTRA,"FlyVisuals",AQUA),
        new Choice(29,Material.SUNFLOWER,"HappyVisuals",GREEN),
        new Choice(31,Material.SWEET_BERRIES,"Ket4upVisuals",RED),
        new Choice(33,Material.QUARTZ,"WhiteVisuals",WHITE)
    );
    private static final List<Category> CATEGORIES=List.of(
        new Category(10,Material.ENCHANTED_GOLDEN_APPLE,"PVP",RED,List.of(
            new Choice(10,Material.ENCHANTED_GOLDEN_APPLE,"Immortal",GOLD),
            new Choice(12,Material.DIAMOND_SWORD,"Duelist",AQUA),
            new Choice(14,Material.SHIELD,"Unbreakable",BLUE),
            new Choice(16,Material.CROSSBOW,"Sniper",DARK_GREEN),
            new Choice(29,Material.TOTEM_OF_UNDYING,"Half a Heart",YELLOW),
            new Choice(31,Material.NETHERITE_AXE,"Critical Hit",DARK_RED),
            new Choice(33,Material.END_CRYSTAL,"Crystal Ace",LIGHT_PURPLE))),
        new Category(12,Material.WITHER_ROSE,"TOXIC",GREEN,List.of(
            new Choice(10,Material.WITHER_ROSE,"Shadow",DARK_PURPLE),
            new Choice(12,Material.SPIDER_EYE,"Tilted",RED),
            new Choice(14,Material.POISONOUS_POTATO,"Venom",GREEN),
            new Choice(16,Material.FERMENTED_SPIDER_EYE,"Salty",LIGHT_PURPLE),
            new Choice(29,Material.TNT,"Rage Quit",DARK_RED),
            new Choice(31,Material.ROTTEN_FLESH,"Skill Issue",GOLD),
            new Choice(33,Material.CREEPER_HEAD,"Toxic",DARK_GREEN))),
        new Category(14,Material.AMETHYST_SHARD,"Symbols",LIGHT_PURPLE,List.of(
            new Choice(10,Material.NETHER_STAR,"★ Star",YELLOW),
            new Choice(12,Material.HEART_OF_THE_SEA,"♥ Heart",RED),
            new Choice(14,Material.AMETHYST_SHARD,"✦ Spark",LIGHT_PURPLE),
            new Choice(16,Material.IRON_SWORD,"⚔ Blades",GRAY),
            new Choice(29,Material.SNOWBALL,"❄ Snowflake",AQUA),
            new Choice(31,Material.GOLDEN_HELMET,"♛ Crown",GOLD),
            new Choice(33,Material.ENDER_PEARL,"∞ Infinity",DARK_AQUA))),
        new Category(16,Material.SLIME_BALL,"Memes",YELLOW,List.of(
            new Choice(10,Material.SLIME_BALL,"Slime",GREEN),
            new Choice(12,Material.BREAD,"Bread Enjoyer",GOLD),
            new Choice(14,Material.PUFFERFISH,"Sus",YELLOW),
            new Choice(16,Material.COOKED_CHICKEN,"Chicken Jockey",WHITE),
            new Choice(29,Material.POTATO,"Potato PC",GOLD),
            new Choice(31,Material.MILK_BUCKET,"Got Milk?",AQUA),
            new Choice(33,Material.TURTLE_HELMET,"Totally Not Lag",DARK_GREEN))),
        new Category(22,Material.ENDER_EYE,"Visuals",GOLD,VISUALS),
        new Category(28,Material.PINK_TULIP,"Mood",LIGHT_PURPLE,List.of(
            new Choice(10,Material.PINK_TULIP,"Dreamer",LIGHT_PURPLE),
            new Choice(12,Material.SUNFLOWER,"Sunshine",YELLOW),
            new Choice(14,Material.RED_BED,"Five More Minutes",RED),
            new Choice(16,Material.COOKIE,"Chill Mode",GOLD),
            new Choice(29,Material.LILY_OF_THE_VALLEY,"Serenity",WHITE),
            new Choice(31,Material.JUKEBOX,"My Own Beat",DARK_PURPLE),
            new Choice(33,Material.HONEY_BOTTLE,"Sweet Life",GOLD))),
        new Category(30,Material.TRIDENT,"Ocean",AQUA,List.of(
            new Choice(10,Material.TRIDENT,"Lord of the Seas",AQUA),
            new Choice(12,Material.PRISMARINE_SHARD,"High Tide",DARK_AQUA),
            new Choice(14,Material.NAUTILUS_SHELL,"Pearl Diver",GOLD),
            new Choice(16,Material.TROPICAL_FISH,"Coral Reef",YELLOW),
            new Choice(29,Material.DARK_OAK_BOAT,"Pirate",DARK_GRAY),
            new Choice(31,Material.HEART_OF_THE_SEA,"Atlantean",BLUE),
            new Choice(33,Material.SEA_LANTERN,"Lighthouse",WHITE))),
        new Category(32,Material.BLAZE_POWDER,"Elements",GOLD,List.of(
            new Choice(10,Material.BLAZE_POWDER,"Blazing",GOLD),
            new Choice(12,Material.AMETHYST_SHARD,"Crystal",LIGHT_PURPLE),
            new Choice(14,Material.WATER_BUCKET,"Whirlpool",AQUA),
            new Choice(16,Material.WIND_CHARGE,"Hurricane",WHITE),
            new Choice(29,Material.MOSS_BLOCK,"Forest Spirit",GREEN),
            new Choice(31,Material.LIGHTNING_ROD,"Thunderlord",YELLOW),
            new Choice(33,Material.MAGMA_CREAM,"Magma",RED))),
        new Category(34,Material.SNOWBALL,"New Year",AQUA,List.of(
            new Choice(10,Material.SNOWBALL,"Frostborn",BLUE),
            new Choice(12,Material.SPRUCE_SAPLING,"Evergreen",GREEN),
            new Choice(14,Material.SWEET_BERRIES,"Santa Claus",RED),
            new Choice(16,Material.BLUE_ICE,"Snow Maiden",AQUA),
            new Choice(29,Material.FIREWORK_ROCKET,"Fireworks",GOLD),
            new Choice(31,Material.CARVED_PUMPKIN,"Snowman",WHITE),
            new Choice(33,Material.GOLDEN_CARROT,"Midnight Wish",YELLOW)))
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
        for(Category category:CATEGORIES)
            for(Choice c:category.choices())if(c.name().equals(name))return label(name,c.color());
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
        String mapped=switch(name){
            case "Всевидящий","REALLYVISUALS" -> "ReallyVisuals";
            case "MayonezVIsuals" -> "MayonezVisuals";
            case "Бессмертный" -> "Immortal";
            case "Тень" -> "Shadow";
            case "Кристалл" -> "Crystal";
            case "Слайм" -> "Slime";
            case "Мечтатель" -> "Dreamer";
            case "Повелитель морей" -> "Lord of the Seas";
            case "Пламенный" -> "Blazing";
            case "Ледяной" -> "Frostborn";
            default -> name;
        };
        if(!mapped.equals(name))data.set(selected,PersistentDataType.STRING,mapped);
        chatTitles.put(p.getUniqueId(),chatText(mapped));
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
        p.openInventory(new Menu(p,styled,null).getInventory());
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
        Category target=menu.category==null?
            CATEGORIES.stream().filter(c->c.slot()==slot).findFirst().orElse(null):null;
        if(target!=null || (menu.category!=null && slot==BACK)){
            Bukkit.getScheduler().runTask(this,()->{
                if(p.isOnline() && p.getOpenInventory().getTopInventory().getHolder()==menu)
                    p.openInventory(new Menu(p,menu.styled,target).getInventory());
            });
            return;
        }
        if(slot==HELP){
            p.sendMessage(Component.text("FG • Открой раздел и выбери титул. Барьер снимает титул. Esc закрывает меню.",GOLD));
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
        private final boolean styled;
        private final Category category;
        List<Choice> choices(){return category==null?List.of():category.choices();}
        Menu(Player player,boolean styled,Category category){
            this.category=category;
            this.styled=styled;
            String heading=category==null?"ТИТУЛЫ":category.name().toUpperCase(Locale.ROOT);
            char background=category==null?'\uE101':(char)(0xE200+category.slot());
            Component title=styled?Component.text("\uE100"+background,WHITE).font(Key.key("fg:menu"))
                :Component.text("       FG ",GOLD).decorate(TextDecoration.BOLD).append(Component.text("• "+heading,DARK_GRAY));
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
            if(category!=null)inv.setItem(BACK,item(Material.ARROW,"Назад",GOLD,"К списку титулов",false));
            else for(Category section:CATEGORIES)
                inv.setItem(section.slot(),item(section.icon(),section.name(),section.color(),"Нажми, чтобы открыть",false));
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
