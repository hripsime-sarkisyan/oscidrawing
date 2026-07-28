import de.uniwue.jpp.oscidrawing.Signal;
import de.uniwue.jpp.oscidrawing.generation.SignalFactory;
import de.uniwue.jpp.oscidrawing.generation.pathutils.Line;
import de.uniwue.jpp.oscidrawing.generation.pathutils.Point;
import de.uniwue.jpp.oscidrawing.io.PathImporter;
import de.uniwue.jpp.oscidrawing.visualization.SignalTimePlotter;

import java.awt.*;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;

public class Main {
    public static void main(String[] args) throws IOException {
        int width = 322;
        int height = 145;
        double valScale = 1.0;
        double timeScale = 1.5;
        Color bgcol = Color.BLACK;
        Color axiscol = Color.WHITE;
        SignalTimePlotter signalTimePlotter = SignalTimePlotter.createSignalTimePlotter(width,height, valScale, timeScale, bgcol, axiscol);
        int sampleRate = 1;
        int sampleIndex = -9;
       // System.out.println(signalTimePlotter.sampleIndexToImageXCoord(sampleIndex, sampleRate));
        double duration = 0.4;
       // Signal ramp = SignalFactory.rampUp(duration, sampleRate);
      //  int size = ramp.getSize();
     //   System.out.println(size);

        Signal appended = SignalFactory.append(SignalFactory.wave(Math::sin, 3, 2, 30), SignalFactory.rampUp(1, 30));
        System.out.println("value: " + appended.getValueAtValid(0,61));
        System.out.println("\n second test:  ");
        Signal append3 = SignalFactory.append(SignalFactory.wave(Math::sin, 3, 2, 30), SignalFactory.rampUp(1, 30),SignalFactory.rampDown(2, 30));
       // System.out.println( append3.getValueAt(0, 90));

        //from Path tests
        Line line = new Line(new Point(1,1), new Point(3,5) );
       // System.out.println("getPointAt: " + line.getPointAt(0.2));
        Point p1 = new Point(0,0);
        Point p2 = new Point(1,1);
        Line line1 = new Line(p1,p2);
        System.out.println("line1 value: " + line1.getPointAt(0.01));
        List<Point> points = new ArrayList<Point>();
        points.add(p1); points.add(p2);
        Signal pathSignal = SignalFactory.fromPath(points, 1.0, 100);
        System.out.println(pathSignal.getValueAt(0,15));
        List<String> lines = new ArrayList<>();
        lines.add("0.0,0.0");
        lines.add("0.5,0.0");
        lines.add("0.5,1.0");
        lines.add("-0.8,-0.8");
        Optional<List<Point>> opt = PathImporter.fromString(lines);
        System.out.println(opt);
        Reader reader = FileReader.nullReader();
        File file = new File("resources/samplePath.txt");
        String path = "C:\\Users\\sarki\\Documents\\PABS PP\\oscidrawing\\resources\\samplePath.txt";
      // System.out.println("does this match? " + pat.matcher(str).matches());
        Scanner scanner = new Scanner(file);
        String randomStr = "0.1,1.123";
        String content = Files.readString(Paths.get(path));
        Optional<List<Point>> opt2 = PathImporter.fromFile(path);
        //System.out.println(opt2);
        double [] arr = {1,2,3};
        System.out.println(Arrays.asList(arr));


    }
}
