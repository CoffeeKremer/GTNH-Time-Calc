/**
* A code repesentation of a date.
* Years are shorts, or 16-bits (word), and are expected to be any positive value.
* Months are expected to be in the range of [1,12].
* Days are expected to be in range of [1,31]
*/
class Date implements Comparable<Date>
{
    private short year;
    private byte month;
    private byte day;

    /**
    * Create a new date object.
    *
    *@param year The year, such as 2026, 2015.
    *@param month The month in the range of 1-12, 1 for January and 12 for December.
    *@param day The day. Use in range of [1,31]
    */
    public Date(short year, byte month, byte day)
    {
        this.year = year;
        this.month = month;
        this.day = day;
    }

    public boolean equals(Date otherObject) {
        if (otherObject.getYear() == year &&
            otherObject.getMonth() == month &&
            otherObject.getDayNum() == day)
        {
            return true;
        }
        else {
            return false;
        }

    }

    /**
    * Allow comparison to another date object.
    *
    * @param other A date to compare to.
    */
    @Override
    public int compareTo(Date other)
    {
        int cmp = Short.compare(year, other.getYear());
        if (cmp != 0) return cmp;

        cmp = Byte.compare(month, other.getMonth());
        if (cmp != 0) return cmp;

        return Byte.compare(day, other.getDayNum());
    }

    /**
    * Change the day.
    * @param newDay The day to change.
    */
    public void setDay(byte newDay)
    {
        day = newDay;
    }

    /**
    * Change the month.
    * @param newmonth The month to change.
    */
    public void setMonth(byte newMonth)
    {
        month = newMonth;
    }

    /**
    * Change the year.
    * @param newyear The year to change.
    */
    public void setYear(short newYear)
    {
        year = newYear;
    }

    /**
    * Get the day as a number.
    * @return A number repesenting the numerical day.
    */
    public byte getDayNum()
    {
        return day;
    }

    /**
    *Get the month as a number.
    *
    * @return A number repesenting the month.
    */
    public byte getMonth()
    {
        return month;
    }

    /**
    * Get the year.
    *
    * @return The year.
    */
    public short getYear()
    {
        return year;
    }

    /**
    * Get the date as a string.
    * IMPORTANT: Date is returned as dd/mm/yyyy
    *
    * @return The string of the date as "dd/mm/yyyy"
    */
    public String getDateAsString()
    {
        return String.format("%d/%d/%d", day, month, year);
    }

    /**
    * Get the month as a string.
    * Returns "Error" for a bad month value.
    *
    * @return A string with the month name.
    */
    public String getMonthName()
    {
        switch (month) {
            case 1:
                return new String("January");
            case 2:
                return new String("February");
            case 3:
                return new String("March");
            case 4:
                return new String("April");
            case 5:
                return new String("May");
            case 6:
                return new String("June");
            case 7:
                return new String("July");
            case 8:
                return new String("August");
            case 9:
                return new String("September");
            case 10:
                return new String("October");
            case 11:
                return new String("November");
            case 12:
                return new String("December");
            default:
                return new String("Error");
        }
    }

    /**
    * Load Date from string
    *
    * @param dateString A String with the date.
    */
    public void parseDateFromString(String dateString) {
        String[] splitDate = dateString.split("/");
        day = Byte.parseByte(splitDate[0]);
        month = Byte.parseByte(splitDate[1]);
        year = Short.parseShort(splitDate[2]);
    }
}
