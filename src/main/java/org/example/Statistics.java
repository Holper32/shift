package org.example;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;

public class Statistics {
    private int count=0;
    private BigDecimal sum=BigDecimal.ZERO;
    // целые числа
    private BigInteger intMin=null;
    private BigInteger intMax=null;
    //вещественные числа
    private BigDecimal floatMin=null;
    private BigDecimal floatMax=null;
    // строки
    private int minStringLength=Integer.MAX_VALUE;
    private int maxStringLength=0;

    public void addInt(String value) {
        count++;
        BigInteger intValue=new BigInteger(value);
        if(intMin==null||intValue.compareTo(intMin)<0){
            intMin=intValue;
        }
        if(intMax==null||intValue.compareTo(intMax)>0){
            intMax=intValue;
        }
        sum=sum.add(new BigDecimal(intValue));
    }
    public void addFloat(String value) {
        count++;
        BigDecimal floatValue=new BigDecimal(value);
        if(floatMin==null||floatValue.compareTo(floatMin)<0){
            floatMin=floatValue;
        }
        if(floatMax==null||floatValue.compareTo(floatMax)>0){
            floatMax=floatValue;
        }
        sum=sum.add(floatValue);
    }
    public void addString(String value) {
        count++;
        if(value.length()<minStringLength){
            minStringLength=value.length();
        }
        if(value.length()>maxStringLength){
            maxStringLength=value.length();
        }
    }
    public int getCount() {
        return count;
    }
    //краткая статистика
    public String getShortStats(DataType type) {
        return "Количество элементов: " + count;
    }
    //полная статистика
    public String getFullStats(DataType type) {
        StringBuilder stats = new StringBuilder();
        stats.append("колличество эдементов: ").append(count).append("\n");
        if (count > 0) {
            switch (type) {
                case INTEGER:
                    stats.append("Минимальное значение: ").append(intMin).append("\n");
                    stats.append("Максимальное значение: ").append(intMax).append("\n");
                    stats.append("Сумма: ").append(sum).append("\n");
                    stats.append("Среднее: ").append(
                            sum.divide(BigDecimal.valueOf(count), 10, RoundingMode.HALF_UP)
                    );
                    break;
                case FLOAT:
                    stats.append("Минимальное значение: ").append(floatMin).append("\n");
                    stats.append("Максимальное значение: ").append(floatMax).append("\n");
                    stats.append("Сумма: ").append(sum).append("\n");
                    stats.append("Среднее: ").append(
                            sum.divide(BigDecimal.valueOf(count), 10, RoundingMode.HALF_UP)
                    );
                    break;
                case STRING:
                    stats.append("Длина самой короткой строки: ").append(minStringLength).append("\n");
                    stats.append("Длина самой длинной строки: ").append(maxStringLength);
                    break;
            }
        }

        return stats.toString();
    }
}
