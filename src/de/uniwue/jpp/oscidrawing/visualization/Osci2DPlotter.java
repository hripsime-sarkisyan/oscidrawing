package de.uniwue.jpp.oscidrawing.visualization;

import java.awt.*;
import java.awt.image.BufferedImage;

import de.uniwue.jpp.oscidrawing.Signal;

public interface Osci2DPlotter {
    public int signalValToImageXCoord(double val);

    public int signalValToImageYCoord(double val);

    public void drawSignalAt(Signal signal, int index, Color col);

    public void drawSignal(Signal signal, Color col);

    public BufferedImage getImage();

    public static Osci2DPlotter createImageCreator(int size, double scale, Color bgcol) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        for(int x = 0; x< size; x ++){                       // set backround color
            for(int y = 0; y< size; y ++){
                image.setRGB(x,y, bgcol.getRGB());
            }
        }
        Osci2DPlotter osci2DPlotter = new Osci2DPlotter() {
            @Override
            public int signalValToImageXCoord(double val) {
                //  return (x - in_min) * (out_max - out_min) / (in_max - in_min) + out_min;
                double xCoord = (val + scale) * (size -1) / (scale + scale);
                return (int)xCoord;
            }

            @Override
            public int signalValToImageYCoord(double val) {
                double yCoord = (val - scale)* (size-1)/ (-2 * scale );
                return (int) yCoord;
            }

            @Override
            public void drawSignalAt(Signal signal, int index, Color col) {
                if(signal.getChannelCount() != 2){
                    throw new IllegalArgumentException("the amount of channels is not 2");
                }
                int xCoord = signalValToImageXCoord( signal.getValueAt(0, index));
                int yCoord =signalValToImageYCoord(signal.getValueAt(1, index));
                if(xCoord >=0 && xCoord <= size-1 && yCoord >= 0 && yCoord <=size-1){
                    image.setRGB(xCoord, yCoord, col.getRGB());
                }
            }

            @Override
            public void drawSignal(Signal signal, Color col) {
                if(signal.isInfinite()){
                    throw new IllegalArgumentException("the signal is infinite.");
                }
                int size = signal.getSize();
                int channels = signal.getChannelCount();
                for( int index= 0; index < size; index ++){
                    drawSignalAt(signal, index, col);
                }
            }

            @Override
            public BufferedImage getImage() {
                return image;
            }
        };
        return osci2DPlotter;
    }
}
