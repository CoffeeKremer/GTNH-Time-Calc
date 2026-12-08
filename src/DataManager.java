import java.util.ArrayList;
import java.util.Iterator;


class DataManager
{
    private ArrayList<DayDataBasic> data;


    /**
    * Create a new DataManager object.
    *
    */
    public DataManager()
    {
        data = new ArrayList<>();
    }


    /**
    * Add new data from an array of data to the data list of the class.
    *
    * Method will also organize and sort the data.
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
        Iterator<DayDataBasic> outerIter = data.iterator();
        while (outerIter.hasNext()) {
            // Get the primary object.
            DayDataBasic primaryObject = outerIter.next();
            Date currentDate = primaryObject.getDate();

            // Get the other object to compare to.
            Iterator<DayDataBasic> innerIter = data.iterator();
            while (innerIter.hasNext()) {
                DayDataBasic otherObject = innerIter.next();

                if (primaryObject == otherObject) {
                    continue;
                }

                if (otherObject.getDate().equals(currentDate)) {
                    primaryObject.appendData(otherObject);
                    innerIter.remove();
                }
            }
        }
    }

}
