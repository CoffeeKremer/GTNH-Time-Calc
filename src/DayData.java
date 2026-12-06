import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;

/**
* A More in-depth repesentation of a day.
*
* Best used on days the user has taken notes on or have used
* descriptors to decribe the progress of the day.
*
* All data is expected to be created as DayDataBasic,
* then converted up to DayData
*/
class DayData extends DayDataBasic
{
    /**
    * One word descriptors to describe the day.
    */
    private Set<String> attributes;

    private ArrayList<String> notes;
    private ArrayList<String> quests;


    /**
    * Convert DayDataBasic to a more descriptive varient.
    *
    * Best used for days that the user has taken notes of.
    *
    * @param data A {@link DayDataBasic} object to convert.
    */
    public DayData(DayDataBasic data)
    {
        super(data.getDate(), data.getAwardedAchievements(),
            data.getPlayTime(), data.getAFKTime());

        attributes = new HashSet<String>();
        notes = new ArrayList<>();
        quests = new ArrayList<>();
    }

    /**
    * Add an attribute to the set of attributes.
    *
    * @param attribute An attribute to describe the session.
    */
    public void addAttribute(String attribute)
    {
        attributes.add(attribute);
    }

    /**
    * Add many attributes.
    *
    * @param attributeList An ArrayList of attributes.
    */
    public void addAttribute(ArrayList<String> attributeList)
    {
        attributes.addAll(attributeList);
    }

    /**
    * Add a user-created note.
    *
    * @param note An attribute to describe the session.
    */
    public void addNote(String note)
    {
        notes.add(note);
    }

    /**
    * Add a quest that was completed.
    *
    * @param questName A quest that was completed during the session.
    */
    public void addCompletedQuest(String questName)
    {
        quests.add(questName);
    }

    /**
    * Add many completed quests.
    *
    * @param questList An ArrayList of completed quests.
    */
    public void addCompletedQuest(ArrayList<String> questList)
    {
        quests.addAll(questList);
    }

    /**
    * Get the set of all attributes.
    *
    * @return A Set of all the attributes.
    */
    public Set<String> getAttributes() {
        return attributes;
    }

    /**
    * Get all user notes.
    *
    * @return An ArrayList of the notes the user made.
    */
    public ArrayList<String> getNotes() {
        return notes;
    }

    /**
    * Get all the quests that were completed during the session.
    *
    * @return An ArrayList of completed quests.
    */
    public ArrayList<String> getQuests() {
        return quests;
    }


}
