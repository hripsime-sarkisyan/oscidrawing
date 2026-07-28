package de.uniwue.jpp.oscidrawing.io;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImageExporter {
    public static boolean writeToPNG(String pathWithoutSuffix, BufferedImage img) {
        File outputfile = new File(pathWithoutSuffix + ".png");
        try{
            ImageIO.write(img, "png", outputfile);
            return true;
        }
        catch ( IOException e){
            return false;
        }
    }
}
