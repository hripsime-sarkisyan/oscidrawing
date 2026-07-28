package de.uniwue.jpp.oscidrawing.io;

import de.uniwue.jpp.oscidrawing.generation.pathutils.Point;

import javax.imageio.IIOException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class PathImporter {
    public static Optional<List<Point>> fromString(List<String> lines) {
        Pattern pat = Pattern.compile("[-]?\\d+\\.\\d+");
        List<Point> points = new ArrayList<>();
        for(String line : lines){
            int index = 0;
            for(char s : line.toCharArray()){
                if(s == ','){
                    index = line.indexOf(s);
                   // System.out.println("index: " + index);
                }
            }
            if(index == 0){
                return Optional.empty();
            }
            String x = line.substring(0,index);
            String y = line.substring(index+1);      //line.length()+1, da die letzte exklusiv ist
           // System.out.println("x = " + x + " y = " + y);
            if(!pat.matcher(x).matches() || !pat.matcher(y).matches()){           // wenn es bei irgendein Punkt nicht gilt
                return Optional.empty();
            }
            else{
                Point p = new Point(Double.parseDouble(x),Double.parseDouble(y));
                points.add(p);
            }
        }
        return Optional.of(points);
    }

    public static Optional<List<Point>> fromFile(String path) {
       if(path == null || path.isEmpty()){
           return Optional.of(Collections.emptyList());
       }
        List<String> lines = new ArrayList<>();
        try {
            Stream<String> stream = Files.lines(Paths.get(path));
            stream.forEach(i -> lines.add(i));
        }
        catch (IOException e){
            return Optional.of(Collections.emptyList());
        }
        return fromString(lines);
         /*
            File file = new File(path);
            String content = Files.readString(Paths.get(path));

            if(file.length() == 0) {
                List<Point> empty = Collections.emptyList();
                return Optional.of(empty);
            }

            List<Integer> linesIndexex = new ArrayList<>();
            for(int i =0; i< content.toCharArray().length; i++ ){
                char s = content.toCharArray()[i];
                if( s == '\n' ) {                      // if s is
                    linesIndexex.add(i);
                }
            }
            //System.out.println("line indexes: " + linesIndexex);
            List<String> lines = new ArrayList<>();
            if(linesIndexex.size() == 0){             // only one point found
                lines.add(content);
                return fromString(lines);
            }
            else{                                                   // first element is the begining untill the first new line
                String firstLine = content.substring(0,linesIndexex.get(0));
                lines.add(firstLine);
                for(int i = 1; i< linesIndexex.size(); i++){                   //generate the lines
                    int startIndex = (linesIndexex.get(i-1)+1);
                    //System.out.println("startIndex: " + startIndex);
                    int endIndex =  linesIndexex.get(i);
                    String elem = content.substring(startIndex, endIndex);
                    lines.add(elem);
                }
                return fromString(lines);
            }
        }
             */

    }
}
