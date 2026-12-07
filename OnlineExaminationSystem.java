import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class OnlineExaminationSystem extends JFrame {
    private static final String QUESTION_FILE="questions.txt", RESULT_FILE="results.txt";
    private final ArrayList<Question> questions=new ArrayList<>();

    public OnlineExaminationSystem(){
        setTitle("Online Examination System"); setSize(650,430);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setLocationRelativeTo(null);
        loadQuestions();
        JPanel p=new JPanel(new GridLayout(0,1,10,12));
        p.setBorder(BorderFactory.createEmptyBorder(35,70,35,70));
        JLabel title=new JLabel("ONLINE EXAMINATION SYSTEM",JLabel.CENTER);
        title.setFont(new Font("Arial",Font.BOLD,24));
        JButton student=new JButton("Student Login / Start Exam");
        JButton admin=new JButton("Admin - Add Question");
        JButton results=new JButton("View Results");
        p.add(title); p.add(new JLabel("Select an option:",JLabel.CENTER));
        p.add(student); p.add(admin); p.add(results); add(p);
        student.addActionListener(e->startExam());
        admin.addActionListener(e->addQuestion());
        results.addActionListener(e->viewResults());
        setVisible(true);
    }

    private void startExam(){
        if(questions.isEmpty()){JOptionPane.showMessageDialog(this,"No questions available.");return;}
        JTextField name=new JTextField(), roll=new JTextField(), dept=new JTextField();
        JPanel form=new JPanel(new GridLayout(0,2,8,8));
        form.add(new JLabel("Student Name:"));form.add(name);
        form.add(new JLabel("Roll Number:"));form.add(roll);
        form.add(new JLabel("Department / Class:"));form.add(dept);
        if(JOptionPane.showConfirmDialog(this,form,"Student Details",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        if(name.getText().trim().isEmpty()||roll.getText().trim().isEmpty()||dept.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this,"Fill in all student details.");return;
        }
        runExam(name.getText().trim(),roll.getText().trim(),dept.getText().trim());
    }

    private void runExam(String student,String roll,String dept){
        JPanel exam=new JPanel(); exam.setLayout(new BoxLayout(exam,BoxLayout.Y_AXIS));
        ArrayList<ButtonGroup> groups=new ArrayList<>();
        for(int i=0;i<questions.size();i++){
            Question q=questions.get(i); JPanel qp=new JPanel(new GridLayout(0,1,3,3));
            qp.setBorder(BorderFactory.createTitledBorder("Q"+(i+1)+". "+q.getQuestion()));
            ButtonGroup g=new ButtonGroup(); groups.add(g);
            String[] opts={q.getOptionA(),q.getOptionB(),q.getOptionC(),q.getOptionD()};
            for(int j=0;j<4;j++){JRadioButton rb=new JRadioButton((char)('A'+j)+". "+opts[j]);rb.setActionCommand(""+(char)('A'+j));g.add(rb);qp.add(rb);}
            exam.add(qp);
        }
        JScrollPane scroll=new JScrollPane(exam);scroll.setPreferredSize(new Dimension(700,440));
        if(JOptionPane.showConfirmDialog(this,scroll,"Examination - "+student,JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)!=JOptionPane.OK_OPTION)return;
        int score=0,attempted=0;
        for(int i=0;i<questions.size();i++){
            String selected=null;
            for(java.util.Enumeration<AbstractButton> en=groups.get(i).getElements();en.hasMoreElements();){
                AbstractButton b=en.nextElement();if(b.isSelected())selected=b.getActionCommand();
            }
            if(selected!=null){attempted++;if(selected.equals(questions.get(i).getCorrectAnswer()))score++;}
        }
        int total=questions.size();double percent=score*100.0/total;
        String date=LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String record=clean(student)+"|"+clean(roll)+"|"+clean(dept)+"|"+score+"|"+total+"|"+
                String.format(java.util.Locale.US,"%.2f",percent)+"|"+attempted+"|"+date;
        if(saveResult(record))JOptionPane.showMessageDialog(this,"Exam submitted!\nStudent: "+student+
                "\nScore: "+score+" / "+total+"\nAttempted: "+attempted+
                "\nPercentage: "+String.format("%.2f%%",percent));
    }
    private String clean(String s){return s.replace("|","/");}

    private void addQuestion(){
        String pin=JOptionPane.showInputDialog(this,"Enter admin PIN (default 1234):");
        if(pin==null)return;
        if(!pin.equals("1234")){JOptionPane.showMessageDialog(this,"Incorrect admin PIN.");return;}
        JTextField q=new JTextField(),a=new JTextField(),b=new JTextField(),c=new JTextField(),d=new JTextField();
        JComboBox<String> answer=new JComboBox<>(new String[]{"A","B","C","D"});
        JPanel f=new JPanel(new GridLayout(0,2,8,8));
        f.add(new JLabel("Question:"));f.add(q);f.add(new JLabel("Option A:"));f.add(a);
        f.add(new JLabel("Option B:"));f.add(b);f.add(new JLabel("Option C:"));f.add(c);
        f.add(new JLabel("Option D:"));f.add(d);f.add(new JLabel("Correct option:"));f.add(answer);
        if(JOptionPane.showConfirmDialog(this,f,"Add Question",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        if(q.getText().trim().isEmpty()||a.getText().trim().isEmpty()||b.getText().trim().isEmpty()||
                c.getText().trim().isEmpty()||d.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this,"Fill in all fields.");return;
        }
        questions.add(new Question(q.getText().trim(),a.getText().trim(),b.getText().trim(),
                c.getText().trim(),d.getText().trim(),answer.getSelectedItem().toString()));
        if(saveQuestions())JOptionPane.showMessageDialog(this,"Question saved to questions.txt.");
    }

    private void loadQuestions(){
        File file=new File(QUESTION_FILE);
        if(!file.exists()){addSamples();saveQuestions();return;}
        try(BufferedReader r=new BufferedReader(new FileReader(file))){
            String line;while((line=r.readLine())!=null)if(!line.trim().isEmpty())questions.add(Question.fromFileString(line));
        }catch(IOException|RuntimeException ex){JOptionPane.showMessageDialog(this,"Question file error: "+ex.getMessage());}
    }
    private void addSamples(){
        questions.add(new Question("Which keyword is used to inherit a class in Java?","implements","extends","inherits","super","B"));
        questions.add(new Question("Which method is the entry point of a Java application?","start()","run()","main()","init()","C"));
        questions.add(new Question("Which collection does not allow duplicate elements?","ArrayList","Vector","HashSet","LinkedList","C"));
        questions.add(new Question("Which block is used to handle an exception?","try-catch","if-else","for-loop","switch","A"));
        questions.add(new Question("Which keyword is used to create an object?","class","new","this","static","B"));
    }
    private boolean saveQuestions(){
        try(BufferedWriter w=new BufferedWriter(new FileWriter(QUESTION_FILE))){
            for(Question q:questions){w.write(q.toFileString());w.newLine();}return true;
        }catch(IOException ex){JOptionPane.showMessageDialog(this,"Cannot save questions: "+ex.getMessage());return false;}
    }
    private boolean saveResult(String record){
        try(BufferedWriter w=new BufferedWriter(new FileWriter(RESULT_FILE,true))){w.write(record);w.newLine();return true;}
        catch(IOException ex){JOptionPane.showMessageDialog(this,"Cannot save result: "+ex.getMessage());return false;}
    }
    private void viewResults(){
        File file=new File(RESULT_FILE);if(!file.exists()){JOptionPane.showMessageDialog(this,"No results available.");return;}
        String[] cols={"Student Name","Roll No.","Department","Score","Total","Percentage","Attempted","Date"};
        javax.swing.table.DefaultTableModel m=new javax.swing.table.DefaultTableModel(cols,0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        try(BufferedReader r=new BufferedReader(new FileReader(file))){
            String line;while((line=r.readLine())!=null)if(!line.trim().isEmpty())m.addRow(line.split("\\\\|",-1));
        }catch(IOException ex){JOptionPane.showMessageDialog(this,"Cannot read results: "+ex.getMessage());return;}
        JTable t=new JTable(m);t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JScrollPane sp=new JScrollPane(t);sp.setPreferredSize(new Dimension(850,300));
        JOptionPane.showMessageDialog(this,sp,"Examination Results",JOptionPane.INFORMATION_MESSAGE);
    }
    public static void main(String[] args){SwingUtilities.invokeLater(OnlineExaminationSystem::new);}
}
