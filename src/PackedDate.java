/**
* A repesentation of a date as one packed interger (32-bits).
*
* Access the indivitual components through the correct methods.
* The hard but smart way to store data.
*
* NOTE: Just a fun experiment as of now. Do not use.
*
*/
class PackedDate
{
    private int date;

    /**
    * Create a new date object.
    *
    * @param year The year as a yyyy (e.g. 2026)
    * @param month The month as mm (e.g. 12 for December, or 1 for January. Range: [1,12])
    * @param day The day as dd (e.g. 25 for the 25th. Range [1,31])
    */
    public PackedDate(short year, byte month, byte day)
    {
        date = 0;
        setDay(day);
        setMonth(month);
        setYear(year);
    }

    /**
    * Set the specific day.
    * Does Binops internally.
    *
    * @param day The new day to set. Range: [1,31].
    */
    public void setDay(byte day) {
        // Clear the day slots, then binop OR the day in.
        date = (date & 0xFFFFFF00) | (int) day;
    }

    /**
    * Set the specific month.
    * Does Binops internally.
    *
    * @param month The new month to set. Range: [1,12].
    */
    public void setMonth(byte month) {
        // Clear the month slots, shift the month to bits 9-16, then binop OR.
        date = (date & 0xFFFF00FF) | ((int) month << 8);
    }

    /**
    * Set the specific year.
    * Does Binops internally.
    *
    * @param year The new year to set.
    */
    public void setYear(short year) {
        // Clear the year slots, shift the year to bits 17-32, then binop OR.
        date = (date & 0x0000FFFF) | ((int) year << 16);
    }
}
