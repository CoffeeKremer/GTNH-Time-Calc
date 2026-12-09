import javax.swing.tree.DefaultMutableTreeNode;
import java.io.File;
import java.util.Arrays;
import java.util.Comparator;

public class FileNode extends DefaultMutableTreeNode
{
    private boolean loaded;

    /**
    * Create new file node
    * @param file The file to repesent.
    */
    public FileNode(File file)
    {
    	super(file);
    	loaded = false;
    }

    /**
    * Get the repesented file.
    * @return A file.
    */
    public File getFile() {
        return (File) getUserObject();
    }

    /**
    * Return if the repesented file is a file (leaf)
    *
    * @return A boolean.
    */
    @Override
    public boolean isLeaf() {
        File f = getFile();
        return !f.isDirectory();
    }


    /**
    * Checks if the file is actully a directory.
    *
    * @return A bool that describes if teh file is a dir.
    */
    @Override
    public boolean getAllowsChildren() {
        return getFile().isDirectory();
    }

    /**
    * Load all chilern of a node.
    *
    *
    *
    */
    public void loadChildren() {
        if (loaded) return;
        loaded = true;
        removeAllChildren();

        File[] files = getFile().listFiles();
        if (files == null) return;

        // Sort in directory first, then files.
        Arrays.sort(files, Comparator
            .comparing(File::isFile)
            .thenComparing(File::getName, String.CASE_INSENSITIVE_ORDER));

        for (File f : files) {
            FileNode child = new FileNode(f);
            add(child);
            if (f.isDirectory()) {
                // add a dummy child so the expand arrow shows up
                child.add(new DefaultMutableTreeNode("Not Loaded!"));
            }
        }
    }

    /**
    * Converts the file to a string.
    * @return The path to the file.
    */
    @Override
    public String toString() {
        File f = getFile();
        String name = f.getName();
        return name.isEmpty() ? f.getPath() : name; // drive roots have empty getName()
    }
}
