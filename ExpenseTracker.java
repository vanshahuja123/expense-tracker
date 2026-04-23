import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.io.*;

class Expense {
    String title, category;
    double amount;

    Expense(String t, String c, double a) {
        title = t;
        category = c;
        amount = a;
    }
}

public class ExpenseTracker extends JFrame {

    private JTextField titleField, amountField;
    private JComboBox<String> categoryBox;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;

    private ArrayList<Expense> expenses = new ArrayList<>();
    private final String FILE = "data.txt";

    public ExpenseTracker() {

        setTitle("💰 Expense Tracker Pro");
        setSize(750, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10,10));

        getContentPane().setBackground(new Color(25,25,25));

        // ===== TOP PANEL =====
        JPanel top = new JPanel();
        top.setBackground(new Color(35,35,35));

        titleField = new JTextField(10);
        amountField = new JTextField(8);

        categoryBox = new JComboBox<>(new String[]{"Food","Travel","Shopping","Other"});

        JButton add = createBtn("Add");
        JButton sort = createBtn("Sort");
        JButton catTotal = createBtn("Category Total");
        JButton chart = createBtn("Chart");

        top.add(label("Title")); top.add(titleField);
        top.add(label("Amount")); top.add(amountField);
        top.add(label("Category")); top.add(categoryBox);
        top.add(add); top.add(sort); top.add(catTotal); top.add(chart);

        add(top, BorderLayout.NORTH);

        // ===== TABLE =====
        tableModel = new DefaultTableModel(new String[]{"Title","Category","Amount"},0);
        JTable table = new JTable(tableModel);
        table.setBackground(new Color(45,45,45));
        table.setForeground(Color.WHITE);
        table.setRowHeight(25);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ===== BOTTOM =====
        JPanel bottom = new JPanel();
        bottom.setBackground(new Color(35,35,35));

        JButton delete = createBtn("Delete");
        totalLabel = new JLabel("Total: ₹ 0");
        totalLabel.setForeground(Color.GREEN);
        totalLabel.setFont(new Font("Arial",Font.BOLD,16));

        bottom.add(delete);
        bottom.add(totalLabel);

        add(bottom, BorderLayout.SOUTH);

        // ===== ACTIONS =====
        add.addActionListener(e -> addExpense());
        delete.addActionListener(e -> deleteExpense(table));
        sort.addActionListener(e -> sortExpenses());
        catTotal.addActionListener(e -> showCategoryTotal());
        chart.addActionListener(e -> showChart());

        load();
        updateTotal();
    }

    private JLabel label(String t){
        JLabel l = new JLabel(t);
        l.setForeground(Color.WHITE);
        return l;
    }

    private JButton createBtn(String t){
        JButton b = new JButton(t);
        b.setBackground(new Color(0,120,215));
        b.setForeground(Color.WHITE);
        return b;
    }

    private void addExpense(){
        try{
            String t = titleField.getText();
            double a = Double.parseDouble(amountField.getText());
            String c = (String) categoryBox.getSelectedItem();

            if(t.isEmpty()){
                JOptionPane.showMessageDialog(this,"Enter title");
                return;
            }

            if(a<=0){
                JOptionPane.showMessageDialog(this,"Amount must be positive");
                return;
            }

            Expense e = new Expense(t,c,a);
            expenses.add(e);
            tableModel.addRow(new Object[]{t,c,a});

            save();
            updateTotal();

            titleField.setText("");
            amountField.setText("");

        }catch(Exception e){
            JOptionPane.showMessageDialog(this,"Invalid input");
        }
    }

    private void deleteExpense(JTable table){
        int r = table.getSelectedRow();
        if(r>=0){
            expenses.remove(r);
            tableModel.removeRow(r);
            save();
            updateTotal();
        }
    }

    private void updateTotal(){
        double sum = 0;
        for(Expense e:expenses) sum+=e.amount;
        totalLabel.setText("Total: ₹ "+sum);
    }

    private void sortExpenses(){
        expenses.sort(Comparator.comparingDouble(e->e.amount));
        refresh();
    }

    private void showCategoryTotal(){
        HashMap<String,Double> map = new HashMap<>();

        for(Expense e:expenses){
            map.put(e.category,map.getOrDefault(e.category,0.0)+e.amount);
        }

        StringBuilder sb = new StringBuilder("Category Wise:\n\n");
        for(String k:map.keySet()){
            sb.append(k).append(" : ₹ ").append(map.get(k)).append("\n");
        }

        JOptionPane.showMessageDialog(this,sb.toString());
    }

    private void showChart(){
        JFrame f = new JFrame("Chart");
        f.setSize(400,400);

        HashMap<String,Double> map = new HashMap<>();
        for(Expense e:expenses){
            map.put(e.category,map.getOrDefault(e.category,0.0)+e.amount);
        }

        f.add(new JPanel(){
            protected void paintComponent(Graphics g){
                super.paintComponent(g);

                double total = map.values().stream().mapToDouble(Double::doubleValue).sum();
                int start = 0;

                Color[] colors = {Color.RED,Color.BLUE,Color.GREEN,Color.ORANGE};
                int i=0;

                for(String k:map.keySet()){
                    int angle = (int)(map.get(k)*360/total);
                    g.setColor(colors[i++%colors.length]);
                    g.fillArc(100,100,200,200,start,angle);
                    start+=angle;
                }
            }
        });

        f.setVisible(true);
    }

    private void save(){
        try(PrintWriter pw = new PrintWriter(new FileWriter(FILE))){
            for(Expense e:expenses){
                pw.println(e.title+","+e.category+","+e.amount);
            }
        }catch(Exception e){}
    }

    private void load(){
        try(BufferedReader br = new BufferedReader(new FileReader(FILE))){
            String line;
            while((line=br.readLine())!=null){
                String[] p = line.split(",");
                Expense e = new Expense(p[0],p[1],Double.parseDouble(p[2]));
                expenses.add(e);
                tableModel.addRow(new Object[]{p[0],p[1],p[2]});
            }
        }catch(Exception e){}
    }

    private void refresh(){
        tableModel.setRowCount(0);
        for(Expense e:expenses){
            tableModel.addRow(new Object[]{e.title,e.category,e.amount});
        }
    }

    public static void main(String[] args){
        new ExpenseTracker().setVisible(true);
    }
}