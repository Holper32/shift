package org.example;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class Config {
    private List<String> inputFiles=new ArrayList<>();
    private String outputPath=".";
    private String prefix="";
    private boolean appendMode = false;
    private boolean shortStats = false;
    private boolean fullStats = false;
    public static Config parseArgs(String[] args) {
        Config config=new Config();
        for (int i = 0; i < args.length; i++) {
            String arg=args[i];
            switch (arg) {
                case "-o":
                    if (i+1<args.length) {
                        config.outputPath=args[++i];
                    }
                    break;
                case "-p":
                    if (i+1<args.length) {
                        config.prefix=args[++i];
                    }
                    break;
                case "-a":
                    config.appendMode=true;
                    break;
                case "-s":
                    config.shortStats=true;
                    break;
                case "-f":
                    config.fullStats=true;
                    break;
                default:
                    if (!arg.startsWith("-")) {
                        config.inputFiles.add(arg);
                    }
                    break;
            }
        }
        return config;
    }
    public String  getOutputFileName(DataType type){
        String baseName;
        switch (type) {
            case INTEGER:
                baseName = "integers.txt";
                break;
            case FLOAT:
                baseName = "floats.txt";
                break;
            case STRING:
                baseName = "strings.txt";
                break;
            default:
                baseName = "unknown.txt";
        }
        return outputPath + File.separator + prefix + baseName;
    }
    public List<String> getInputFiles() {
        return inputFiles;
    }

    public String getOutputPath() {
        return outputPath;
    }

    public String getPrefix() {
        return prefix;
    }

    public boolean isAppendMode() {
        return appendMode;
    }

    public boolean isShortStats() {
        return shortStats;
    }

    public boolean isFullStats() {
        return fullStats;
    }
}
