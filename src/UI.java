import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import javax.swing.JTabbedPane;
import javax.swing.BoxLayout;
import javax.swing.JTree;
import javax.swing.JProgressBar;
import com.jgoodies.forms.layout.FormLayout;
import com.jgoodies.forms.layout.ColumnSpec;
import com.jgoodies.forms.layout.RowSpec;
import com.jgoodies.forms.layout.FormSpecs;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import java.io.File;
import javax.swing.SwingConstants;

public class UI extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					UI frame = new UI();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public UI() {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 800, 600);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(new BoxLayout(contentPane, BoxLayout.X_AXIS));
		
		JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
		contentPane.add(tabbedPane);
		
		JPanel importPage = new JPanel();
		importPage.setToolTipText("Import Minecraft Logs");
		tabbedPane.addTab("Import Minecraft Logs", null, importPage, "Import logs (text files) Minecraft generates at runtime.");
		importPage.setLayout(new FormLayout(new ColumnSpec[] {
				ColumnSpec.decode("center:max(170dlu;default)"),
				FormSpecs.RELATED_GAP_COLSPEC,
				ColumnSpec.decode("max(113dlu;default):grow"),},
			new RowSpec[] {
				FormSpecs.DEFAULT_ROWSPEC,
				FormSpecs.RELATED_GAP_ROWSPEC,
				RowSpec.decode("max(30dlu;default):grow"),
				FormSpecs.DEFAULT_ROWSPEC,
				FormSpecs.RELATED_GAP_ROWSPEC,
				FormSpecs.DEFAULT_ROWSPEC,
				FormSpecs.RELATED_GAP_ROWSPEC,
				FormSpecs.DEFAULT_ROWSPEC,}));
		
		
		File[] FSRoots = File.listRoots();
		DefaultMutableTreeNode originRoot = new DefaultMutableTreeNode("Computuh");
		// Primarily for windows, since the drives can act as roots
		if (FSRoots != null) {
			for(File drive : FSRoots) {
				originRoot.add(new FileNode(drive));
			}
		}
		else {
			originRoot.add(new FileNode(new File("/")));
		}
		
		
		DefaultTreeModel model = new DefaultTreeModel(originRoot);
		JTree fileTree = new JTree(model);
		fileTree.setShowsRootHandles(true);
		fileTree.setRootVisible(true);
		fileTree.setCellRenderer(new DefaultTreeCellRenderer());
		fileTree.addTreeWillExpandListener(new javax.swing.event.TreeWillExpandListener() {
            public void treeWillExpand(javax.swing.event.TreeExpansionEvent event) {
                TreePath path = event.getPath();
                Object node = path.getLastPathComponent();
                if (node instanceof FileNode) {
                    ((FileNode) node).loadChildren();
                }
                
            }
            public void treeWillCollapse(javax.swing.event.TreeExpansionEvent event) {}
        });
		
		JLabel lblNewLabel = new JLabel("Only select files or directories with unzipped logs, import .txt files ONLY!");
		importPage.add(lblNewLabel, "1, 1, 3, 1");
		
		JScrollPane fileExplorePane = new JScrollPane(fileTree);
		importPage.add(fileExplorePane, "1, 3, fill, fill");
		
		JTextArea pathList = new JTextArea();
		JScrollPane pathNamesPane = new JScrollPane(pathList);
		importPage.add(pathNamesPane, "3, 3, fill, fill");
		
		JButton selectItemButton = new JButton("Add Selected Item");
		importPage.add(selectItemButton, "1, 4, fill, fill");
		
		
		// Specific Button behaviors
		selectItemButton.addActionListener(e -> {
            DefaultMutableTreeNode selectedNode = 
                (DefaultMutableTreeNode) fileTree.getLastSelectedPathComponent();

            if (selectedNode != null) {
                Object selectedItem = selectedNode.getUserObject();
                pathList.append(selectedItem.toString() + '\n');
            } 
        });
		
		JLabel selectedFiles = new JLabel("Selected Files & Directories");
		selectedFiles.setHorizontalAlignment(SwingConstants.CENTER);
		importPage.add(selectedFiles, "3, 4, fill, fill");
		
		JButton OS_FSButton = new JButton("Import w/ OS File System UI");
		importPage.add(OS_FSButton, "1, 6, fill, fill");
		
		OS_FSButton.addActionListener(_ -> {
			JFileChooser chooser = new JFileChooser();
	        chooser.setDialogTitle("Select File or Directory");
	        
	        // Options: FILES_ONLY, DIRECTORIES_ONLY, or FILES_AND_DIRECTORIES
	        chooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);

	        int result = chooser.showOpenDialog(null);
	        if (result == JFileChooser.APPROVE_OPTION) {
	            File selected = chooser.getSelectedFile();
	            pathList.append(selected.toString() + '\n');
	        }
		});
		
		JButton doneImport = new JButton("Finish & Import");
		importPage.add(doneImport, "3, 6, fill, fill");
		
		JProgressBar progressBar = new JProgressBar();
		importPage.add(progressBar, "1, 8, 3, 1, fill, fill");
		
		JPanel editPage = new JPanel();
		tabbedPane.addTab("Edit Data", null, editPage, "Edit the data the relates to the dates played.");
		editPage.setLayout(new FormLayout(new ColumnSpec[] {
				ColumnSpec.decode("max(211dlu;default)"),
				FormSpecs.RELATED_GAP_COLSPEC,
				ColumnSpec.decode("max(30dlu;default):grow"),},
			new RowSpec[] {
				RowSpec.decode("max(152dlu;default)"),
				FormSpecs.RELATED_GAP_ROWSPEC,
				RowSpec.decode("fill:max(30dlu;default):grow"),}));
		
		JPanel analysisPane = new JPanel();
		analysisPane.setToolTipText("Analysis");
		tabbedPane.addTab("Analysis", null, analysisPane, "Analysis");
		
		JPanel extra = new JPanel();
		tabbedPane.addTab("Extra", null, extra, "Extra Stuff");
		
		
	}

}
