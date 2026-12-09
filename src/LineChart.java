import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

public class LineChart extends JPanel
{
    private DataManager theData;
    private ArrayList<Double> highValues;
    private ArrayList<Double> middleValues;
    private ArrayList<Double> lowValues;

    /**
    * Create new LineChart
    *
    * @param theData The manager to pull from.
    */
    public LineChart(DataManager theData)
    {
        this.theData = theData;
        highValues = new ArrayList<>();
        middleValues = new ArrayList<>();
        lowValues = new ArrayList<>();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (theData.getPesimisticPredictedValues() == null) {
            return;
        }
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int padding = 40;
        int width = getWidth() - 2 * padding;
        int height = getHeight() - 2 * padding;

        highValues.clear();
        middleValues.clear();
        lowValues.clear();

        highValues.add(0.0);
        middleValues.add(0.0);
        lowValues.add(0.0);


        for (double val : theData.getPesimisticPredictedValues()) {
            highValues.add(val);
        }
        for (double val : theData.getExpectedPredictedValues()) {
            middleValues.add(val);
        }
        for (double val : theData.getOptimisticPredictedValues()) {
            lowValues.add(val);
        }

        double largestValue = Collections.max(highValues);

        // Draw X and Y axes
        g2.drawLine(padding, getHeight() - padding, padding + width, getHeight() - padding);
        g2.drawLine(padding, padding, padding, getHeight() - padding);

        // Plot data points and connecting lines
        g2.setColor(Color.BLUE);
        doodle(g2, lowValues, largestValue);

        g2.setColor(Color.GREEN);
        doodle(g2, middleValues, largestValue);

        g2.setColor(Color.RED);
        doodle(g2, highValues, largestValue);

    }

    private void doodle(Graphics2D g2, ArrayList<Double> values, double largestValue)
    {
        int padding = 40;
        int width = getWidth() - 2 * padding;
        int height = getHeight() - 2 * padding;

        int xStep = width / (values.size() - 1);
        for (int i = 0; i < values.size() - 1; i++) {
            int x1 = padding + i * xStep;
            int y1 = (int) Math.round(getHeight() - padding - (values.get(i) * height / largestValue));
            int x2 = padding + (i + 1) * xStep;
            int y2 = (int) Math.round(getHeight() - padding - (values.get(i + 1) * height / largestValue));

            g2.drawLine(x1, y1, x2, y2);
            g2.fillOval(x1 - 4, y1 - 4, 8, 8);
        }
    }





}
