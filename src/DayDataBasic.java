import java.util.ArrayList;

class DayDataBasic
{
    private ArrayList<String> awardedAchievements;

    /**
    * Time played in seconds.
    */
    private int playtime;
    private int AFKTime;

    private short year;
    private byte month;
    private byte day;

    public DayDataBasic(ArrayList<String> achievements, int time)
    {
        awardedAchievements = achievements;
        playtime = time;
        AFKTime = 0;
    }

    public DayDataBasic(ArrayList<String> achievements, int time, int AFKTime)
    {
        awardedAchievements = achievements;
        playtime = time;
        this.AFKTime = AFKTime;
    }

    public void appendData()
    {

    }

}
