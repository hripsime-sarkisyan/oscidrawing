package de.uniwue.jpp.oscidrawing.io;

import de.uniwue.jpp.oscidrawing.Signal;
import java.io.*;

public class AudioExporter {

    public static boolean writeChannelToFile(String path, Signal signal, int channel) {
        if(signal.isInfinite()){
            throw new IllegalArgumentException("the signal is infinite");
        }
        //2nd version

        try {
            int size = signal.getSize();
            float[] samplepoints = new float[size];
            FileOutputStream fileOutputStream = new FileOutputStream(path +".raw");
            DataOutputStream outStream = new DataOutputStream(fileOutputStream);
            for (int i = 0; i < size; i++) {
                samplepoints[i] = (float) signal.getValueAt(channel, i);
                outStream.writeFloat(samplepoints[i]);
            }
            return true;
        }
        catch(IOException e){
            return false;
        }

    }

    public static boolean writeStereoToFiles(String path, Signal signal) {
        if(signal.isInfinite()){
            throw new IllegalArgumentException("the signal is infinite");
        }
        if(signal.getChannelCount() != 2) {
            throw new IllegalArgumentException("the amount of channels is not 2");
        }
        String channelLeft = path + "left";
        String channelRight = path + "right";

        boolean left = writeChannelToFile(channelLeft, signal, 0);
        boolean right = writeChannelToFile(channelRight, signal, 1);

        return left && right;
    }
}
