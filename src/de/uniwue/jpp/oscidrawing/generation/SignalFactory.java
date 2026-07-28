package de.uniwue.jpp.oscidrawing.generation;

import de.uniwue.jpp.oscidrawing.Signal;
import de.uniwue.jpp.oscidrawing.generation.pathutils.Line;
import de.uniwue.jpp.oscidrawing.generation.pathutils.Point;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.DoubleUnaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public abstract class SignalFactory {
    public static Signal fromValues(double[] signalData, int sampleRate) {
        if(sampleRate <= 0) {
            throw new IllegalArgumentException("the sample Rate is not positiv!");
        }
        return new Signal() {
            @Override
            public boolean isInfinite() {
                return false;
            }

            @Override
            public int getSize() {
                return signalData.length;
            }

            @Override
            public int getChannelCount() {
                return 1;                           // genau einen Channel
            }

            @Override
            public int getSampleRate() {
                return sampleRate;
            }

            @Override
            public double getValueAtValid(int channel, int index) {
                return signalData[index];            //Der i-te Samplepunkt ist gleich signalData[i]
            }
        };
    }

    public static Signal wave(DoubleUnaryOperator function, double frequency, double duration, int sampleRate) {
        if(frequency <= 0 || duration<= 0 || sampleRate <= 0) {
            throw new IllegalArgumentException("the arguments are not positiv");
        }
        return new Signal() {
            @Override
            public boolean isInfinite() {
                return false;
            }

            @Override
            public int getSize() {
                return (int) (sampleRate * duration);
            }

            @Override
            public int getChannelCount() {
                return 1;                         // genau einen Channel
            }

            @Override
            public int getSampleRate() {
                return sampleRate;
            }

            @Override
            public double getValueAtValid(int channel, int index) {
               double step = (frequency*2* Math.PI)/sampleRate ;
               return function.applyAsDouble(index * step);
            }
        };
    }

    public static Signal rampUp(double duration, int sampleRate) {
        if(sampleRate<= 0 || duration <= 0) {
            throw new IllegalArgumentException("Arguments are not positiv");
        }
        int size = (int) (sampleRate * duration);
        if(size < 2){
            throw new IllegalArgumentException("the size is lesser than 2");
        }
        return new Signal() {
            @Override
            public boolean isInfinite() {
                return false;
            }

            @Override
            public int getSize() {
                return size;
            }

            @Override
            public int getChannelCount() {
                return 1;
            }

            @Override
            public int getSampleRate() {
                return sampleRate;
            }

            @Override
            public double getValueAtValid(int channel, int index) {
               // int samples = getSize();
                return (double) index / (getSize()-1);
            }
        };
    }

    public static Signal combineMonoSignals(List<Signal> signals) {
        if(signals == null){
            throw new NullPointerException();
        }
        if(signals.isEmpty()){
            throw new IllegalArgumentException("the list is empty");
        }
        for(Signal signal1 : signals){
            if(signal1.getChannelCount() != 1){
                throw new IllegalArgumentException("the signal is not a monosignal");
            }
            for(Signal signal2 : signals){
                if(signal1.getSampleRate() != signal2.getSampleRate()){
                    throw new IllegalArgumentException("the Samplerates of signals are not the same");
                }
            }
        }
         return new Signal() {
            @Override
            public boolean isInfinite() {
                if(getSize() == -1){
                    return true;
                }
                return false;
            }

            @Override
            public int getSize() {
                List<Integer> sizes = new ArrayList<>();
                for(Signal signal: signals){
                    if(!signal.isInfinite()){                    // wenn die Signal endlich ist, dann hinzufuegen
                        sizes.add(signal.getSize());
                    }
                }
                if(sizes.isEmpty()){          // if all signals are endless
                    return -1;
                }
                List<Integer> sortedSizes = sizes.stream().sorted().collect(Collectors.toList());  // sort the sizes
                return sortedSizes.get(0);                                                    // get the minimum
            }

            @Override
            public int getChannelCount() {
                return signals.size();
            }

            @Override
            public int getSampleRate() {                               // da alle SampleaRates gleich sein sollen
                return signals.get(0).getSampleRate();                 // eine von Signals nehmen
            }

            @Override
            public double getValueAtValid(int channel, int index) {
                return signals.get(channel).getValueAtValid(0, index);
            }
        };
    }

    public static Signal combineMonoSignals(Signal... signals) {
        Signal monosignalCombined = SignalFactory.combineMonoSignals(Arrays.stream(signals).toList());
        return monosignalCombined;
    }

    public static Signal stereoFromMonos(Signal left, Signal right) {
        if(left.getSampleRate() != right.getSampleRate()){
            throw new IllegalArgumentException("signals don't have the same sample Rate");
        }
        if(left.getChannelCount() != 1 || right.getChannelCount() != 1){
            throw new IllegalArgumentException("Signals are not monosignals");
        }
        return new Signal() {
            @Override
            public boolean isInfinite() {
                return left.isInfinite() && right.isInfinite();            // only then infinite when both infinite
            }

            @Override
            public int getSize() {
                return Math.min(left.getSize(), right.getSize());        //the shortest
            }

            @Override
            public int getChannelCount() {
                return 2;
            }

            @Override
            public int getSampleRate() {
                if(left.getSampleRate() != right.getSampleRate()){
                    throw new IllegalArgumentException("the sample Rates are not the same");
                }
                return left.getSampleRate();
            }

            @Override
            public double getValueAtValid(int channel, int index) {
                double value = 0;
                if(channel == 0){
                    value = left.getValueAtValid(0, index);
                }
                else if(channel == 1 ){
                    value = right.getValueAtValid(0, index);
                }
                return value;
            }
        };
    }

    public static Signal extractChannels(Signal source, int... channels) {
        if(source == null){
            throw new NullPointerException();
        }
        for (int j : channels) {
            if (j >= source.getChannelCount() || j < 0) {
                throw new IllegalArgumentException("channel " + j + " is not a valid index");
            }
        }
        return new Signal() {
            @Override
            public boolean isInfinite() {
                return source.isInfinite();               // such as the source signal
            }

            @Override
            public int getSize() {
                return source.getSize();                               // such as the source signal
            }

            @Override
            public int getChannelCount() {
                return (int)Arrays.stream(channels).count();
            }

            @Override
            public int getSampleRate() {
                return source.getSampleRate();
            }

            @Override
            public double getValueAtValid(int channel, int index) {

                // an der Stelle channels[channel] mit dem index
                return source.getValueAtValid(Arrays.stream(channels).toArray()[channel], index);
            }
        };
    }

    public static Signal circle(double frequency, double duration, int sampleRate) {
        if(frequency <= 0 || duration<=0 || sampleRate<= 0){
            throw new IllegalArgumentException("Arguments are not positiv");
        }
        return SignalFactory.stereoFromMonos(SignalFactory.wave(Math::sin, frequency, duration, sampleRate),SignalFactory.wave(Math::cos, frequency, duration, sampleRate));
    }

    public static Signal cycle(Signal signal) {
        if(signal == null){
            throw new NullPointerException();
        }
        return new Signal() {
            @Override
            public boolean isInfinite() {
                return true;
            }

            @Override
            public int getSize() {
                return -1;
            }

            @Override
            public int getChannelCount() {
                return signal.getChannelCount();
            }

            @Override
            public int getSampleRate() {
                return signal.getSampleRate();
            }

            @Override
            public double getValueAtValid(int channel, int index) {
                if(!signal.isInfinite() && index >= signal.getSize()){          // if the signal is not infinite
                    // (index mod n), wobei n ist die Laenge des Signals        // and the index is not valid for signal
                    int newIndex = index % signal.getSize();
                    return signal.getValueAt(channel, newIndex);

                }
                return signal.getValueAt(channel, index);
            }
        };
    }

    public static Signal infiniteFromValue(double value, int sampleRate) {
        return new Signal() {
            @Override
            public boolean isInfinite() {
                return true;
            }

            @Override
            public int getSize() {
                return -1;
            }

            @Override
            public int getChannelCount() {
                return 1;
            }

            @Override
            public int getSampleRate() {
                return sampleRate;
            }

            @Override
            public double getValueAtValid(int channel, int index) {
                if(channel != 0 && index < 0) {
                    throw new IllegalArgumentException("the channl doesn't exist");
                }
                return value;
            }
        };
    }

    public static Signal take(int count, Signal source) {
        if(count < 0){
            throw new IllegalArgumentException("the count is negativ");
        }
        return new Signal() {
            @Override
            public boolean isInfinite() {
                return false;
            }

            @Override
            public int getSize() {
                return count;
            }

            @Override
            public int getChannelCount() {
                return source.getChannelCount();
            }

            @Override
            public int getSampleRate() {
                return source.getSampleRate();
            }

            @Override
            public double getValueAtValid(int channel, int index) {
                if(!source.isInfinite()){
                    if(index > source.getSize() && source.getSize() <= count){
                        return 0;
                    }
                }
                return source.getValueAt(channel, index);
            }
        };
    }

    public static Signal drop(int count, Signal source) {
        if(count< 0){
            throw new IllegalArgumentException("the count is negative");
        }
        return new Signal() {
            @Override
            public boolean isInfinite() {
                return source.isInfinite();
            }

            @Override
            public int getSize() {
                if(!source.isInfinite() ){
                    if(count <= source.getSize()){
                        return source.getSize() - count;
                    }
                        return 0;
                }
                return -1;                           // if the signal is infinte
            }

            @Override
            public int getChannelCount() {
                return source.getChannelCount();
            }

            @Override
            public int getSampleRate() {
                return source.getSampleRate();
            }

            @Override
            public double getValueAtValid(int channel, int index) {
                return source.getValueAt(channel, index + count);
            }
        };
    }

    public static Signal transform(DoubleUnaryOperator function, Signal source) {
        if(function == null || source == null){
            throw new NullPointerException();
        }
        return new Signal() {
            @Override
            public boolean isInfinite() {
                return source.isInfinite();
            }

            @Override
            public int getSize() {
                return source.getSize();
            }

            @Override
            public int getChannelCount() {
                return source.getChannelCount();
            }

            @Override
            public int getSampleRate() {
                return source.getSampleRate();
            }

            @Override
            public double getValueAtValid(int channel, int index) {
                return function.applyAsDouble(source.getValueAt(channel, index));
            }
        };
    }

    public static Signal scale(double amplitude, Signal source) {
        if(source ==  null){
            throw new NullPointerException();
        }
        return new Signal() {
            @Override
            public boolean isInfinite() {
                return source.isInfinite();
            }

            @Override
            public int getSize() {
                return source.getSize();
            }

            @Override
            public int getChannelCount() {
                return source.getChannelCount();
            }

            @Override
            public int getSampleRate() {
                return source.getSampleRate();
            }

            @Override
            public double getValueAtValid(int channel, int index) {
                return source.getValueAt(channel,index ) * amplitude;
            }
        };
    }

    public static Signal reverse(Signal source) {
        if(source == null){
            throw new NullPointerException();
        }
        if(source.isInfinite()){
            throw new IllegalArgumentException("the signal can't be reversed because it's infinite");
        }
        return new Signal() {
            @Override
            public boolean isInfinite() {
                return false;
            }

            @Override
            public int getSize() {
                return source.getSize();
            }

            @Override
            public int getChannelCount() {
                return source.getChannelCount();
            }

            @Override
            public int getSampleRate() {
                return source.getSampleRate();
            }

            @Override
            public double getValueAtValid(int channel, int index) {
                int reverseIndex = source.getSize() -1 - index;               // ("Größe von source"-1-index)
                return source.getValueAt(channel, reverseIndex);
            }
        };
    }

    public static Signal rampDown(double duration, int sampleRate) {
        if(duration<=0 || sampleRate<=0){
            throw new IllegalArgumentException("the arguments are negative");
        }
       // Signal source = SignalFactory.rampUp(duration, sampleRate);          // get the signal
        return SignalFactory.reverse(SignalFactory.rampUp(duration, sampleRate));                                  // then reverse the values
    }

    public static Signal merge(BiFunction<Double, Double, Double> function, Signal s1, Signal s2) {
        if(function == null || s1 == null || s2 == null){
            throw new NullPointerException();
        }
        if(s1.getSampleRate() != s2.getSampleRate() || s1.getChannelCount() != s2.getChannelCount()){
            throw new IllegalArgumentException("the signals have different sample rates or number of channels");
        }
        return new Signal() {
            @Override
            public boolean isInfinite() {
                return s1.isInfinite() && s2.isInfinite();
            }

            @Override
            public int getSize() {
                if(!isInfinite()){
                    return Math.min(s1.getSize(), s2.getSize());
                }
                return -1;
            }

            @Override
            public int getChannelCount() {
                return s1.getChannelCount();
            }

            @Override
            public int getSampleRate() {
                return s1.getSampleRate();
            }

            @Override
            public double getValueAtValid(int channel, int index) {
                double s1Val = s1.getValueAt(channel, index);
                double s2Val = s2.getValueAt(channel, index);
                return function.apply(s1Val, s2Val);
            }
        };
    }

    public static Signal add(Signal s1, Signal s2) {
        if(s1 == null || s2 == null){
            throw new NullPointerException();
        }
        if(s1.getSampleRate() != s2.getSampleRate() || s1.getChannelCount() != s2.getChannelCount()){
            throw new IllegalArgumentException("the signals have different sample rates or number of channels");
        }
        return new Signal() {
            @Override
            public boolean isInfinite() {
                return s1.isInfinite() && s2.isInfinite();
            }

            @Override
            public int getSize() {
                if(!isInfinite()){
                    return Math.min(s1.getSize(), s2.getSize());
                }
                return -1;
            }

            @Override
            public int getChannelCount() {
                return s1.getChannelCount();
            }

            @Override
            public int getSampleRate() {
                return s1.getSampleRate();
            }

            @Override
            public double getValueAtValid(int channel, int index) {
                if(!isInfinite()){                        // if it's not endless and index is out of size
                    if(index >= getSize() || index < 0){
                        throw new IllegalArgumentException("the index " + index + " is invalid");
                    }
                }
                return (s1.getValueAt(channel, index) + s2.getValueAt(channel, index));
            }
        };
    }

    public static Signal mult(Signal s1, Signal s2) {
        if(s1 == null || s2 == null){
            throw new NullPointerException();
        }
        if(s1.getSampleRate() != s2.getSampleRate() || s1.getChannelCount() != s2.getChannelCount()){
            throw new IllegalArgumentException("the signals have different sample rates or number of channels");
        }
        return new Signal() {
            @Override
            public boolean isInfinite() {
                return s1.isInfinite() && s2.isInfinite();
            }

            @Override
            public int getSize() {
                if(!isInfinite()){
                    return Math.min(s1.getSize(), s2.getSize());
                }
                return -1;
            }

            @Override
            public int getChannelCount() {
                return s1.getChannelCount();
            }

            @Override
            public int getSampleRate() {
                return s1.getSampleRate();
            }

            @Override
            public double getValueAtValid(int channel, int index) {
                if(!isInfinite()){                        // if it's not endless and index is out of size
                    if(index >= getSize() || index < 0){
                        throw new IllegalArgumentException("the index " + index + " is invalid");
                    }
                }
                return (s1.getValueAt(channel, index) * s2.getValueAt(channel, index));
            }
        };
    }

    public static Signal append(List<Signal> signals) {
        if(signals == null){
            throw new NullPointerException();
        }
        if(signals.isEmpty()){
            throw new IllegalArgumentException("signals is empty");
        }
        for(Signal signal1 : signals){
            if(signals.indexOf(signal1) != signals.size()-1 && signal1.isInfinite()){
                throw new IllegalArgumentException("signal is infinite");
            }
            for(Signal signal2 : signals){
                if(signal1.getSampleRate() != signal2.getSampleRate()){
                    throw new IllegalArgumentException("The sample Rates are not the same");
                }
                if(signal1.getChannelCount() != signal2.getChannelCount()){
                    throw new IllegalArgumentException("Number of channels are not the same");
                }
            }
        }
        return new Signal() {
            @Override
            public boolean isInfinite() {
                return signals.get(signals.size()-1).isInfinite();
            }

            @Override
            public int getSize() {
                if(!isInfinite()){                     // if not endless, then the sum of all the signals
                    int sum = 0;
                    for(Signal signal: signals){
                        sum += signal.getSize();
                    }
                    return sum;
                }
                return -1;                               // otherwise -1 for endless signals
            }

            @Override
            public int getChannelCount() {
                return signals.get(0).getChannelCount();
            }

            @Override
            public int getSampleRate() {
                return signals.get(0).getSampleRate();
            }

            @Override
            public double getValueAtValid(int channel, int index) {
                double value = 0;
                int sum = 0;
                if (isInfinite()) {
                    for (int i = 0; i < signals.size()-1; i++) {      // wenn die letzte Signal unendlich ist
                        sum = sum + signals.get(i).getSize() - 1;
                        if (index <= sum) {
                            return signals.get(i).getValueAt(channel, index);
                        }
                    }
                    // fuer die letzte Signal
                    return signals.get(signals.size()-1).getValueAt(channel, index-sum-1);
                }
                else {
                    int sumN = 0;
                    for(Signal signal: signals){
                        sumN = sumN + signal.getSize();
                        System.out.println("current sum: " + sumN);
                        if(index < sumN){
                            System.out.println("signal: " + signal.getSize());
                            return signal.getValueAtValid(channel, index-sumN+signal.getSize());
                        }
                    }
                }
                return value;
            }
        };
    }

    public static Signal append(Signal... signals) {
        if(signals == null){
            throw new NullPointerException();
        }
        if(Arrays.stream(signals).toList().isEmpty()) {
            throw new IllegalArgumentException("signals is empty");
        }
        return SignalFactory.append(Arrays.stream(signals).toList());
    }

    public static Signal translate(List<Double> distances, Signal signal) {
        if(distances == null || signal == null){
            throw new NullPointerException();
        }
        if(distances.size() != signal.getChannelCount()){
            throw new IllegalArgumentException("the number of channels is not the same as the number of distances");
        }
        return new Signal() {
            @Override
            public boolean isInfinite() {
                return signal.isInfinite();
            }

            @Override
            public int getSize() {
                return signal.getSize();
            }

            @Override
            public int getChannelCount() {
                return signal.getChannelCount();
            }

            @Override
            public int getSampleRate() {
                return signal.getSampleRate();
            }

            @Override
            public double getValueAtValid(int channel, int index) {
                double valueToAdd = distances.get(channel);
                return signal.getValueAt(channel, index) + valueToAdd;
            }
        };
    }

    public static Signal fromPath(List<Point> points, double frequency, int sampleRate) {
        if(frequency <=0) {
            throw new IllegalArgumentException("the frequency is not positiv");
        }
        if(sampleRate <=0){
            throw new IllegalArgumentException("the sample Rate is not positiv");
        }
        if(points.isEmpty() || points.size() == 1){
            throw new IllegalArgumentException("the points are not valid");
        }
        double duration = 1/frequency;                   //Kehrwert von frequency
        List<Line> lines = new ArrayList<>();
        List<Double> lineLengths = new ArrayList<>();
        double pathLength = 0;
        for(int i = 1; i< points.size(); i++){                        // 1 kleiner
            Line line = new Line(points.get(i-1), points.get(i));
            double length = line.length();
            lines.add(line);
            lineLengths.add(length);
            pathLength += length;
        }
        List<Double> normalizedLineLengths = new ArrayList<>();
        for(double lineLength : lineLengths){
            normalizedLineLengths.add(lineLength/pathLength);
        }
        List<Integer> pointsPerLine = new ArrayList<>();
        for(double nLen : normalizedLineLengths){
            double lDur = duration * nLen;
            int samplepointCount = (int)(lDur * sampleRate);              // abrunden
            pointsPerLine.add(samplepointCount);
        }

        List<Point> interpolatedPoints = new ArrayList<>();
        for(Line line : lines){
            List<Point> interpolatedPointsOfLine = new ArrayList<>();
            int numPoints = pointsPerLine.get(lines.indexOf(line));
            List<Double> indices = Stream.iterate(0.0, x -> x+1).limit(numPoints).toList();
            List<Double> lineProgress = new ArrayList<>();
            for(Double i : indices){
                double lProgress =  i/ numPoints;
                lineProgress.add(lProgress);
                interpolatedPointsOfLine.add(line.getPointAt(lProgress));
            }
            // Fügen Sie alle Elemente von interpolatedPointsOfLine am Ende von interpolatedPoints ein.
            interpolatedPoints.addAll(interpolatedPointsOfLine);                 //add all points per line
        }
        Signal stereoPath = new Signal() {
            @Override
            public boolean isInfinite() {
                return false;
            }

            @Override
            public int getSize() {
                return interpolatedPoints.size();
            }

            @Override
            public int getChannelCount() {
                return 2;                           // x and y coordinates
            }

            @Override
            public int getSampleRate() {
                return sampleRate;
            }

            @Override
            public double getValueAtValid(int channel, int index) {
                if(index < 0 || index > interpolatedPoints.size()){
                    throw new IllegalArgumentException("index is not valid");
                }
                if(channel == 0){
                    return interpolatedPoints.get(index).getX();          // in channel 0 the x values
                }
                else if(channel == 1){
                    return interpolatedPoints.get(index).getY();
                }
                throw new IllegalArgumentException("the channel is not valid");
            }
        };
        return stereoPath;
    }



    /* Optional */
    public static Signal myCoolSignal() {
        return null;
    }
}
