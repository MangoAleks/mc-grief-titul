package local.titlemenu;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.security.MessageDigest;
import java.util.*;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.event.ClickCallback;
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
    private static final int YES=20, PREVIEW=22, NO=24;
    private static final String COST=Purchase.PRICE+" риликов";
    private NamespacedKey selected,sortKey;
    private final Map<UUID,Long> shuffleSeeds=new HashMap<>();
    private final Map<String,NamespacedKey> ownership=new HashMap<>();

    private boolean owns(Player p,String name){
        NamespacedKey key=ownership.get(name);
        return key!=null && p.getPersistentDataContainer().has(key,PersistentDataType.BYTE);
    }

    private void equip(Player p,Choice choice){
        if(!owns(p,choice.name()))return;
        p.getPersistentDataContainer().set(selected,PersistentDataType.STRING,choice.name());
        refresh(p);
        p.sendActionBar(Component.text("Выбран титул «"+choice.name()+"»",choice.color()));
    }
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
            new Choice(10,Material.ENCHANTED_GOLDEN_APPLE,"God Mode",GOLD),
            new Choice(12,Material.DIAMOND_SWORD,"Fighter",AQUA),
            new Choice(14,Material.MACE,"BONK!",GOLD),
            new Choice(16,Material.CROSSBOW,"Sniper",DARK_GREEN),
            new Choice(29,Material.TOTEM_OF_UNDYING,"1 HP",YELLOW),
            new Choice(31,Material.NETHERITE_AXE,"Crit",DARK_RED),
            new Choice(33,Material.END_CRYSTAL,"Pro",LIGHT_PURPLE))),
        new Category(12,Material.WITHER_ROSE,"TOXIC",GREEN,List.of(
            new Choice(10,Material.WITHER_ROSE,"Noob",DARK_PURPLE),
            new Choice(12,Material.SPIDER_EYE,"Ezz",RED),
            new Choice(14,Material.POISONOUS_POTATO,"Poison",GREEN),
            new Choice(16,Material.FERMENTED_SPIDER_EYE,"Angry",LIGHT_PURPLE),
            new Choice(29,Material.TNT,"Rage",DARK_RED),
            new Choice(31,Material.ROTTEN_FLESH,"No Skill",GOLD),
            new Choice(33,Material.CREEPER_HEAD,"Toxic",DARK_GREEN))),
        new Category(14,Material.AMETHYST_SHARD,"Symbols",LIGHT_PURPLE,List.of(
            new Choice(10,Material.NETHER_STAR,"★",YELLOW),
            new Choice(12,Material.HEART_OF_THE_SEA,"♥",RED),
            new Choice(14,Material.AMETHYST_SHARD,"✦",LIGHT_PURPLE),
            new Choice(16,Material.IRON_SWORD,"⚔",GRAY),
            new Choice(29,Material.SNOWBALL,"❄",AQUA),
            new Choice(31,Material.GOLDEN_HELMET,"♛",GOLD),
            new Choice(33,Material.ENDER_PEARL,"∞",DARK_AQUA))),
        new Category(16,Material.SLIME_BALL,"Мемы",YELLOW,List.of(
            new Choice(10,Material.FIREWORK_ROCKET,"67",LIGHT_PURPLE),
            new Choice(12,Material.WOLF_ARMOR,"Sigma",GRAY),
            new Choice(14,Material.CAULDRON,"Skibidi",YELLOW),
            new Choice(16,Material.IRON_CHESTPLATE,"GigaChad",WHITE),
            new Choice(29,Material.POPPY,"Press F",RED),
            new Choice(31,Material.NETHER_STAR,"+1000 Aura",AQUA),
            new Choice(33,Material.TURTLE_HELMET,"Chill Guy",GREEN))),
        new Category(28,Material.TRIDENT,"Ocean",AQUA,List.of(
            new Choice(10,Material.TRIDENT,"Sea King",AQUA),
            new Choice(12,Material.PRISMARINE_SHARD,"Wave",DARK_AQUA),
            new Choice(14,Material.NAUTILUS_SHELL,"Pearl",GOLD),
            new Choice(16,Material.TROPICAL_FISH,"Fish",YELLOW),
            new Choice(29,Material.DARK_OAK_BOAT,"Pirate",DARK_GRAY),
            new Choice(31,Material.HEART_OF_THE_SEA,"Aqua",BLUE),
            new Choice(33,Material.SEA_LANTERN,"Light",WHITE))),
        new Category(30,Material.ENDER_EYE,"Визуалы",GOLD,VISUALS),
        new Category(32,Material.BLAZE_POWDER,"Стихии",GOLD,List.of(
            new Choice(10,Material.BLAZE_POWDER,"Fire",GOLD),
            new Choice(12,Material.AMETHYST_SHARD,"Crystal",LIGHT_PURPLE),
            new Choice(14,Material.WATER_BUCKET,"Water",AQUA),
            new Choice(16,Material.WIND_CHARGE,"Wind",WHITE),
            new Choice(29,Material.MOSS_BLOCK,"Nature",GREEN),
            new Choice(31,Material.LIGHTNING_ROD,"Thunder",YELLOW),
            new Choice(33,Material.MAGMA_CREAM,"Magma",RED))),
        new Category(34,Material.SNOWBALL,"Новый год",AQUA,List.of(
            new Choice(10,Material.SNOWBALL,"Ice",BLUE),
            new Choice(12,Material.SPRUCE_SAPLING,"Tree",GREEN),
            new Choice(14,Material.SWEET_BERRIES,"Santa",RED),
            new Choice(16,Material.BLUE_ICE,"Snow Girl",AQUA),
            new Choice(29,Material.FIREWORK_ROCKET,"Boom",GOLD),
            new Choice(31,Material.CARVED_PUMPKIN,"Snowman",WHITE),
            new Choice(33,Material.GOLDEN_CARROT,"Wish",YELLOW)))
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
            case "Бессмертный" -> "God Mode";
            case "Тень","Shadow","noob" -> "Noob";
            case "Кристалл" -> "Crystal";
            case "Слайм","Slime" -> "67";
            case "Повелитель морей" -> "Sea King";
            case "Пламенный" -> "Fire";
            case "Ледяной" -> "Ice";
            case "Immortal" -> "God Mode";
            case "Duelist" -> "Fighter";
            case "Unbreakable","Tank" -> "BONK!";
            case "Half a Heart" -> "1 HP";
            case "Critical Hit" -> "Crit";
            case "Crystal Ace" -> "Pro";
            case "Tilted","Mad","ezz" -> "Ezz";
            case "Venom" -> "Poison";
            case "Salty" -> "Angry";
            case "Rage Quit" -> "Rage";
            case "Skill Issue" -> "No Skill";
            case "✦ Spark","✦ Magic" -> "✦";
            case "⚔ Blades","⚔ Sword" -> "⚔";
            case "❄ Snowflake","❄ Snow" -> "❄";
            case "♛ Crown","♛ King" -> "♛";
            case "∞ Infinity","∞ Forever" -> "∞";
            case "Bread Enjoyer","Bread" -> "Sigma";
            case "Chicken Jockey","Chicken" -> "GigaChad";
            case "Got Milk?","Milk" -> "+1000 Aura";
            case "Totally Not Lag","No Lag" -> "Chill Guy";
            case "Lord of the Seas" -> "Sea King";
            case "High Tide" -> "Wave";
            case "Pearl Diver" -> "Pearl";
            case "Coral Reef" -> "Fish";
            case "Atlantean" -> "Aqua";
            case "Lighthouse" -> "Light";
            case "Blazing" -> "Fire";
            case "Whirlpool" -> "Water";
            case "Hurricane" -> "Wind";
            case "Forest Spirit" -> "Nature";
            case "Thunderlord" -> "Thunder";
            case "Frostborn" -> "Ice";
            case "Evergreen" -> "Tree";
            case "Santa Claus" -> "Santa";
            case "Snow Maiden" -> "Snow Girl";
            case "Fireworks" -> "Boom";
            case "Midnight Wish" -> "Wish";
            case "★ Star" -> "★";
            case "♥ Heart" -> "♥";
            case "Sus" -> "Skibidi";
            case "Potato PC" -> "Press F";
            default -> name;
        };
        // Pre-shop selections do not imply a purchase. Never debit on join.
        if(!owns(p,mapped)){
            if(!name.isEmpty())data.remove(selected);
            mapped="";
        }else if(!mapped.equals(name))data.set(selected,PersistentDataType.STRING,mapped);
        chatTitles.put(p.getUniqueId(),chatText(mapped));
    }

    private NamespacedKey purchaseKey(String name){
        UUID id=UUID.nameUUIDFromBytes(name.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return new NamespacedKey(this,"owned_"+id);
    }

    private void loadPlayer(Player player){
        // Retire only the seven test purchases from the removed category.
        var data=player.getPersistentDataContainer();
        for(String name:List.of("Dream","Sun","Sleep","Chill","Peace","Music","Sweet"))
            data.remove(purchaseKey(name));
        refresh(player);
    }

    @EventHandler public void join(org.bukkit.event.player.PlayerJoinEvent e){loadPlayer(e.getPlayer());}

    @Override public void onEnable(){
        selected=new NamespacedKey(this,"title");
        sortKey=new NamespacedKey(this,"collection_order");
        for(Category section:CATEGORIES)for(Choice c:section.choices()){
            if(ownership.put(c.name(),purchaseKey(c.name()))!=null)
                throw new IllegalStateException("Duplicate title "+c.name());
        }
        for(Player player:Bukkit.getOnlinePlayers())loadPlayer(player);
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
        if(args.length>0 && args[0].equalsIgnoreCase("grant")){
            if(sender!=Bukkit.getConsoleSender())return true;
            if(args.length<3){sender.sendMessage("Usage: titul grant <player> <title>");return true;}
            String name=String.join(" ",Arrays.copyOfRange(args,2,args.length));
            NamespacedKey key=ownership.get(name);
            if(key==null){sender.sendMessage("Unknown title: "+name);return true;}
            Player winner=Bukkit.getPlayerExact(args[1]);
            if(winner==null){getLogger().warning("Offline title recipient: "+args[1]+" / "+name);return true;}
            boolean repeat=owns(winner,name);
            if(!repeat)winner.getPersistentDataContainer().set(key,PersistentDataType.BYTE,(byte)1);
            winner.sendMessage(text(repeat?"Уже есть в коллекции • ":"Выигран титул • ",repeat?YELLOW:GREEN)
                .append(titleOf(name)));
            return true;
        }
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
        shuffleSeeds.remove(id);
    }

    private static final int MINE=22, SORT=38, PREV=37, NEXT=42, SEARCH=22, CLEAR=43;
    private static final String COLLECTION="Мои титулы";

    private List<Choice> purchased(Player player){
        return CATEGORIES.stream().flatMap(section->section.choices().stream())
            .filter(choice->owns(player,choice.name())).toList();
    }

    private enum Order {
        SECTIONS("По разделам"), LIST("Подряд"), ABC("По алфавиту"), RANDOM("Вразброс");
        final String label;
        Order(String label){this.label=label;}
    }
    private static final int[] GRID={10,11,12,13,14,15,16,28,29,30,31,32,33,34};

    private Order order(Player p){
        String saved=p.getPersistentDataContainer().get(sortKey,PersistentDataType.STRING);
        for(Order mode:Order.values())if(mode.name().equals(saved))return mode;
        return Order.SECTIONS;
    }

    private ItemStack sorter(Order mode){
        ItemStack button=item(Material.HOPPER,"Сортировка",GOLD,mode.label,false);
        List<Component> lines=new ArrayList<>();
        for(Order option:Order.values())
            lines.add(text((option==mode?"➤ ":"  ")+option.label,option==mode?GREEN:GRAY));
        lines.add(text("ЛКМ • Следующий режим",YELLOW));
        lines.add(text("ПКМ • Предыдущий режим",YELLOW));
        button.editMeta(meta->meta.lore(lines));
        return button;
    }

    private static List<Category> collectionPages(List<Category> categories,
            java.util.function.Predicate<Choice> owned,String query,Order mode,long seed){
        String key=query.strip().toLowerCase(Locale.ROOT);
        List<Category> pages=new ArrayList<>();
        if(mode!=Order.SECTIONS){
            List<Choice> all=new ArrayList<>();
            for(Category section:categories)
                for(Choice c:section.choices())if(owned.test(c))all.add(c);
            if(mode==Order.ABC)all.sort(Comparator.comparing(Choice::name,String.CASE_INSENSITIVE_ORDER));
            if(mode==Order.RANDOM)Collections.shuffle(all,new Random(seed));
            all.removeIf(c->!c.name().toLowerCase(Locale.ROOT).contains(key));
            for(int start=0;start<all.size();start+=GRID.length){
                List<Choice> row=new ArrayList<>();
                for(int i=0;i<GRID.length && start+i<all.size();i++){
                    Choice c=all.get(start+i);
                    row.add(new Choice(GRID[i],c.material(),c.name(),c.color()));
                }
                pages.add(new Category(MINE,Material.ENDER_CHEST,COLLECTION,GOLD,row));
            }
            return pages;
        }
        for(Category section:categories){
            List<Choice> matches=section.choices().stream().filter(owned)
                .filter(c->c.name().toLowerCase(Locale.ROOT).contains(key)).toList();
            if(!matches.isEmpty())
                pages.add(new Category(section.slot(),section.icon(),section.name(),section.color(),matches));
        }
        return pages;
    }

    private void openCollection(Player p,Menu source,int page,String query){
        Bukkit.getScheduler().runTask(this,()->{
            if(p.isOnline() && p.getOpenInventory().getTopInventory().getHolder()==source)
                showCollection(p,source.styled,page,query);
        });
    }

    private void showCollection(Player p,boolean styled,int page,String query){
        Order mode=order(p);
        long seed=mode==Order.RANDOM?shuffleSeeds.computeIfAbsent(p.getUniqueId(),
            id->java.util.concurrent.ThreadLocalRandom.current().nextLong()):0;
        List<Category> pages=collectionPages(CATEGORIES,c->owns(p,c.name()),query,mode,seed);
        int count=Math.max(1,pages.size());
        if(page<0 || page>=count)return;
        Category section=pages.isEmpty()?new Category(MINE,Material.ENDER_CHEST,COLLECTION,GOLD,List.of()):pages.get(page);
        Menu next=new Menu(p,styled,section);
        next.page=page;
        next.query=query;
        next.inv.setItem(SORT,sorter(mode));
        String counter="Страница "+(page+1)+" / "+count;
        if(page>0)next.inv.setItem(PREV,item(Material.ARROW,"Предыдущая страница",YELLOW,mode==Order.SECTIONS?pages.get(page-1).name():page+" / "+count,false));
        if(page+1<count)next.inv.setItem(NEXT,item(Material.ARROW,"Следующая страница",YELLOW,mode==Order.SECTIONS?pages.get(page+1).name():(page+2)+" / "+count,false));
        ItemStack search=item(Material.SPYGLASS,"Поиск",AQUA,counter,false);
        search.editMeta(meta->meta.lore(List.of(
            text(COLLECTION+" • "+(mode==Order.SECTIONS && !pages.isEmpty()?section.name():mode.label),GOLD),text(counter,WHITE),
            text(query.isEmpty()?"Поиск по всем покупкам":"Запрос: "+query,GRAY))));
        next.inv.setItem(SEARCH,search);
        if(!query.isEmpty())next.inv.setItem(CLEAR,item(Material.MILK_BUCKET,"Сбросить поиск",YELLOW,"Все покупки",false));
        if(pages.isEmpty())next.inv.setItem(13,query.isEmpty()?
            item(Material.PAPER,"Пока нет титулов",GRAY,"Купи титул в любом разделе",false):
            item(Material.PAPER,"Ничего не найдено",GRAY,"Попробуй другой запрос",false));
        p.openInventory(next.inv);
    }

    private void searchDialog(Player p,Menu source){
        Bukkit.getScheduler().runTask(this,()->{
            if(!p.isOnline() || p.getOpenInventory().getTopInventory().getHolder()!=source)return;
            UUID id=p.getUniqueId();
            boolean styled=source.styled;
            String previous=source.query;
            int page=source.page;
            var options=ClickCallback.Options.builder().uses(1).lifetime(java.time.Duration.ofMinutes(3)).build();
            var handled=new java.util.concurrent.atomic.AtomicBoolean();
            java.util.function.BiConsumer<net.kyori.adventure.audience.Audience,String> finish=(audience,value)->{
                if(!(audience instanceof Player who) || !id.equals(who.getUniqueId()) ||
                        !isEnabled() || !handled.compareAndSet(false,true))return;
                String query=value==null?previous:value.strip().replaceAll("[\\p{Cntrl}§]","");
                if(query.length()>40)query=query.substring(0,40);
                String filter=query;
                Bukkit.getScheduler().runTask(this,()->{
                    if(who.isOnline())showCollection(who,styled,value==null?page:0,filter);
                });
            };
            var input=DialogInput.text("query",text("Название или часть названия",WHITE))
                .initial(previous).maxLength(40).build();
            var find=ActionButton.builder(text("Найти",GREEN)).action(DialogAction.customClick(
                (reply,who)->finish.accept(who,Objects.toString(reply.getText("query"),"")),options)).build();
            var cancel=ActionButton.builder(text("Отмена",RED)).action(DialogAction.customClick(
                (reply,who)->finish.accept(who,null),options)).build();
            var dialog=Dialog.create(factory->factory.empty()
                .base(DialogBase.builder(text("Поиск по титулам",GOLD)).inputs(List.of(input)).build())
                .type(DialogType.confirmation(find,cancel)));
            p.closeInventory();
            p.showDialog(dialog);
        });
    }

    @EventHandler public void click(InventoryClickEvent e){
        Inventory top=e.getView().getTopInventory();
        if(!(top.getHolder() instanceof Menu menu))return;
        e.setCancelled(true);
        if(!(e.getWhoClicked() instanceof Player p))return;
        int slot=e.getRawSlot();
        if(menu.offer!=null){
            if((slot==YES || slot==NO) && e.getClick()==org.bukkit.event.inventory.ClickType.LEFT)
                confirm(p,menu,slot==YES);
            return;
        }
        if(menu.category==null && slot==MINE){
            openCollection(p,menu,0,"");
            return;
        }
        if(menu.page>=0){
            if(slot==SORT){
                if(!e.isLeftClick() && !e.isRightClick())return;
                Order[] modes=Order.values();
                int step=e.isRightClick()?-1:1;
                Order next=modes[Math.floorMod(order(p).ordinal()+step,modes.length)];
                p.getPersistentDataContainer().set(sortKey,PersistentDataType.STRING,next.name());
                shuffleSeeds.remove(p.getUniqueId());
                openCollection(p,menu,0,menu.query);
                return;
            }
            if(slot==SEARCH){searchDialog(p,menu);return;}
            if(slot==CLEAR && !menu.query.isEmpty()){openCollection(p,menu,0,"");return;}
            if(slot==PREV || slot==NEXT){
                openCollection(p,menu,menu.page+(slot==NEXT?1:-1),menu.query);
                return;
            }
            if(slot!=BACK && slot!=RESET && slot!=HELP){
                for(Choice choice:menu.choices())if(choice.slot()==slot){
                    equip(p,choice);
                    menu.paint(p);
                    break;
                }
                return;
            }
        }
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
            p.sendMessage(Component.text("FG • Титул стоит 500 риликов. Купленные титулы можно менять бесплатно.",GOLD));
            return;
        }
        if(slot==RESET){
            p.getPersistentDataContainer().remove(selected);
            p.sendActionBar(Component.text("Титул снят",RED));
            refresh(p);menu.paint(p);return;
        }
        for(Choice c:menu.choices())if(c.slot()==slot){
            if(owns(p,c.name())){
                equip(p,c);
                menu.paint(p);
            }else{
                Bukkit.getScheduler().runTask(this,()->{
                    if(p.isOnline() && p.getOpenInventory().getTopInventory().getHolder()==menu)
                        p.openInventory(new Menu(p,menu.styled,menu.category,c).getInventory());
                });
            }
            return;
        }
    }

    private void confirm(Player p,Menu menu,boolean yes){
        Choice choice=menu.offer;
        UUID id=p.getUniqueId();
        var api=org.black_ixx.playerpoints.PlayerPoints.getInstance().getAPI();
        var result=menu.purchase.resolve(yes,()->owns(p,choice.name()),()->api.look(id),
            amount->api.take(id,amount),
            ()->p.getPersistentDataContainer().set(ownership.get(choice.name()),PersistentDataType.BYTE,(byte)1));
        switch(result){
            case DUPLICATE -> {return;}
            case INSUFFICIENT -> p.sendMessage(text("Не хватает риликов. Цена титула — "+COST+".",RED));
            case FAILED -> p.sendMessage(text("PlayerPoints отклонил оплату. Титул не выдан.",RED));
            case BOUGHT -> {
                equip(p,choice);
                p.saveData();
                p.sendMessage(text("Куплен титул «",GREEN).append(titleOf(choice.name()))
                    .append(text("» за "+COST+".",GREEN)));
                getLogger().info("Purchased "+choice.name()+" by "+id+" for "+Purchase.PRICE);
            }
            case ALREADY_OWNED -> equip(p,choice);
            case CANCELLED -> {}
        }
        Bukkit.getScheduler().runTask(this,()->{
            if(p.isOnline() && p.getOpenInventory().getTopInventory().getHolder()==menu)
                p.openInventory(new Menu(p,menu.styled,menu.category).getInventory());
        });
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
        private int page=-1;
        private String query="";
        private final Choice offer;
        private final Purchase purchase;
        List<Choice> choices(){return category==null?List.of():category.choices();}
        Menu(Player player,boolean styled,Category category){
            this(player,styled,category,null);
        }
        Menu(Player player,boolean styled,Category category,Choice offer){
            this.offer=offer;
            this.purchase=offer==null?null:new Purchase();
            this.category=category;
            this.styled=styled;
            String heading=category==null?"ТИТУЛЫ":category.name().toUpperCase(Locale.ROOT);
            char background=category==null?'\uE101':(char)(0xE200+category.slot());
            if(offer!=null){
                heading="Купить за "+Purchase.PRICE+"?";
                background='\uE2FF';
            }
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
            if(offer!=null){
                inv.setItem(YES,item(Material.LIME_CONCRETE,"Да, купить",GREEN,"Списать "+COST,false));
                inv.setItem(NO,item(Material.RED_CONCRETE,"Нет, назад",RED,"Вернуться без покупки",false));
                updateInfo(player);
                return;
            }
            if(category!=null)inv.setItem(BACK,item(Material.ARROW,"Назад",GOLD,"К списку титулов",false));
            else for(Category section:CATEGORIES)
                inv.setItem(section.slot(),item(section.icon(),section.name(),section.color(),"Нажми, чтобы открыть",false));
            if(category==null)inv.setItem(MINE,item(Material.ENDER_CHEST,COLLECTION,GOLD,
                "Куплено: "+purchased(player).size()+" / "+ownership.size(),false));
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
                boolean bought=owns(p,c.name());
                String tip=active?"✓ Выбран":bought?"✓ Куплен • Выбрать":"Цена: "+COST;
                inv.setItem(c.slot(),item(c.material(),c.name(),c.color(),tip,active));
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
            if(offer!=null){
                int left=points-Purchase.PRICE;
                String after=left<0?"Не хватает: "+(-left):"Останется: "+left;
                ItemStack preview=item(offer.material(),offer.name(),offer.color(),COST,false);
                preview.editMeta(meta->meta.lore(List.of(
                    text("Цена: "+COST,GOLD),text("Ваш баланс: "+balance,WHITE),
                    text(after,left<0?RED:GREEN),text("Покупка навсегда",GRAY))));
                inv.setItem(PREVIEW,preview);
                shownBalance=points;
                shownTitle=current;
                return;
            }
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
