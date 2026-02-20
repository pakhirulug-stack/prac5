package Prac5;

import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;

public class Main {

    enum LogLevel {
        INFO(1), WARNING(2), ERROR(3);
        int value;
        LogLevel(int v){ value = v; }
    }

    static class Logger {

        private static volatile Logger instance;
        private static final Object lock = new Object();

        private LogLevel currentLevel;
        private String filePath;
        private int maxFileSizeKB;

        private Logger() {
            loadConfig();
        }

        public static Logger getInstance() {
            if (instance == null) {
                synchronized (Logger.class) {
                    if (instance == null) {
                        instance = new Logger();
                    }
                }
            }
            return instance;
        }

        private void loadConfig() {
            try {
                List<String> lines = Files.readAllLines(Paths.get("config.txt"));
                for (String line : lines) {
                    String[] parts = line.split("=");
                    if (parts.length != 2) continue;

                    String key = parts[0].trim();
                    String value = parts[1].trim();

                    if (key.equals("logFilePath"))
                        filePath = value;
                    else if (key.equals("logLevel"))
                        currentLevel = LogLevel.valueOf(value);
                    else if (key.equals("maxFileSizeKB"))
                        maxFileSizeKB = Integer.parseInt(value);
                }
            } catch (Exception e) {
                filePath = "log.txt";
                currentLevel = LogLevel.INFO;
                maxFileSizeKB = 100;
            }
        }

        public synchronized void setLogLevel(LogLevel level){
            currentLevel = level;
        }

        public void log(String message, LogLevel level){
            if(level.value < currentLevel.value) return;

            synchronized (lock){
                try {
                    rotateIfNeeded();

                    String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
                    String logMessage = time + " [" + level + "] " + message;

                    FileWriter fw = new FileWriter(filePath, true);
                    fw.write(logMessage + "\n");
                    fw.close();

                    System.out.println(logMessage);

                } catch (Exception e){
                    System.out.println(e.getMessage());
                }
            }
        }

        private void rotateIfNeeded() throws IOException {
            File file = new File(filePath);
            if(!file.exists()) return;

            if(file.length() > maxFileSizeKB * 1024){
                String newName = "log_" + System.currentTimeMillis() + ".txt";
                file.renameTo(new File(newName));
            }
        }
    }

    static class LogReader {
        public static void read(LogLevel level){
            try{
                List<String> lines = Files.readAllLines(Paths.get("log.txt"));
                for(String line : lines){
                    if(line.contains("[" + level + "]"))
                        System.out.println(line);
                }
            } catch(Exception e){
                System.out.println(e.getMessage());
            }
        }
    }

    static class Report {
        String header;
        String content;
        String footer;
        List<String> sections = new ArrayList<>();
    }

    interface IReportBuilder {
        void setHeader(String h);
        void setContent(String c);
        void setFooter(String f);
        void addSection(String name, String content);
        Report getReport();
    }

    static class TextReportBuilder implements IReportBuilder {

        private Report report = new Report();

        public void setHeader(String h){ report.header = h; }
        public void setContent(String c){ report.content = c; }
        public void setFooter(String f){ report.footer = f; }

        public void addSection(String name, String content){
            report.sections.add("SECTION: " + name + "\n" + content);
        }

        public Report getReport(){ return report; }
    }

    static class ReportDirector {
        public void construct(IReportBuilder builder){
            builder.setHeader("ANNUAL REPORT");
            builder.addSection("Sales", "Sales data...");
            builder.addSection("Marketing", "Marketing data...");
            builder.setContent("Prac5.Dr5.Main Content...");
            builder.setFooter("Confidential");
        }
    }

    static class Weapon implements Cloneable {
        String name;
        int damage;

        public Weapon clone() {
            try { return (Weapon) super.clone(); }
            catch(Exception e){ return null; }
        }
    }

    static class Armor implements Cloneable {
        String name;
        int defense;

        public Armor clone(){
            try { return (Armor) super.clone(); }
            catch(Exception e){ return null; }
        }
    }

    static class Skill implements Cloneable {
        String name;
        int power;

        public Skill clone(){
            try { return (Skill) super.clone(); }
            catch(Exception e){ return null; }
        }
    }

    static class GameCharacter implements Cloneable {
        int health, strength, agility, intelligence;
        Weapon weapon;
        Armor armor;
        List<Skill> skills = new ArrayList<>();

        public GameCharacter clone(){
            try{
                GameCharacter copy = (GameCharacter) super.clone();
                copy.weapon = weapon.clone();
                copy.armor = armor.clone();
                copy.skills = new ArrayList<>();
                for(Skill s : skills)
                    copy.skills.add(s.clone());
                return copy;
            }catch(Exception e){
                return null;
            }
        }
    }

    public static void main(String[] args) throws Exception {

        Logger logger = Logger.getInstance();

        ExecutorService executor = Executors.newFixedThreadPool(3);

        for(int i=0; i<5; i++){
            int id = i;
            executor.submit(() -> {
                logger.log("Message from thread " + id, LogLevel.INFO);
                logger.log("Warning from thread " + id, LogLevel.WARNING);
                logger.log("Error from thread " + id, LogLevel.ERROR);
            });
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        LogReader.read(LogLevel.ERROR);

        ReportDirector director = new ReportDirector();
        TextReportBuilder builder = new TextReportBuilder();
        director.construct(builder);
        Report report = builder.getReport();

        System.out.println(report.header);
        for(String s : report.sections)
            System.out.println(s);
        System.out.println(report.content);
        System.out.println(report.footer);

        GameCharacter hero = new GameCharacter();
        hero.health = 100;
        hero.strength = 50;

        hero.weapon = new Weapon();
        hero.weapon.name = "Sword";
        hero.weapon.damage = 30;

        hero.armor = new Armor();
        hero.armor.name = "Steel Armor";
        hero.armor.defense = 40;

        Skill fire = new Skill();
        fire.name = "Fireball";
        fire.power = 60;
        hero.skills.add(fire);

        GameCharacter clone = hero.clone();
        clone.weapon.name = "Magic Sword";

        System.out.println(hero.weapon.name);
        System.out.println(clone.weapon.name);
    }
}