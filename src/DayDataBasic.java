import java.util.ArrayList;

/**
* Repesentation of a Minecraft generated log.
* For a basic session with no user-definded attrubtes.
*
* DayData inherites from this base class.
*/
class DayDataBasic
{
    private ArrayList<String> awardedAchievements;
    private Date logDate;

    /**
    * Time played in seconds.
    */
    private int playtime;

    /**
    * Time spent idle, in seconds.
    */
    private int AFKTime;


    /**
    * Construct a new abstract repesentation of Minecraft's logs.
    *
    * @param day The Date this log was generated for. Sourced from the filename.
    * @param achievements A list of achievements granted during the session.
    * @param time Total time played, in seconds.
    */
    public DayDataBasic(Date day, ArrayList<String> achievements, int time)
    {
        logDate = day;
        awardedAchievements = achievements;
        playtime = time;
        AFKTime = 0;
    }

    /**
    * Construct a new abstract repesentation of Minecraft's logs.
    *
    * @param day The Date this log was generated for. Sourced from the filename.
    * @param achievements A list of achievements granted during the session.
    * @param time Total time played, in seconds.
    * @param AFKTime Time spent idle, in seconds.
    */
    public DayDataBasic(Date day, ArrayList<String> achievements, int time, int AFKTime)
    {
        logDate = day;
        awardedAchievements = achievements;
        playtime = time;
        this.AFKTime = AFKTime;
    }


    /**
    * Append the data of another session that was played in the same day.
    *
    * @param newData A DayDataBasic object with data to append.
    */
    public void appendData(DayDataBasic newData)
    {
        awardedAchievements.addAll(newData.getAwardedAchievements());
        playtime += newData.getPlayTime();
        AFKTime += newData.getAFKTime();
    }

    public boolean equalDates(DayDataBasic otherObject) {
        Date dateOfOther = otherObject.getDate();
        if (logDate.equals(dateOfOther)) return true;
        else return false;
    }

    /**
    * Access the awardedAchievements list.
    *
    * @return A list with all awarded achievements.
    */
    public ArrayList<String> getAwardedAchievements()
    {
        return awardedAchievements;
    }

    /**
    * Access the playtime field.
    *
    * @return The session playtime in seconds.
    */
    public int getPlayTime()
    {
        return playtime;
    }

    /**
    * Access the AFKTime field.
    *
    * @return The session AFK time.
    */
    public int getAFKTime()
    {
        return AFKTime;
    }

    /**
    * Get the session date.
    *
    * @return The date of the session.
    */
    public Date getDate()
    {
        return logDate;
    }

    /**
    * Get the date as a string.
    *
    * This is really a wrapper for Date getDateAsString.
    *
    * @return A string Date.
    */
    @Override
    public String toString() {
        return getDate().getDateAsString();
    }

    /**
    * Get the object as a string of data.
    *@return A String
    */
    public String toDataString() {
        // Structure, sperated by plus
        //Type (BASIC/FULL)
        //Date
        //Playtime
        //AFKTime
        //Achievements (sperated with *)

        StringBuilder builder = new StringBuilder();
        builder.append("BASIC+");
        builder.append(logDate.getDateAsString() + "+");
        builder.append(playtime + "+");
        builder.append(AFKTime+"+");
        // Use star to denote list.
        for (String achievement : awardedAchievements) {
            builder.append(achievement + "*");
        }
        builder.append('\n');

        return builder.toString();
    }
}
