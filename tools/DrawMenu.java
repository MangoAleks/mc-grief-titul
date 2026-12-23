import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.zip.*;
import javax.imageio.ImageIO;

// Coordinates are relative to the vanilla six-row inventory.
public class DrawMenu {
    static BufferedImage img;
    static Graphics2D g;
    static final int ink=0x451826, rust=0x9c3821, amber=0xf87915, gold=0xffac27,
        light=0xffe791, steel=0x717583, paper=0xb6b5b5, white=0xeeeeee;
    static void rect(int x,int y,int w,int h,int c){
        g.setColor(new Color(c)); g.fillRect(x,y,w,h);
    }
    static void frame(int x,int y,int w,int h,int cut,int c){
        rect(x,y+cut,w,h-2*cut,c);
        for(int i=0;i<cut;i++){
            int margin=cut-i;
            rect(x+margin,y+i,w-2*margin,1,c);
            rect(x+margin,y+h-i-1,w-2*margin,1,c);
        }
    }
    static void glyph(String s,int x,int y,int color,int scale){
        for(String row:s.split("/")){
            for(int i=0;i<row.length();i++) if(row.charAt(i)=='1') rect(x+i*scale,y,scale,scale,color);
            y+=scale;
        }
    }
    private static String letter(char c){
        return switch(c){
            case 'A','А' -> "01110/10001/10001/11111/10001/10001/10001";
            case 'B','В' -> "11110/10001/10001/11110/10001/10001/11110";
            case 'C','С' -> "01111/10000/10000/10000/10000/10000/01111";
            case 'D' -> "11110/10001/10001/10001/10001/10001/11110";
            case 'E','Е' -> "11111/10000/10000/11110/10000/10000/11111";
            case 'I' -> "11111/00100/00100/00100/00100/00100/11111";
            case 'L' -> "10000/10000/10000/10000/10000/10000/11111";
            case 'M','М' -> "10001/11011/10101/10101/10001/10001/10001";
            case 'N' -> "10001/11001/11001/10101/10011/10011/10001";
            case 'O','О' -> "01110/10001/10001/10001/10001/10001/01110";
            case 'P' -> "11110/10001/10001/11110/10000/10000/10000";
            case 'R' -> "11110/10001/10001/11110/10100/10010/10001";
            case 'S' -> "01111/10000/10000/01110/00001/00001/11110";
            case 'T','Т' -> "11111/00100/00100/00100/00100/00100/00100";
            case 'U' -> "10001/10001/10001/10001/10001/10001/01110";
            case 'V' -> "10001/10001/10001/10001/10001/01010/00100";
            case 'W' -> "10001/10001/10001/10101/10101/10101/01010";
            case 'X','Х' -> "10001/10001/01010/00100/01010/10001/10001";
            case 'Y' -> "10001/10001/01010/00100/00100/00100/00100";
            case ' ' -> "00000/00000/00000/00000/00000/00000/00000";
            case 'Н' -> "10001/10001/10001/11111/10001/10001/10001";
            case 'Ы' -> "10001/10001/10001/11001/10101/10101/11001";
            case 'Й' -> "01010/00100/10001/10011/10101/11001/10001";
            case 'Г' -> "11111/10000/10000/10000/10000/10000/10000";
            case 'Д' -> "00110/01010/01010/01010/01010/11111/10001";
            case 'И' -> "10001/10001/10011/10101/11001/10001/10001";
            case 'З' -> "11110/00001/00001/01110/00001/00001/11110";
            case 'У' -> "10001/10001/10001/01111/00001/00001/01110";
            case 'Л' -> "01111/01001/01001/01001/01001/01001/10001";
            case 'К' -> "10001/10010/10100/11000/10100/10010/10001";
            case 'П' -> "11111/10001/10001/10001/10001/10001/10001";
            case 'Ь' -> "10000/10000/10000/11110/10001/10001/11110";
            case '5' -> "11111/10000/10000/11110/00001/00001/11110";
            case '0' -> "01110/10001/10011/10101/11001/10001/01110";
            case '?' -> "01110/10001/00001/00010/00100/00000/00100";
            default -> throw new IllegalArgumentException("Unsupported heading: "+c);
        };
    }
    static void draw(String heading){
        boolean submenu=heading!=null;
        img=new BufferedImage(208,152,BufferedImage.TYPE_INT_ARGB);
        g=img.createGraphics();
        g.translate(16,21);
        frame(-12,-5,200,138,10,ink);
        frame(-11,-4,198,136,10,rust);
        frame(-10,-3,196,134,9,gold);
        frame(-9,-2,194,132,9,light);
        frame(-8,0,192,129,8,amber);
        frame(-6,2,188,126,9,ink);
        frame(-5,3,186,124,9,steel);
        frame(-4,4,184,122,9,white);
        frame(-2,6,180,118,8,steel);
        frame(0,8,176,114,7,0x93939d);
        frame(1,10,174,111,6,paper);
        for(int side=0;side<2;side++){
            var tr=g.getTransform();
            if(side==1){g.translate(176,0);g.scale(-1,1);}
            for(int i=0;i<3;i++){
                int x=9+i*12;
                for(int k=0;k<8;k++){
                    rect(x+k*2,-12+k,28,1,ink);
                    rect(x+k*2+2,-12+k,24,1,k==0?light:k%3==0?gold:rust);
                }
            }
            for(int i=0;i<3;i++){
                int y=16+i*35;
                frame(-12,y,7,30,3,rust); frame(-11,y+1,5,26,2,amber);
                rect(-10,y+3,1,20,light);
            }
            frame(-13,50,12,25,6,ink);frame(-12,51,10,23,5,gold);
            frame(-11,54,8,17,4,rust);frame(-10,56,6,12,3,amber);
            frame(-9,57,4,7,2,light);
            rect(6,125,24,1,0x45495a);
            rect(8,128,26,1,light);
            g.setTransform(tr);
        }
        frame(71,-21,34,29,6,ink); frame(72,-20,32,28,6,gold);
        frame(73,-19,30,27,6,light);frame(74,-18,28,26,5,rust);
        frame(75,-17,26,24,5,0x211c30);
        glyph("11111/10000/10000/11110/10000/10000/10000",77,-15,white,2);
        glyph("01111/10000/10000/10111/10001/10001/01111",89,-15,gold,2);
        frame(23,0,130,17,4,steel);frame(24,1,128,15,4,white);
        frame(25,2,126,13,3,0x999ba4);frame(26,3,124,11,3,0xd3d1cf);
        String t="11111/00100/00100/00100/00100/00100/00100";
        String[] letters={t,"10001/10001/10011/10101/11001/10001/10001",t,
            "10001/10001/10001/01111/00001/00001/01110",
            "01111/01001/01001/01001/01001/01001/10001",
            "100001/100001/100001/111001/100101/100101/111001"};
        if(submenu)letters=heading.chars().mapToObj(c->letter((char)c)).toArray(String[]::new);
        for(int i=0;i<letters.length;i++) glyph(letters[i],88-letters.length*3+i*6,5,0x221c27,1);
        for(int x:new int[]{34,142}) frame(x,6,5,5,2,0xa98353);
        int[] cells="МОИ ТИТУЛЫ".equals(heading)?
            java.util.stream.IntStream.range(0,21).map(i->10+(i/7)*9+i%7).toArray():
            "КУПИТЬ ЗА 500?".equals(heading)?new int[]{20,22,24}:submenu?new int[]{10,12,14,16,29,31,33}:new int[]{10,12,14,16,22,28,30,32,34};
        for(int slot:cells){
            int x=8+18*(slot%9), y=18+18*(slot/9);
            frame(x-1,y-1,18,18,2,0xd7d5d4);frame(x-1,y-1,18,17,2,0x77757b);
            frame(x,y,16,16,1,0x585561);frame(x+1,y+1,15,15,1,0x97969b);
        }
        g.dispose();
        // Keep the vanilla inventory label clear at y = 127.
        for(int y=126;y<152;y++) for(int x=0;x<208;x++)
            img.setRGB(x,y,y<146?img.getRGB(x,y+6):0);
    }
    static void entry(ZipOutputStream zip,String path,byte[] content)throws IOException{
        var item=new ZipEntry(path);item.setTime(0);zip.putNextEntry(item);zip.write(content);zip.closeEntry();
    }
    public static void main(String[] args)throws Exception{
        draw(null);
        var help=new BufferedImage(16,16,BufferedImage.TYPE_INT_ARGB);
        Graphics2D icon=help.createGraphics();
        icon.setColor(new Color(ink)); icon.fillRect(3,2,10,12);
        icon.setColor(new Color(rust)); icon.fillRect(4,3,8,10);
        icon.setColor(new Color(gold)); icon.fillRect(4,3,8,8);
        icon.setColor(new Color(light)); icon.fillRect(4,3,1,8);
        icon.setColor(new Color(ink)); icon.fillRect(7,4,2,4); icon.fillRect(7,9,2,1);
        icon.setColor(new Color(white)); icon.fillRect(4,12,8,1);
        icon.dispose();
        var iconPng=new ByteArrayOutputStream();ImageIO.write(help,"png",iconPng);
        var png=new ByteArrayOutputStream();ImageIO.write(img,"png",png);
        Files.write(Path.of("build/FG.png"),png.toByteArray());
        var meta="""
            {"pack":{"description":"FG • Титулы","min_format":[75,0],"max_format":[75,0]}}
            """;
        int[] slots={10,12,14,16,22,28,30,32,34,255};
        String[] headings={"PVP","TOXIC","SYMBOLS","МЕМЫ","МОИ ТИТУЛЫ","OCEAN","ВИЗУАЛЫ","СТИХИИ","НОВЫЙ ГОД","КУПИТЬ ЗА 500?"};
        var font=new StringBuilder("""
            {"providers":[{"type":"space","advances":{"\uE100":-24}},
             {"type":"bitmap","file":"fg:font/menu.png","height":152,"ascent":34,"chars":["\uE101"]}
            """);
        try(var zip=new ZipOutputStream(Files.newOutputStream(Path.of("build/FG.zip")))){
            entry(zip,"pack.mcmeta",meta.getBytes(StandardCharsets.UTF_8));
            entry(zip,"assets/fg/textures/font/menu.png",png.toByteArray());
            for(int i=0;i<slots.length;i++){
                draw(headings[i]);
                var page=new ByteArrayOutputStream();ImageIO.write(img,"png",page);
                String file="page_"+slots[i]+".png";
                Files.write(Path.of("build",file),page.toByteArray());
                entry(zip,"assets/fg/textures/font/"+file,page.toByteArray());
                font.append("""
                    ,{"type":"bitmap","file":"fg:font/%s","height":152,"ascent":34,"chars":["%c"]}
                    """.formatted(file,0xE200+slots[i]));
            }
            entry(zip,"assets/fg/font/menu.json",font.append("]}").toString().getBytes(StandardCharsets.UTF_8));
            entry(zip,"assets/fg/textures/item/help.png",iconPng.toByteArray());
            entry(zip,"assets/fg/items/help.json","""
                {"model":{"type":"minecraft:model","model":"fg:item/help"}}
                """.getBytes(StandardCharsets.UTF_8));
            entry(zip,"assets/fg/models/item/help.json","""
                {"parent":"minecraft:item/generated","textures":{"layer0":"fg:item/help"}}
                """.getBytes(StandardCharsets.UTF_8));
        }
    }
}
