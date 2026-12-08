import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Collections;
import java.util.Comparator;

class DataManager
{
    private ArrayList<DayDataBasic> data;
    private ArrayList<Point2D> pesimistRange;
    private ArrayList<Point2D> medianRange;
    private ArrayList<Point2D> optimistRange;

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
}
