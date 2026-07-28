package de.uniwue.jpp.oscidrawing;

public abstract class Signal {
    public abstract boolean isInfinite();

    public abstract int getSize();

    public abstract int getChannelCount();

    public abstract int getSampleRate();

    public abstract double getValueAtValid(int channel, int index);

    public double getDuration() {
        if(isInfinite()){
            throw new UnsupportedOperationException("the signal is infinite");
        }
        return (double)getSize() / getSampleRate();
    }

    public double getValueAt(int channel, int index) {
        if(!isInfinite()){                       // wenn der Signal endlich ist
            if(channel < 0 || channel > getChannelCount()-1 || index < 0 || index > getSize()-1){
                return 0;
            }
        }
        else{                                 // wenn der Signal unendlich ist
            if(channel < 0 && index < 0) {
                return 0;
            }
        }
        return getValueAtValid(channel, index);
    }
}
