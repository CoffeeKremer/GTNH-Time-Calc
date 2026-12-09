import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Collections;
import java.util.Comparator;

/**
* Manages all data
*
*/
class DataManager
{
    private ArrayList<DayDataBasic> data;
    private ArrayList<Point2D> pessimistPoints;
    private ArrayList<Point2D> expectedPoints;
    private ArrayList<Point2D> optimistPoints;

    private boolean[] tierUnlocked;
    private double[] tierUnlockedAtHour;

    private double[] expectedPredictedValues;
    private double[] optimisticPredictedValues;
    private double[] pesimisticPredictedValues;

    public double optimistPlayDaysRemaining = 0.0;
    public double playDaysRemaining = 0.0;
    public double pessimistPlayDaysRemaining = 0.0;
    public double playtimeHours = 0;

    /**
    * Create a new DataManager object.
    *
    */
    public DataManager()
    {
        data = new ArrayList<>();
        pessimistPoints = new ArrayList<>();
        expectedPoints = new ArrayList<>();
        optimistPoints = new ArrayList<>();

        tierUnlocked = new boolean[14];
        tierUnlockedAtHour = new double[14];
    }


    /**
    * Add new data from an array of data to the data list of the class.
    *
    * Method will consolidate data (O(n^2) operation).
    *
    * @param newData An array of data to add.
    */
    public void appendData(DayDataBasic[] newData)
    {
        for (DayDataBasic dataToAdd : newData) {
            data.add(dataToAdd);
        }

        consolidateData();
    }

    /**
    * This method will consolidate data based on data.
    *
    * Is O(n^2), use conservatively.
    */
    private void consolidateData()
    {
        for (int i = 0; i < data.size(); i++) {
            DayDataBasic primaryObject = data.get(i);
            Date currentDate = primaryObject.getDate();

            // Walk backwards so removal doesn't fuck up.
            for (int j = data.size() - 1; j > i; j--) {
                DayDataBasic otherObject = data.get(j);

                if (otherObject.getDate().equals(currentDate)) {
                    primaryObject.appendData(otherObject);
                    data.remove(j);
                }
            }
        }
    }

    /**
    * The method will sort the data by date.
    */
    public void sortData()
    {
        data.sort(Comparator.comparing(DayDataBasic::getDate));
    }


    /**
    * Get all the data.
    *
    * @return An ArrayList of DayDataBasic.
    */
    public ArrayList<DayDataBasic> getData()
    {
        return data;
    }

    public void setData(ArrayList<DayDataBasic> newData) {
        data = newData;
    }

    /**
    * This method will replace old DayDataBasic with DayData at the supplied index.
    * It can also be used to overwrite existing data.
    *
    * @param index The index to replace.
    * @param newData The new data to place at the supplied index.
    */
    public void overwriteDataAtIndex(int index, DayData newData)
    {
        data.set(index, newData);
    }

    /**
    * Get the boolean array of tiers unlock/locked
    *
    * @return An array of bools.
    */
    public boolean[] getTierUnlocks()
    {
        return tierUnlocked;
    }

    /**
    * Get the double array of when tiers will be unlocked
    *
    * @return An array of doubles.
    */
    public double[] getTierHours()
    {
        return tierUnlockedAtHour;
    }

    /**
    * Get the expected predicted values.
    * Values also contain known time.
    *
    * @return A double array.
    */
    public double[] getExpectedPredictedValues() {
        return expectedPredictedValues;
    }

    /**
    * Get the optimistic predicted values.
    * Values also contain known time.
    *
    * @return A double array.
    */
    public double[] getOptimisticPredictedValues() {
        return optimisticPredictedValues;
    }

    /**
    * Get the pessimistic predicted values.
    * Values also contain known time.
    *
    * @return A double array.
    */
    public double[] getPesimisticPredictedValues() {
        return pesimisticPredictedValues;
    }

    /**
    * Preform the analysis.
    *
    * @param estimatedHours How many hours is the pack expected to take.
    * @param tierScale Ratio of how much longer each tier takes.
    * @param user_questsComplete (Unused) How many quest the user reports that have been completed.
    * @param questMax (Unused) How many quests are shown in the questbook.
    * @return A boolean if the operation was successful.
    */
    public boolean preformAnalysis(int estimatedHours, double tierScale, int user_questsComplete, int questMax)
    {
        // Data needs to be freshly sorted!
        sortData();

        //14, steam + 13.
        // Between tiers.
        double[] hoursBetween = new double[13];
        double[] hoursBetweenOptimist = new double[13];
        double[] hoursBetweenPessimist = new double[13];

        double optimistTierScale = tierScale - 0.05;
        double pessimistTierScale = tierScale + 0.1;

        tierUnlocked = new boolean[14];
        tierUnlockedAtHour = new double[14];

        if (optimistTierScale < 1.1) {
            optimistTierScale = 1.1;
        }
        if (pessimistTierScale > 2.0) {
            pessimistTierScale = 2.0;
        }

        double hourCount = 0.0;
        double hoursIntoTeir = 0.0;
        double averageHoursPerPlayDay = 0.0;

        // Some days may be short and would drag the average down.
        int useableDaysForAverageHours = data.size();
        double usableHoursForAverage = 0.0;

        int tierIndex = 0;
        int loggedQuestsComplete = 0;
        boolean useUserReportedQuests = true;

        if (user_questsComplete < 50) {
            useUserReportedQuests = false;
        }

        // Collect hourage and progression.
        for (DayDataBasic day : data) {
            hourCount += ((double) day.getPlayTime() / 3600.0);
            // Short Playsessions (less than 10 minutes) bring down the average.
            if ((double) day.getPlayTime() / 600 < 1) {
                useableDaysForAverageHours--;
            }
            else {
                usableHoursForAverage += ((double) day.getPlayTime() / 3600.0);
            }

            // Find tiers
            if (day instanceof DayData dayNotes) {
                loggedQuestsComplete += dayNotes.getQuests().size();
                for (String quest : dayNotes.getQuests()) {
                    if (quest.toLowerCase().contains("welcome to tier")) {
                        if (tierIndex < tierUnlocked.length) {
                            tierUnlocked[tierIndex] = true;
                            tierUnlockedAtHour[tierIndex] = hourCount;
                            tierIndex++;
                        }
                    }
                }
            }
        }

        if (useableDaysForAverageHours < 7) {
            return false;
        }

        // The player must have Steam and LV unlocked for the caluclation.
            if (tierUnlocked[0] == false || tierUnlocked[1] == false) {
                return false;
            }

        // Clock distance between tiers.
        tierIndex = 0;
        while (tierUnlocked[tierIndex] == true && tierIndex != tierUnlocked.length) {
            // Prefore check for Steam unlock above.
            if (tierIndex == 0) {
                tierIndex++;
                continue;
            }

            // Steam/LV index 0, LV/MV index 1, etc.
            // Guard against same day or too short tier progression
            if (tierUnlockedAtHour[tierIndex] - tierUnlockedAtHour[tierIndex-1] <= 3.0) {
                hoursBetween[tierIndex-1] = 6.0;
                hoursBetweenOptimist[tierIndex-1] = 5.0;
                hoursBetweenPessimist[tierIndex-1] = 7.0;
            }
            else {
                hoursBetween[tierIndex-1] = tierUnlockedAtHour[tierIndex] - tierUnlockedAtHour[tierIndex-1];
                hoursBetweenOptimist[tierIndex-1] = tierUnlockedAtHour[tierIndex] - tierUnlockedAtHour[tierIndex-1];
                hoursBetweenPessimist[tierIndex-1] = tierUnlockedAtHour[tierIndex] - tierUnlockedAtHour[tierIndex-1];
            }

            tierIndex++;
        }

        // Set back for more hourage.
        tierIndex--;
        int currentTier = tierIndex;
        hoursIntoTeir = hourCount - tierUnlockedAtHour[currentTier];



        // // Quests can be used to get an average or to use as a check.
        // double questsPerHour;
        // double questBasedHoursLeft;
        //
        // if (useUserReportedQuests) {
        //     questsPerHour = user_questsComplete / hourCount;
        //     questBasedHoursLeft = (questMax - user_questsComplete ) / questsPerHour;
        // }
        // else {
        //     questsPerHour = loggedQuestsComplete / hourCount;
        //     questBasedHoursLeft = (questMax - loggedQuestsComplete ) / questsPerHour;
        // }

        // Predict remaining tiers.
        while (tierIndex < hoursBetween.length) {
            hoursBetween[tierIndex] = hoursBetween[tierIndex-1] * tierScale;
            hoursBetweenOptimist[tierIndex] = hoursBetweenOptimist[tierIndex-1] * optimistTierScale;
            hoursBetweenPessimist[tierIndex] = hoursBetweenPessimist[tierIndex-1] * pessimistTierScale;
            tierIndex++;

        }

        averageHoursPerPlayDay = usableHoursForAverage / useableDaysForAverageHours;
        double optimistHours = 0.0;
        double expectedHours = 0.0;
        double pessimistHours = 0.0;


        // Summate hours remaining.
        for (int i = currentTier; i < hoursBetween.length; i++) {
            if (i == currentTier) {
                optimistHours += Math.max(hoursBetweenOptimist[i] - hoursIntoTeir, 5.0);
                expectedHours += Math.max(hoursBetween[i] - hoursIntoTeir, 6.0);
                pessimistHours += Math.max(hoursBetweenPessimist[i] - hoursIntoTeir, 7.0);
            }
            else {
                optimistHours += hoursBetweenOptimist[i];
                expectedHours += hoursBetween[i];
                pessimistHours += hoursBetweenPessimist[i];
            }
        }



        expectedPredictedValues = new double[14];
        optimisticPredictedValues = new double[14];
        pesimisticPredictedValues = new double[14];

        // Collect hour timestamps for use.
        for (int i = 0; i < tierUnlocked.length; i++) {
            if (tierUnlocked[i]) {
                expectedPredictedValues[i] = tierUnlockedAtHour[i];
                optimisticPredictedValues[i] = tierUnlockedAtHour[i];
                pesimisticPredictedValues[i] = tierUnlockedAtHour[i];
            }
            else {
                expectedPredictedValues[i] = expectedPredictedValues[i-1] + hoursBetween[i-1];
                optimisticPredictedValues[i] = optimisticPredictedValues[i-1] + hoursBetweenOptimist[i-1];
                pesimisticPredictedValues[i] = pesimisticPredictedValues[i-1] + hoursBetweenPessimist[i-1];
            }
        }

        // Calculate how much the expected hours should fit into the equation,
        // and how much those hours should effect the result.
        double progressWeight = (currentTier-1)/13.0;

        double opDataPredictedTotal = hourCount + optimistHours;
        double exDataPredictedTotal = hourCount + expectedHours;
        double peDataPredictedTotal = hourCount + pessimistHours;

        double opBlendTotal = progressWeight * opDataPredictedTotal + (1-progressWeight) * estimatedHours;
        double exBlendTotal = progressWeight * exDataPredictedTotal + (1-progressWeight) * estimatedHours;
        double peBlendTotal = progressWeight * peDataPredictedTotal + (1-progressWeight) * estimatedHours;

        double opHoursRemain = Math.max(opBlendTotal - hourCount, hoursBetweenOptimist[currentTier-1] * 0.1);
        double exHoursRemain = Math.max(exBlendTotal - hourCount, hoursBetween[currentTier-1] * 0.1);
        double peHoursRemain = Math.max(peBlendTotal - hourCount, hoursBetweenPessimist[currentTier-1] *0.1);

        optimistPlayDaysRemaining = opHoursRemain/averageHoursPerPlayDay;
        playDaysRemaining = exHoursRemain/averageHoursPerPlayDay;
        pessimistPlayDaysRemaining = peHoursRemain/averageHoursPerPlayDay;

        playtimeHours = hourCount;

        return true;
    }
}
