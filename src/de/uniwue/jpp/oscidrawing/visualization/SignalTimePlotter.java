package de.uniwue.jpp.oscidrawing.visualization;

import java.awt.*;
import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.IndexColorModel;
import java.util.Arrays;

import de.uniwue.jpp.oscidrawing.Signal;

public interface SignalTimePlotter {

    public int sampleIndexToImageXCoord(int sampleIndex, int sampleRate);

    public int signalValToImageYCoord(double val);

    public void drawSignalAt(Signal signal, int channel, int index, Color col);

    public void drawSignal(Signal signal, int channel, Color col);

    public void drawSignal(Signal signal, Color... colors);

    public BufferedImage getImage();

    public static SignalTimePlotter createSignalTimePlotter(int width, int height, double valScale, double timeScale, Color bgcol, Color axiscol) {
        // IndexColorModel indexColorModel = new IndexColorModel();
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
       // Graphics2D ig2 = img.createGraphics();
       // ig2.setBackground(bgcol);                           // set the backround color
        int axisCoord = 0;
        axisCoord = height/2;
        for(int x = 0; x< width ; x++){                        // set tge backround color manually
            for(int y = 0; y < height; y++){
                if(y == axisCoord){                      // mittlere Zeile mit anderer Farbe
                    img.setRGB(x, axisCoord, axiscol.getRGB());
                }
                else{
                    img.setRGB(x, y, bgcol.getRGB());
                }
            }
        }
        SignalTimePlotter signalTimePlotter = new SignalTimePlotter() {
            @Override
            public int sampleIndexToImageXCoord(int sampleIndex, int sampleRate) {
                double xValue = (sampleIndex) * (width-1) / (sampleRate * timeScale -1 );
                return (int )xValue;
            }

            @Override
            public int signalValToImageYCoord(double val) {
                // syntax: map(value, fromLow, fromHigh, toLow, toHigh)
                // return (x - in_min) * (out_max - out_min) / (in_max - in_min) + out_min;
                double yValue = (val - valScale) * (height-1) / (-2* valScale);
                return (int)yValue;
            }

            @Override
            public void drawSignalAt(Signal signal, int channel, int index, Color col) {
               //f(signal.getChannelCount() != 2){
              //    throw new IllegalArgumentException("the amount of channels is not 2");
              //}
                double signalValue = signal.getValueAt(channel, index);    // value mit 1. Channel
                int sampleRate = signal.getSampleRate();
                int x = sampleIndexToImageXCoord(index, sampleRate);
                int y = signalValToImageYCoord(signalValue);
                if(x >= 0 && x<= width-1 && y >=0 && y <= height-1){  // wenn inerhalb vom Bild liegt
                    img.setRGB(x, y, col.getRGB());
                }
                 // sonst nichts machen
            }

            @Override
            public void drawSignal(Signal signal, int channel, Color col) {
                int countPoints = signal.getSize();
                for(int i =0; i< countPoints; i++){
                    drawSignalAt(signal, channel, i, col);
                }
            }

            @Override
            public void drawSignal(Signal signal, Color... colors) {
                if(signal.isInfinite()){
                    throw new IllegalArgumentException("the signal is infinite");
                }
                if(Arrays.stream(colors).count() != signal.getChannelCount()){
                    throw new IllegalArgumentException("amunts of channels and signals are not the same");
                }
                int amountChannel = signal.getChannelCount();
                int size = signal.getSize();
                for(int channel =0; channel< amountChannel; channel ++){
                    for(int index = 0; index< size; index ++){
                        drawSignalAt(signal, channel, index, Arrays.stream(colors).toList().get(channel));
                        // a color for every channel
                    }
                }
            }

            @Override
            public BufferedImage getImage() {
                return img;
            }
        };
        return signalTimePlotter;
    }
}
