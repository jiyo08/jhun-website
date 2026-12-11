package scholarmatch.ui;

import scholarmatch.model.Applicant;
import scholarmatch.service.ScholarMatchService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Swing presentation layer. All data-structure operations are delegated to the service. */
public final class ScholarMatchFrame extends JFrame {
    private static final Color NAVY=new Color(23,42,69), BLUE=new Color(43,103,176), BG=new Color(244,247,251), INK=new Color(38,51,68), MUTED=new Color(105,119,137);
    private final ScholarMatchService service=new ScholarMatchService();
    private final JTextField idField=new JTextField(), nameField=new JTextField(), schoolField=new JTextField(), ratingField=new JTextField(), incomeField=new JTextField();
    private final JComboBox<String> yearBox=new JComboBox<>(new String[]{"1st Year","2nd Year","3rd Year","4th Year","5th Year","Graduate"});
    private final DefaultTableModel tableModel=new DefaultTableModel(new String[]{"Applicant ID","Full Name","School","Year Level","Academic Rating","Annual Household Income"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final JTable applicantTable=new JTable(tableModel);
    private final JLabel countValue=new JLabel("0"), queueValue=new JLabel("0"), undoValue=new JLabel("0"), hashValue=new JLabel("0.00");
    private final JTextField searchField=new JTextField();
    private final JTextArea searchOutput=outputArea(), queueOutput=outputArea(), bstOutput=outputArea(), heapOutput=outputArea(), activityLog=outputArea();
    private final JLabel queueStatus=new JLabel("Queue is empty");

    public ScholarMatchFrame(){
        super("ScholarMatch | Applicant Management & Preliminary Screening");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);setMinimumSize(new Dimension(1050,720));setSize(1220,820);setLocationRelativeTo(null);
        try{UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());}catch(Exception ignored){}
        setContentPane(buildRoot());refreshAll();log("ScholarMatch started. Records are stored in memory for this session only.");
    }
    private JPanel buildRoot(){
        JPanel root=new JPanel(new BorderLayout(0,0));root.setBackground(BG);
        JPanel header=new JPanel(new BorderLayout());header.setBackground(NAVY);header.setBorder(new EmptyBorder(18,24,18,24));
        JPanel brand=new JPanel();brand.setOpaque(false);brand.setLayout(new BoxLayout(brand,BoxLayout.Y_AXIS));
        JLabel title=new JLabel("ScholarMatch");title.setForeground(Color.WHITE);title.setFont(new Font("SansSerif",Font.BOLD,25));
        JLabel sub=new JLabel("SCHOLARSHIP APPLICANT MANAGEMENT  •  DSA DESKTOP PROTOTYPE");sub.setForeground(new Color(196,211,231));sub.setFont(new Font("SansSerif",Font.PLAIN,10));brand.add(title);brand.add(Box.createVerticalStrut(4));brand.add(sub);
        JLabel offline=new JLabel("●  OFFLINE SESSION");offline.setForeground(new Color(174,224,202));offline.setFont(new Font("SansSerif",Font.BOLD,11));header.add(brand,BorderLayout.WEST);header.add(offline,BorderLayout.EAST);root.add(header,BorderLayout.NORTH);
        JTabbedPane tabs=new JTabbedPane();tabs.setFont(new Font("SansSerif",Font.BOLD,13));tabs.setBackground(BG);
        tabs.addTab("  Dashboard & Applicants  ",buildApplicantsTab());tabs.addTab("  Search & Screening  ",buildSearchTab());tabs.addTab("  Queue & DSA  ",buildDsaTab());
        JPanel center=new JPanel(new BorderLayout());center.setBackground(BG);center.setBorder(new EmptyBorder(14,18,8,18));center.add(tabs);root.add(center,BorderLayout.CENTER);
        JPanel footer=new JPanel(new BorderLayout(8,4));footer.setBackground(Color.WHITE);footer.setBorder(new EmptyBorder(8,18,10,18));
        JLabel logLabel=new JLabel("SESSION ACTIVITY");logLabel.setForeground(MUTED);logLabel.setFont(new Font("SansSerif",Font.BOLD,10));footer.add(logLabel,BorderLayout.NORTH);
        activityLog.setRows(3);activityLog.setFont(new Font(Font.MONOSPACED,Font.PLAIN,11));JScrollPane logScroll=new JScrollPane(activityLog);logScroll.setPreferredSize(new Dimension(100,62));footer.add(logScroll,BorderLayout.CENTER);
        JLabel disclaimer=new JLabel("Demonstration only • No official eligibility decision • Data is cleared when the application closes");disclaimer.setForeground(MUTED);disclaimer.setFont(new Font("SansSerif",Font.PLAIN,10));footer.add(disclaimer,BorderLayout.SOUTH);root.add(footer,BorderLayout.SOUTH);
        return root;
    }
    private JPanel buildApplicantsTab(){
        JPanel panel=new JPanel(new BorderLayout(12,12));panel.setBackground(BG);
        JPanel cards=new JPanel(new GridLayout(1,4,10,0));cards.setOpaque(false);cards.add(metricCard("ACTIVE APPLICANTS",countValue));cards.add(metricCard("QUEUED IDS",queueValue));cards.add(metricCard("UNDO RECORDS",undoValue));cards.add(metricCard("HASH LOAD FACTOR",hashValue));
        JPanel top=new JPanel(new BorderLayout(0,10));top.setOpaque(false);top.add(sectionHeading("Applicant dashboard","Register and manage applicant records in the current session."),BorderLayout.NORTH);top.add(cards,BorderLayout.CENTER);panel.add(top,BorderLayout.NORTH);
        JPanel form=panelCard();form.setLayout(new GridBagLayout());GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(5,7,5,7);g.fill=GridBagConstraints.HORIZONTAL;g.weightx=1;
        addField(form,g,0,0,"Applicant ID",idField);addField(form,g,1,0,"Full Name",nameField);addField(form,g,0,1,"School",schoolField);addField(form,g,1,1,"Year Level",yearBox);addField(form,g,0,2,"Academic Rating (0–100)",ratingField);addField(form,g,1,2,"Annual Household Income (PHP)",incomeField);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT,8,4));actions.setOpaque(false);JButton add=primaryButton("Add Applicant");add.addActionListener(e->addApplicant());JButton clear=secondaryButton("Clear Fields");clear.addActionListener(e->clearFields());JButton demo=secondaryButton("Load Demo Records");demo.addActionListener(e->loadDemo());actions.add(add);actions.add(clear);actions.add(demo);
        g.gridx=0;g.gridy=3;g.gridwidth=2;form.add(actions,g);
        JPanel left=new JPanel(new BorderLayout(0,8));left.setOpaque(false);left.add(sectionHeading("Applicant information","All fields are required. Ratings must be between 0 and 100."),BorderLayout.NORTH);left.add(form,BorderLayout.CENTER);left.setPreferredSize(new Dimension(370,100));
        applicantTable.setRowHeight(28);applicantTable.setFont(new Font("SansSerif",Font.PLAIN,12));applicantTable.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,11));applicantTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);applicantTable.setAutoCreateRowSorter(true);
        JScrollPane tableScroll=new JScrollPane(applicantTable);tableScroll.setBorder(BorderFactory.createLineBorder(new Color(222,229,237)));
        JPanel tablePanel=new JPanel(new BorderLayout(0,8));tablePanel.setOpaque(false);tablePanel.add(sectionHeading("Applicant records","Select a row to delete it or restore the latest deletion."),BorderLayout.NORTH);tablePanel.add(tableScroll,BorderLayout.CENTER);
        JPanel tableActions=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));tableActions.setOpaque(false);JButton delete=secondaryButton("Delete Selected");delete.addActionListener(e->deleteSelected());JButton undo=secondaryButton("Undo Latest Delete");undo.addActionListener(e->undoDelete());tableActions.add(delete);tableActions.add(undo);tablePanel.add(tableActions,BorderLayout.SOUTH);
        JSplitPane split=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,left,tablePanel);split.setResizeWeight(0.32);split.setBorder(null);split.setOpaque(false);panel.add(split,BorderLayout.CENTER);
        return panel;
    }
    private JPanel buildSearchTab(){
        JPanel panel=new JPanel(new BorderLayout(12,12));panel.setBackground(BG);panel.add(sectionHeading("Search & preliminary screening","Find an applicant by ID and review the two sample screening conditions."),BorderLayout.NORTH);
        JPanel search=panelCard();search.setLayout(new BorderLayout(10,8));JPanel row=new JPanel(new BorderLayout(8,0));row.setOpaque(false);searchField.setPreferredSize(new Dimension(260,34));row.add(fieldWithLabel("Applicant ID",searchField),BorderLayout.CENTER);
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT,7,0));buttons.setOpaque(false);JButton find=primaryButton("Search");find.addActionListener(e->searchApplicant());JButton screen=secondaryButton("Run Sample Screening");screen.addActionListener(e->runScreening());JButton clear=secondaryButton("Clear Result");clear.addActionListener(e->{searchOutput.setText("");searchField.setText("");});buttons.add(find);buttons.add(screen);buttons.add(clear);row.add(buttons,BorderLayout.EAST);search.add(row,BorderLayout.NORTH);
        searchOutput.setRows(18);searchOutput.setText("Enter an Applicant ID and select Search.\n\nScreening uses fixed classroom demonstration thresholds only.");search.add(new JScrollPane(searchOutput),BorderLayout.CENTER);
        JPanel note=new JPanel(new BorderLayout());note.setOpaque(false);JLabel warning=new JLabel("IMPORTANT: The sample thresholds are not official CHED, UniFAST, UNO-R, or scholarship-provider requirements.");warning.setForeground(new Color(154,93,28));warning.setFont(new Font("SansSerif",Font.BOLD,11));note.add(warning,BorderLayout.CENTER);search.add(note,BorderLayout.SOUTH);panel.add(search,BorderLayout.CENTER);return panel;
    }
    private JPanel buildDsaTab(){
        JPanel panel=new JPanel(new BorderLayout(10,10));panel.setBackground(BG);
        JPanel controls=panelCard();controls.setLayout(new FlowLayout(FlowLayout.LEFT,8,8));JTextField queueId=new JTextField(13);controls.add(new JLabel("Applicant ID"));controls.add(queueId);JButton enqueue=primaryButton("Enqueue ID");enqueue.addActionListener(e->safe(()->{service.enqueue(queueId.getText());log("Enqueued applicant ID: "+queueId.getText().trim());queueId.setText("");refreshAll();refreshQueueText();}));JButton process=secondaryButton("Process Next");process.addActionListener(e->safe(()->{Applicant a=service.processNext();log("Processed next FIFO applicant: "+a.getApplicantId());JOptionPane.showMessageDialog(this,"Now processing: "+a.getName()+" ("+a.getApplicantId()+")","Queue Processed",JOptionPane.INFORMATION_MESSAGE);refreshAll();refreshQueueText();}));JButton refresh=secondaryButton("Refresh Queue");refresh.addActionListener(e->refreshQueueText());JButton bst=secondaryButton("Show Ascending Rating");bst.addActionListener(e->showBst());JButton heap=secondaryButton("Show Sample Priority");heap.addActionListener(e->showHeap());controls.add(enqueue);controls.add(process);controls.add(refresh);controls.add(bst);controls.add(heap);JPanel top=new JPanel(new BorderLayout(0,8));top.setOpaque(false);top.add(sectionHeading("Queue & data-structure operations","Observe FIFO processing, recursive BST traversal, and illustrative max-heap order."),BorderLayout.NORTH);top.add(controls,BorderLayout.CENTER);panel.add(top,BorderLayout.NORTH);
        JPanel queueCard=panelCard();queueCard.setLayout(new BorderLayout(4,6));queueCard.add(sectionHeading("Circular FIFO queue", "Oldest queued ID is processed first. Deleted records may leave stale IDs in this queue."),BorderLayout.NORTH);queueCard.add(new JScrollPane(queueOutput),BorderLayout.CENTER);queueCard.add(queueStatus,BorderLayout.SOUTH);
        JPanel bstCard=panelCard();bstCard.setLayout(new BorderLayout(4,6));bstCard.add(sectionHeading("Recursive BST", "In-order traversal displays nondecreasing academic ratings; duplicate ratings are retained."),BorderLayout.NORTH);bstCard.add(new JScrollPane(bstOutput),BorderLayout.CENTER);
        JPanel heapCard=panelCard();heapCard.setLayout(new BorderLayout(4,6));heapCard.add(sectionHeading("Binary max-heap", "Rules met → higher rating → lower income → Applicant ID."),BorderLayout.NORTH);heapCard.add(new JScrollPane(heapOutput),BorderLayout.CENTER);
        JPanel lower=new JPanel(new GridLayout(1,2,10,0));lower.setOpaque(false);lower.add(bstCard);lower.add(heapCard);JSplitPane vertical=new JSplitPane(JSplitPane.VERTICAL_SPLIT,queueCard,lower);vertical.setResizeWeight(.42);vertical.setBorder(null);panel.add(vertical,BorderLayout.CENTER);refreshQueueText();return panel;
    }
    private void addApplicant(){safe(()->{double rating=parseNumber(ratingField.getText(),"Academic rating");double income=parseNumber(incomeField.getText(),"Annual household income");service.addApplicant(idField.getText(),nameField.getText(),schoolField.getText(),(String)yearBox.getSelectedItem(),rating,income);log("Registered applicant: "+idField.getText().trim());refreshAll();clearFields();JOptionPane.showMessageDialog(this,"Applicant registered successfully.","Registration Complete",JOptionPane.INFORMATION_MESSAGE);});}
    private void deleteSelected(){int row=applicantTable.getSelectedRow();if(row<0){warn("Select an applicant row first.");return;}int modelRow=applicantTable.convertRowIndexToModel(row);int confirm=JOptionPane.showConfirmDialog(this,"Delete applicant "+tableModel.getValueAt(modelRow,0)+"?","Confirm Deletion",JOptionPane.YES_NO_OPTION);if(confirm!=JOptionPane.YES_OPTION)return;safe(()->{Applicant a=service.deleteAt(modelRow);log("Deleted applicant: "+a.getApplicantId()+" (saved to undo stack)");refreshAll();});}
    private void undoDelete(){safe(()->{Applicant a=service.undoDelete();log("Restored applicant: "+a.getApplicantId());refreshAll();JOptionPane.showMessageDialog(this,"Restored "+a.getName()+".","Undo Complete",JOptionPane.INFORMATION_MESSAGE);});}
    private void searchApplicant(){safe(()->{Applicant a=service.find(searchField.getText());if(a==null){searchOutput.setText("No applicant found for ID: "+searchField.getText().trim());log("Search returned no match: "+searchField.getText().trim());}else{searchOutput.setText(formatApplicant(a));log("Applicant found: "+a.getApplicantId());}});}
    private void runScreening(){safe(()->{Applicant a=service.find(searchField.getText());if(a==null)throw new IllegalArgumentException("Search for an existing Applicant ID first.");searchOutput.setText(service.screeningExplanation(a));log("Ran sample screening for: "+a.getApplicantId());});}
    private void showBst(){List<Applicant> list=service.ascendingRating();StringBuilder b=new StringBuilder("IN-ORDER TRAVERSAL (LOWEST TO HIGHEST RATING)\n\n");if(list.isEmpty())b.append("No applicant records.");int i=1;for(Applicant a:list)b.append(String.format("%02d. %-12s | %-22s | Rating: %.2f%n",i++,a.getApplicantId(),a.getName(),a.getAcademicRating()));bstOutput.setText(b.toString());log("Displayed BST in-order traversal.");}
    private void showHeap(){List<Applicant> list=service.priorityOrder();StringBuilder b=new StringBuilder("ILLUSTRATIVE MAX-HEAP PRIORITY ORDER\n(Not official scholarship ranking)\n\n");if(list.isEmpty())b.append("No applicant records.");int i=1;for(Applicant a:list){int met=(a.getAcademicRating()>=85?1:0)+(a.getHouseholdIncome()<=250000?1:0);b.append(String.format("%02d. %-12s | %-20s | Rules met: %d/2 | Rating: %.2f | Income: PHP %,.2f%n",i++,a.getApplicantId(),a.getName(),met,a.getAcademicRating(),a.getHouseholdIncome()));}heapOutput.setText(b.toString());log("Displayed binary max-heap priority snapshot.");}
    private void refreshAll(){tableModel.setRowCount(0);for(Applicant a:service.applicants())tableModel.addRow(new Object[]{a.getApplicantId(),a.getName(),a.getSchool(),a.getYearLevel(),String.format("%.2f",a.getAcademicRating()),String.format("PHP %,.2f",a.getHouseholdIncome())});countValue.setText(String.valueOf(service.applicantCount()));queueValue.setText(String.valueOf(service.queueCount()));undoValue.setText(String.valueOf(service.undoCount()));hashValue.setText(String.format("%.2f",service.hashLoadFactor()));refreshQueueText();}
    private void refreshQueueText(){List<String> ids=service.queueSnapshot();StringBuilder b=new StringBuilder("FIFO ORDER (FRONT → REAR)\n\n");if(ids.isEmpty())b.append("The queue is currently empty.");else for(int i=0;i<ids.size();i++)b.append(String.format("%02d. %s%s%n",i+1,ids.get(i),i==0?"  ← next to process":""));queueOutput.setText(b.toString());queueStatus.setText("Queue size: "+service.queueCount()+"   •   Capacity: "+service.queueCapacity()+"   •   Duplicate IDs in queue are allowed");}
    private String formatApplicant(Applicant a){return "APPLICANT RECORD\n\nApplicant ID: "+a.getApplicantId()+"\nFull Name: "+a.getName()+"\nSchool: "+a.getSchool()+"\nYear Level: "+a.getYearLevel()+"\nAcademic Rating: "+a.getAcademicRating()+" / 100\nAnnual Household Income: "+String.format("PHP %,.2f",a.getHouseholdIncome())+"\n\nSelect Run Sample Screening to evaluate the two demonstration conditions.";}
    private void loadDemo(){safe(()->{service.loadDemoData();refreshAll();log("Loaded five fictional demonstration applicants.");JOptionPane.showMessageDialog(this,"Five fictional sample records were added.","Demo Data Loaded",JOptionPane.INFORMATION_MESSAGE);});}
    private void clearFields(){idField.setText("");nameField.setText("");schoolField.setText("");ratingField.setText("");incomeField.setText("");yearBox.setSelectedIndex(0);idField.requestFocusInWindow();}
    private double parseNumber(String text,String label){try{double n=Double.parseDouble(text.trim());if(!Double.isFinite(n))throw new NumberFormatException();return n;}catch(Exception ex){throw new IllegalArgumentException(label+" must be a valid finite number.");}}
    private void safe(Runnable action){try{action.run();}catch(Exception ex){warn(ex.getMessage()==null?"The operation could not be completed.":ex.getMessage());log("WARNING: "+ex.getMessage());}}
    private void warn(String message){JOptionPane.showMessageDialog(this,message,"Unable to Complete Operation",JOptionPane.WARNING_MESSAGE);}
    private void log(String message){activityLog.append("["+LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))+"] "+message+"\n");activityLog.setCaretPosition(activityLog.getDocument().getLength());}
    private JPanel metricCard(String label,JLabel value){JPanel p=panelCard();p.setLayout(new BorderLayout(3,4));JLabel l=new JLabel(label);l.setFont(new Font("SansSerif",Font.BOLD,9));l.setForeground(MUTED);value.setFont(new Font("SansSerif",Font.BOLD,23));value.setForeground(NAVY);p.add(l,BorderLayout.NORTH);p.add(value,BorderLayout.CENTER);return p;}
    private JPanel sectionHeading(String title,String subtitle){JPanel p=new JPanel();p.setOpaque(false);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));JLabel t=new JLabel(title);t.setFont(new Font("SansSerif",Font.BOLD,17));t.setForeground(INK);JLabel s=new JLabel(subtitle);s.setFont(new Font("SansSerif",Font.PLAIN,11));s.setForeground(MUTED);p.add(t);p.add(Box.createVerticalStrut(3));p.add(s);return p;}
    private JPanel panelCard(){JPanel p=new JPanel();p.setBackground(Color.WHITE);p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(225,231,239)),new EmptyBorder(12,12,12,12)));return p;}
    private JPanel fieldWithLabel(String label,JComponent field){JPanel p=new JPanel(new BorderLayout(0,4));p.setOpaque(false);JLabel l=new JLabel(label);l.setFont(new Font("SansSerif",Font.BOLD,10));l.setForeground(MUTED);p.add(l,BorderLayout.NORTH);p.add(field,BorderLayout.CENTER);return p;}
    private void addField(JPanel p,GridBagConstraints g,int x,int y,String label,JComponent field){g.gridx=x;g.gridy=y;g.gridwidth=1;g.weightx=1;p.add(fieldWithLabel(label,field),g);}
    private JButton primaryButton(String text){JButton b=new JButton(text);b.setBackground(BLUE);b.setForeground(Color.WHITE);b.setFocusPainted(false);b.setFont(new Font("SansSerif",Font.BOLD,11));b.setBorder(new EmptyBorder(9,14,9,14));return b;}
    private JButton secondaryButton(String text){JButton b=new JButton(text);b.setBackground(new Color(238,243,249));b.setForeground(NAVY);b.setFocusPainted(false);b.setFont(new Font("SansSerif",Font.BOLD,11));b.setBorder(new EmptyBorder(9,13,9,13));return b;}
    private static JTextArea outputArea(){JTextArea a=new JTextArea();a.setEditable(false);a.setLineWrap(false);a.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));a.setBackground(new Color(250,251,253));a.setBorder(new EmptyBorder(10,10,10,10));return a;}
}
