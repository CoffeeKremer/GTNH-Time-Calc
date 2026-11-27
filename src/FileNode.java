import javax.swing.tree.DefaultMutableTreeNode;
import java.io.File;
import java.util.Arrays;
import java.util.Comparator;

public class FileNode extends DefaultMutableTreeNode
{
    private boolean loaded;


    public FileNode(File file)
    {
    	loaded = false;
        super(file);
    }

    public File getFile() {
        return (File) getUserObject();
    }

    @Override
    public boolean isLeaf() {
        File f = getFile();
        return !f.isDirectory();
    }

    @Override
    public boolean getAllowsChildren() {
        return getFile().isDirectory();
    }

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

    @Override
    public String toString() {
        File f = getFile();
        String name = f.getName();
        return name.isEmpty() ? f.getPath() : name; // drive roots have empty getName()
    }
}
