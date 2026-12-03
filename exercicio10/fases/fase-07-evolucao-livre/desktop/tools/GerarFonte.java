import java.awt.*;
import java.awt.font.GlyphVector;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Gera atlas BMFont a partir da fonte OFL incluída, sem dependência em runtime. */
public class GerarFonte {
    public static void main(String[] args) throws Exception {
        Path pasta=Path.of(args[0]);
        Font original=Font.createFont(Font.TRUETYPE_FONT,pasta.resolve("Rajdhani-SemiBold.ttf").toFile());
        for(int tamanho:new int[]{32,72}) {
            int celula=tamanho+24, lado=celula*16, linhas=14;
            BufferedImage atlas=new BufferedImage(lado,celula*linhas,BufferedImage.TYPE_INT_ARGB);
            Graphics2D g=atlas.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            Font fonte=original.deriveFont((float)tamanho);g.setFont(fonte);g.setColor(Color.WHITE);
            FontMetrics fm=g.getFontMetrics();
            String nome="rajdhani-"+tamanho;
            StringBuilder fnt=new StringBuilder("info face=\"Rajdhani\" size="+tamanho+" bold=0 italic=0 charset=\"\" unicode=1 stretchH=100 smooth=1 aa=1 padding=0,0,0,0 spacing=0,0\n");
            fnt.append("common lineHeight="+fm.getHeight()+" base="+fm.getAscent()+" scaleW="+lado+" scaleH="+(celula*linhas)+" pages=1 packed=0\npage id=0 file=\""+nome+".png\"\nchars count=224\n");
            for(int codigo=32;codigo<=255;codigo++) {
                char letra=(char)codigo;
                GlyphVector gv=fonte.createGlyphVector(g.getFontRenderContext(),new char[]{letra});
                Rectangle b=gv.getPixelBounds(g.getFontRenderContext(),0,0);
                int x=((codigo-32)%16)*celula+2,y=((codigo-32)/16)*celula+2;
                g.drawGlyphVector(gv,x-b.x,y-b.y);
                int avance=Math.round((float)gv.getGlyphMetrics(0).getAdvanceX());
                fnt.append("char id="+codigo+" x="+x+" y="+y+" width="+b.width+" height="+b.height+" xoffset="+b.x+" yoffset="+(fm.getAscent()+b.y)+" xadvance="+avance+" page=0 chnl=15\n");
            }
            g.dispose();ImageIO.write(atlas,"png",pasta.resolve(nome+".png").toFile());
            Files.writeString(pasta.resolve(nome+".fnt"),fnt.toString());
        }
    }
}
