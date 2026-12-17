package view;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

public class Sprites {
    private static final String[] NAMES = {
        "background", "menu_bg", "ecowarrior", "destroyer", "fire",
        "bunker_eco", "bunker_destroyer", "bullet"
    };
    private static final String[] EXTENSIONS = {".png", ".jpg", ".jpeg"};

    private final Map<String, BufferedImage> images = new HashMap<>();

    public Sprites() {
        for (String name : NAMES) {
            load(name);
        }
    }

    private void load(String name) {
        for (String ext : EXTENSIONS) {
            File file = new File("assets/" + name + ext);
            if (file.isFile()) {
                try {
                    BufferedImage image = ImageIO.read(file);
                    if (image != null) {
                        images.put(name, image);
                        return;
                    }
                } catch (IOException e) {
                    continue;
                }
            }
        }
    }

    public BufferedImage get(String name) {
        return images.get(name);
    }
}
