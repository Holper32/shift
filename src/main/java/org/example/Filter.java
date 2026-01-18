package org.example;

import java.io.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class Filter {
    private static final Pattern INTEGER_PATTERN = Pattern.compile("-?\\d+");
    private static final Pattern FLOAT_PATTERN = Pattern.compile("^-?\\d+(\\.\\d+)?([Ee][+-]?\\d+)?$");

    private Map<DataType, Statistics> stats = new HashMap<>();
    private Map<DataType, BufferedWriter> writes  = new HashMap<>();
    private Config config;
    public Filter(Config config) {
        this.config = config;
        for (DataType dataType : DataType.values()) {
            stats.put(dataType, new Statistics());
        }
    }
    public void process() {
        try {
            //создаем директорию
            Files.createDirectories(Paths.get(config.getOutputPath()));
            //обрабатываем все файлы
            for (String inputFile : config.getInputFiles()) {
                try {
                    processFile(inputFile);

                }catch (IOException e) {
                    System.err.println("Ошибка обработки файла " + inputFile +":" + e.getMessage());
                }
            }
            //закрываем файлы
            close();

            //выввод статистики
            printStats();
        }catch (IOException e) {
            System.err.println("Ошибка "+e.getMessage());
        }
    }
    private void processFile(String inputFile) throws IOException {
        try (BufferedReader bufferedReader= new BufferedReader(new FileReader(inputFile))){
            String line;
            int lineNumber=0;
            while ((line = bufferedReader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                try {
                    DataType dataType=Type(line);

                    writeData(dataType, line);

                    updateStatistics(dataType, line);

                }catch (Exception e) {
                    System.err.println("Ошибка в строке " + lineNumber + " файла " + inputFile +
                            ": " + e.getMessage() + " (значение: '" + line + "')");
                }
            }
            System.out.println("файл(ы) успешно отсортирован(Ы)");
        }catch (FileNotFoundException e) {
            System.err.println("Файл не найден: "+ inputFile);
        }
    }
    private DataType Type(String value){
        if (INTEGER_PATTERN.matcher(value).matches()) {
            try {
                new BigInteger(value);
                return DataType.INTEGER;
            }catch (NumberFormatException e) {
                return DataType.STRING;
            }
        }
        if (FLOAT_PATTERN.matcher(value).matches()) {
            try {
                new BigDecimal(value);
                return DataType.FLOAT;
            }catch (NumberFormatException e) {
                return DataType.STRING;
            }
        }
        return DataType.STRING;
    }
    //метод для записи в файл
    private void writeData(DataType dataType, String value) throws IOException {
        BufferedWriter bufferedWriter = writes.get(dataType);
        if (bufferedWriter == null && stats.get(dataType).getCount() >0) {
            String fileName=config.getOutputFileName(dataType);
            bufferedWriter=new BufferedWriter(new FileWriter(fileName, config.isAppendMode()));
            writes.put(dataType, bufferedWriter);
        }
        if (bufferedWriter != null) {
            bufferedWriter.write(value);
            bufferedWriter.newLine();
        }
    }
    private  void updateStatistics(DataType dataType, String value) {
        Statistics stat=stats.get(dataType);
        switch (dataType) {
            case INTEGER:
               stat.addInt(value);
               break;
            case FLOAT:
                stat.addFloat(value);
                break;
            case STRING:
                stat.addString(value);
                break;
        }
    }
    private void close() {
        for (BufferedWriter bufferedWriter : writes.values()) {
            try {
                if (bufferedWriter != null) {
                    bufferedWriter.close();
                }
            }catch (IOException e) {
                System.err.println("ошибка закрытия файла"+ e.getMessage());
            }
        }
    }
    private String getType(DataType dataType) {
        switch (dataType) {
            case INTEGER:  return  "Целые числа";
            case FLOAT: return "Вещественные числа";
            case STRING: return "Строки";
            default: return "неизвестиный тип";
        }
    }
    private void printStats() {

        if (!config.isFullStats() && !config.isShortStats()) {
            return;
        }

        System.out.println("\n СТАТИСТИКА ");

        boolean hasData = false;
        for (DataType dataType : DataType.values()) {
            Statistics stat = stats.get(dataType);
            if (stat.getCount() > 0) {
                hasData = true;
                System.out.println("\n" + getType(dataType) + ":");

                if (config.isFullStats()) {
                    System.out.println(stat.getFullStats(dataType));
                } else if (config.isShortStats()) {
                    System.out.println(stat.getShortStats(dataType));
                }
            }
        }

        if (!hasData) {
            System.out.println("Нет данных для отображения статистики.");
        }
    }
}
