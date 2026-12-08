import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.time.LocalTime;
import java.time.Duration;

class LogReader
{
    private int sessionTime;
    private int idleTime;
    private ArrayList<String> achievements;
    private File file;


    /**
    * Construct a new LogReader that parses a given file.
    *
    * @param file The file this reader will read.
    */
    public LogReader(File file)
    {
        this.file = file;
        sessionTime = 0;
        idleTime = 0;
        achievements = new ArrayList<>();
    }

    /**
    * Read the file and extract information.
    *
    * @return A bool describing if the read operation was successful.
    */
    public boolean readFile()
    {
        // Super advanced regex for the super advanced needs.
        // There are -5 people who can read this.
        //                                        Time info                    message source and type
        //                                Match   [hh:mm:ss]                   [Thread/Level]    : Message
        Pattern linePattern = Pattern.compile("^\\[(\\d{2}:\\d{2}:\\d{2})\\] \\[([^/]+)/(\\w+)\\]: (.*)$");
        // Isolate the achievement name.       [Keep everything in brackets w/o brackets]
        Pattern achievementPattern = Pattern.compile("\\[(?<achievementTitle>.*?)\\]$");


        try(Scanner reader = new Scanner(file);) {
            boolean afk = false;
            boolean hasStartingTime = false;
            String startingTime = "none";
            String startingAFKTime = "none";

            while(reader.hasNextLine()) {
                String line = reader.nextLine();
                Matcher m = linePattern.matcher(line);

                // There are some lines that don't follow the typical format.
                // These typically happen at boot, but they should be skipped.
                if (!m.matches())
                    continue;

                // Isolate
                LocalTime time = LocalTime.parse(m.group(1));
                String thread = m.group(2);
                String level = m.group(3);
                String message = m.group(4);


                // Message Parsing
                if (hasStartingTime == false) {
                    startingTime = time.toString();
                    hasStartingTime = true;
                }

                // Warns and errors carry no useful info
                if (!level.equals("INFO"))
                    continue;

                // Often at boot, ignore. Also can hold 10k+ character lines.
                if (message.contains("Reloading ResourceManager:"))
                    continue;

                // This message ONLY EVER appears at the end of a log.
                if (message.contains("Stopping!")) {
                    Duration playtime =
                                Duration.between(LocalTime.parse(startingTime), time);

                        sessionTime = (int) playtime.toSeconds();
                }




                // Both threads have achievements.
                if (thread.equals("Server thread")) {
                    if (message.contains("has just earned the achievement")) {
                        //System.out.println("Found Achievement");
                        Matcher achievementMatcher = achievementPattern.matcher(message);

                        if (achievementMatcher.find()) {
                            achievements.add(achievementMatcher.group("achievementTitle"));
                        } else {
                            System.out.println("Achievement line didn't match pattern: " + message);
                        }
                        continue;
                    }
                }
                // the only thing i want from the client thread is the AFK time.
                else if (thread.equals("Client thread")) {
                    if (!afk && message.contains("is now AFK")) {
                        afk = true;
                        startingAFKTime = time.toString();
                        continue;
                    }

                    if (afk && message.contains("is no longer AFK")) {
                        afk = false;

                        // A very useful utility.
                        Duration AFKTime =
                                Duration.between(LocalTime.parse(startingAFKTime), time);

                        idleTime += (int) AFKTime.toSeconds();
                        startingAFKTime = "none";
                        continue;
                    }
                }

            }


            reader.close();
            return true;
        } catch (FileNotFoundException e) {
            System.err.println("Error: The file was not found.");
            e.printStackTrace();
            return false;
        }

    }

    /**
    * Pack the information into a DayDataBasic object.
    *
    * @return A {@link DayDataBasic} object that houses the information.
    */
    public DayDataBasic packData()
    {
        String filename = file.getName();
        String[] parts = filename.split("-");
        Date day = new Date(Short.parseShort(parts[0]),
                            Byte.parseByte(parts[1]),
                            Byte.parseByte(parts[2]));

        return new DayDataBasic(day, achievements, sessionTime, idleTime);
    }

}
