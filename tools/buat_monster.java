import com.mrlowpr.jalandao.beast.BeastKind;
import com.mrlowpr.jalandao.beast.BeastShape;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;

/** Melukis tekstur monster dari bentuknya. Jalankan lewat tools/buat_monster.sh */
public class buat_monster {
    public static void main(String[] args) throws Exception {
        File dir = new File("src/main/resources/assets/jalandao/textures/entity/beast");
        dir.mkdirs();
        for (BeastKind kind : BeastKind.values()) {
            BeastShape shape = BeastShape.of(kind);
            BufferedImage image = new BufferedImage(BeastShape.TEXTURE_WIDTH, shape.textureHeight, BufferedImage.TYPE_INT_ARGB);
            Random random = new Random(kind.ordinal());
            for (BeastShape.Bone bone : shape.bones) {
                for (BeastShape.Box box : bone.boxes) {
                    int width = 2 * (box.w + box.d);
                    for (int x = 0; x < width; x++) {
                        for (int y = 0; y < box.d + box.h; y++) {
                            boolean top = y < box.d;
                            if (top && (x < box.d || x >= box.d + 2 * box.w)) continue;
                            int shade = random.nextInt(11) - 5;
                            if (box.pattern == BeastShape.Pattern.FUR && random.nextInt(4) == 0) shade -= 14;
                            if (box.pattern == BeastShape.Pattern.STRIPES && (x + y / 3) % 6 < 2) shade -= 45;
                            if (box.pattern == BeastShape.Pattern.SCALES && ((x + (y / 2 % 2) * 2) % 4 == 0 || y % 2 == 0 && x % 4 == 2)) shade -= 22;
                            if (!top && y > box.d + box.h * 2 / 3) shade -= 10;
                            image.setRGB(box.u + x, box.v + y, 0xFF000000 | shaded(box.color, shade));
                        }
                    }
                }
            }
            ImageIO.write(image, "png", new File(dir, kind.id + ".png"));
            System.out.println(kind.id + " " + image.getWidth() + "x" + image.getHeight());
        }
    }

    private static int shaded(int color, int by) {
        int r = Math.max(0, Math.min(255, (color >> 16 & 255) + by));
        int g = Math.max(0, Math.min(255, (color >> 8 & 255) + by));
        int b = Math.max(0, Math.min(255, (color & 255) + by));
        return r << 16 | g << 8 | b;
    }
}
