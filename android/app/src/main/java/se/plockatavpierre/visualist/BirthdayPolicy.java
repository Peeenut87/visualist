package se.plockatavpierre.visualist;
import java.time.*;
import java.time.temporal.ChronoUnit;
final class BirthdayPolicy {
 static LocalDate at(int year,int month,int day){YearMonth ym=YearMonth.of(year,month);return ym.atDay(Math.min(day,ym.lengthOfMonth()));}
 static LocalDate next(LocalDate today,int month,int day){LocalDate d=at(today.getYear(),month,day);return d.isBefore(today)?at(today.getYear()+1,month,day):d;}
 static long days(LocalDate today,int month,int day){return ChronoUnit.DAYS.between(today,next(today,month,day));}
 static boolean due(LocalDate today,int month,int day,int lead){long n=days(today,month,day);return n>=0&&n<=lead;}
}
