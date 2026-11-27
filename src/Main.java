import java.awt.event.*;
import javax.swing.*;
import java.awt.*;

class Main
{
    public static void main(String args[])
    {
        JFrame frame = new JFrame("GT:New Horizons Temporal Calculator");
        frame.setSize(1080, 720);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);


        JTabbedPane tabPane = new JTabbedPane();

        JPanel page1 = new JPanel();
        page1.add(new JLabel("This is Tab 1"));

        // Create the second tab (page2) and add a JLabel to it
        JPanel page2 = new JPanel();
        page2.add(new JLabel("This is Tab 2"));

        // Create the third tab (page3) and add a JLabel to it
        JPanel page3 = new JPanel();
        page3.add(new JLabel("This is Tab 3"));

        // Add the three tabs to the JTabbedPane
        tabPane.addTab("Import", null, page1, "Import Minecraft's Logs");
        tabPane.addTab("Analysis", null, page2, "Basic Analysis");
        tabPane.addTab("BS", null, page3, "Extra");

        // Add the JTabbedPane to the JFrame's content
        frame.add(tabPane);

        frame.setVisible(true);
    }

}
