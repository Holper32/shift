package org.example;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            return;
        }
        Config config=Config.parseArgs(args);
        if (config.getInputFiles().isEmpty()){
            System.err.println("Ошибка: не указаны файлы");
            printUsage();
            return;
        }
        Filter filter=new Filter(config);
        filter.process();
    }
    private static void printUsage() {
        System.out.println("Утилита фильтрации содержимого файлов");
        System.out.println("\nИспользование: java -jar filter-util.jar [опции] файл1 файл2 ...");
        System.out.println();
        System.out.println("Опции:");
        System.out.println("  -o <путь>    Путь для выходных файлов ");
        System.out.println("  -p <префикс> Префикс имен выходных файлов");
        System.out.println("  -a           Добавлять данные в существующие файлы");
        System.out.println("  -s           Выводить краткую статистику");
        System.out.println("  -f           Выводить полную статистику");
        System.out.println();
        System.out.println("Примеры:");
        System.out.println("  java -jar filter-util.jar -s -a -p sample- file1.txt file2.txt");
        System.out.println("  java -jar filter-util.jar -o ./output -f data.txt");
    }
}