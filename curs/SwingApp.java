package curs;


import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Paths;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.List;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.nio.file.Files;

public class SwingApp {
    static final JFileChooser ofd = new JFileChooser(Paths.get("").toAbsolutePath().toString());

    public static void main(String[] args){
        JFrame jfMain = new JFrame("Course Work");
        final int w = 750, h = 500;
        jfMain.setSize(w, h);
        jfMain.setResizable(false);
        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        jfMain.setLocation((gd.getDisplayMode().getWidth() - w)/2,200);
        jfMain.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);


        JTabbedPane tpLabs = new JTabbedPane();
        tpLabs.addTab("Lab 1", getLab1Panel());
        tpLabs.addTab("Lab 2", getLab2Panel());
        tpLabs.addTab("Lab 3", getLab3Panel());
        ofd.setFileFilter(new FileNameExtensionFilter(".txt","txt"));
        tpLabs.addTab("Lab 4", getLab4Panel());

        jfMain.add(tpLabs);
        jfMain.setVisible(true);
    }

    static void changeMoveStrat(lab1.Main.Hero hero, lab1.Main.MoveStrategy moveStrat, JTextArea textOutput){
        hero.setMoveStrat(moveStrat);
        textOutput.append("Move strategy changed to " + hero.moveStratName + "\n");
    }

    private static JPanel getLab1Panel(){
        JTextArea textOutput = new JTextArea();
        textOutput.setEditable(false);

        lab1.Main.Hero hero = new lab1.Main.Hero();
        JRadioButton rbtnWalk = new JRadioButton("Walk strategy");
        rbtnWalk.addActionListener(_ -> changeMoveStrat(hero, new lab1.Main.WalkStrategy(), textOutput));
        JRadioButton rbtnHorse = new JRadioButton("Horse ride strategy");
        rbtnHorse.addActionListener(_ -> changeMoveStrat(hero, new lab1.Main.HorseRideStrategy(), textOutput));
        JRadioButton rbtnFly = new JRadioButton("Fly strategy");
        rbtnFly.addActionListener(_ -> changeMoveStrat(hero, new lab1.Main.FlyStrategy(), textOutput));

        ButtonGroup rbtnGroup = new ButtonGroup();
        rbtnGroup.add(rbtnWalk);
        rbtnGroup.add(rbtnHorse);
        rbtnGroup.add(rbtnFly);

        JTextField textMoveTo;
        textMoveTo = new JFormattedTextField(NumberFormat.getIntegerInstance());
        textMoveTo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                if(textMoveTo.getText().length() >= 3 && !(evt.getKeyChar()== KeyEvent.VK_DELETE || evt.getKeyChar()==KeyEvent.VK_BACK_SPACE)) {
                    evt.consume();
                }
            }
        });

        final int[] from = {0};
        JButton btnMove = new JButton("Move");
        btnMove.addActionListener(_ -> {
            ByteArrayOutputStream outStream = new ByteArrayOutputStream();
            PrintStream origOut = System.out;
            System.setOut(new PrintStream(outStream));
            int to;
            try {
                to = Integer.parseInt(textMoveTo.getText());
            }
            catch (NumberFormatException exc){return;}

            hero.move(from[0], to);
            from[0] = to;
            System.setOut(origOut);
            textOutput.append(outStream.toString());
        });

        JPanel jpLab1 = new JPanel();
        jpLab1.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        jpLab1.setLayout(new BoxLayout(jpLab1, BoxLayout.Y_AXIS));
        JPanel a = new JPanel();
        a.setLayout(new BoxLayout(a, BoxLayout.X_AXIS));
        a.add(rbtnWalk);
        a.add(rbtnHorse);
        a.add(rbtnFly);
        textMoveTo.setMaximumSize(new Dimension(100,30));
        a.add(textMoveTo);
        a.add(Box.createRigidArea(new Dimension(5,0)));
        a.add(btnMove);

        a.setAlignmentX(Container.LEFT_ALIGNMENT);
        jpLab1.add(a);
        jpLab1.add(Box.createRigidArea(new Dimension(0,5)));
        JScrollPane temp = new JScrollPane(textOutput);
        temp.setAlignmentX(Container.LEFT_ALIGNMENT);
        jpLab1.add(temp);

        return jpLab1;
    }

    private static JPanel getLab2Panel() {
        JTextArea textOutput = new JTextArea();
        textOutput.setEditable(false);

        JButton btnCallMethods = new JButton("Call repeat call methods");
        btnCallMethods.addActionListener(_ -> {
            ByteArrayOutputStream outStream = new ByteArrayOutputStream();
            PrintStream origOut = System.out;
            System.setOut(new PrintStream(outStream));
            lab2.Main.main(new String[]{});
            System.setOut(origOut);
            textOutput.setText(outStream.toString());
        });

        JPanel jpLab2 = new JPanel();
        jpLab2.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        jpLab2.setLayout(new BoxLayout(jpLab2, BoxLayout.Y_AXIS));
        btnCallMethods.setAlignmentX(Component.CENTER_ALIGNMENT);
        jpLab2.add(btnCallMethods);
        jpLab2.add(Box.createRigidArea(new Dimension(0,5)));
        jpLab2.add(new JScrollPane(textOutput));
        return jpLab2;
    }

    private static JPanel getLab3Panel() {
        JLabel lblDict = new JLabel("Current dictionary: default");
        lab3.Translator translator = new lab3.Translator();
        JButton btnLoadDict = new JButton("Load dictionary");
        btnLoadDict.addActionListener(_ -> {
            if (ofd.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                String text = "";
                try {
                    translator.loadDict(ofd.getSelectedFile().getAbsolutePath());
                } catch(lab3.Translator.FileReadException err) {
                    text += "Error reading file: " + err.getMessage() + "\n";
                } catch(lab3.Translator.InvalidFileFormatException err) {
                    text += err.getMessage() + "\n";
                }

                if (!text.isEmpty())
                    JOptionPane.showMessageDialog(null, text);
                else
                    lblDict.setText("Current dictionary: " + ofd.getSelectedFile().getName());
            }
        });

        JTextArea textIn = new JTextArea("look forward look for look");
        JButton btnLoadText = new JButton("Load text");
        btnLoadText.addActionListener(_ -> {
            if (ofd.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                String text = "";
                try {
                    textIn.setText(Files.readString(ofd.getSelectedFile().toPath()));
                } catch (IOException e) {
                    text += e.getMessage() + "\n";
                }

                if (!text.isEmpty())
                    JOptionPane.showMessageDialog(null, text);
            }
        });

        JTextArea textOut = new JTextArea();
        textOut.setEditable(false);


        JButton btnTranslate = new JButton("Translate");
        btnTranslate.addActionListener(_ -> textOut.setText(translator.translate(textIn.getText())));

        JPanel jpLab3 = new JPanel();
        jpLab3.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        jpLab3.setLayout(new BoxLayout(jpLab3, BoxLayout.Y_AXIS));

        JPanel a = new JPanel();
        a.setAlignmentX(Component.LEFT_ALIGNMENT);
        a.setLayout(new BoxLayout(a, BoxLayout.X_AXIS));
        a.add(lblDict);
        a.add(Box.createRigidArea(new Dimension(10,0)));
        a.add(btnLoadDict);
        jpLab3.add(a);
        btnLoadText.setAlignmentX(Component.LEFT_ALIGNMENT);
        jpLab3.add(btnLoadText);
        jpLab3.add(new JLabel("En"));
        JScrollPane temp = new JScrollPane(textIn);
        temp.setAlignmentX(Component.LEFT_ALIGNMENT);
        jpLab3.add(temp);
        jpLab3.add(btnTranslate);
        temp = new JScrollPane(textOut);
        temp.setAlignmentX(Component.LEFT_ALIGNMENT);
        temp.setMinimumSize(new Dimension(900, 155));
        jpLab3.add(new JLabel("Ru"));
        jpLab3.add(temp);
        return jpLab3;
    }


    private static JPanel getLab4Panel() {
        JTextField textNumbers = new JTextField("1, 2, 3, 4, 5, 5");
        JTextField textStrings = new JTextField("one, two, three, four, five");

        JTextArea textOutput = new JTextArea();
        textOutput.setEditable(false);

        JButton btnGetAvg = new JButton("getAvg");
        btnGetAvg.addActionListener(_ -> {
            try{
                List<Integer> numbers = readNumbers(textNumbers.getText());
                textOutput.setText("getAvg(numbers): " + lab4.Main.getAvg(numbers));
            }catch (Throwable ex) {
                textOutput.setText(ex.getMessage());
            }
        });

        JButton btnAddPrfxToUppr =new JButton("addPrefixAndToUpper");
        btnAddPrfxToUppr.addActionListener(_ -> {
            try{
                List<String> strings = readStrings(textStrings.getText());
                textOutput.setText("addPrefixAndToUpper(list2): " + lab4.Main.addPrefixAndToUpper(strings));
            }catch (Throwable ex) {
                textOutput.setText(ex.getMessage());
            }
        });

        JButton btnGetUnItmsSqrs =  new JButton("getUniqueItemsSquares");
        btnGetUnItmsSqrs.addActionListener(_ -> {
            try{
                List<Integer> numbers = readNumbers(textNumbers.getText());
                textOutput.setText("getUniqueItemsSquares(numbers): " + lab4.Main.getUniqueItemsSquares(numbers));
            }catch (Throwable ex) {
                textOutput.setText(ex.getMessage());
            }
        });

        JButton btnGetLastItem = new JButton("getLastItem");
        btnGetLastItem.addActionListener(_ -> {
            try {
                List<Integer> numbers = readNumbers(textNumbers.getText());
                textOutput.setText("getLastItem(numbers): " + lab4.Main.getLastItem(numbers)+"\n");
            }
            catch (Exception ex) {
                textOutput.setText(ex.getMessage() + "\n");
            }

            try {
                List<String> strings = readStrings(textStrings.getText());
                textOutput.append("getLastItem(strings): " + lab4.Main.getLastItem(strings));
            }
            catch (Exception ex) {
                textOutput.append(ex.getMessage());
            }
        });

        JButton btnGetEvenSum = new JButton("getEvenSum");
        btnGetEvenSum.addActionListener(_ -> {
            try{
                Integer[] numbers = readNumbers(textNumbers.getText()).toArray(new Integer[0]);
                textOutput.setText("getEvenSum(numbers): " + lab4.Main.getEvenSum(numbers));
            }catch (Throwable ex) {
                textOutput.setText(ex.getMessage());
            }
        });

        JButton btnGetLinesMap = new JButton("getLinesMap");
        btnGetLinesMap.addActionListener(_ -> {
            try{
                List<String> strings = readStrings(textStrings.getText());
                textOutput.setText("getLinesMap(list2): " + lab4.Main.getLinesMap(strings));
            }catch (Throwable ex) {
                textOutput.setText(ex.getMessage());
            }
        });

        JPanel jpLab4 = new JPanel();
        jpLab4.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        jpLab4.setLayout(new BoxLayout(jpLab4, BoxLayout.Y_AXIS));

        JPanel a = new JPanel();
        a.setLayout(new BoxLayout(a, BoxLayout.X_AXIS));
        JLabel lbl = new JLabel("numbers");
        lbl.setMaximumSize(new Dimension(65,30));
        a.add(lbl);
        textNumbers.setMaximumSize(new Dimension(250,30));
        a.add(textNumbers);

        a.setAlignmentX(Container.LEFT_ALIGNMENT);
        jpLab4.add(a);

        a = new JPanel();
        a.setLayout(new BoxLayout(a, BoxLayout.X_AXIS));
        lbl = new JLabel("strings");
        lbl.setMaximumSize(new Dimension(65,30));
        a.add(lbl);
        textStrings.setMaximumSize(new Dimension(250,30));
        a.add(textStrings);

        a.setAlignmentX(Container.LEFT_ALIGNMENT);
        jpLab4.add(a);

        a = new JPanel();
        a.setLayout(new BoxLayout(a, BoxLayout.X_AXIS));
        a.add(btnGetAvg);
        a.add(btnAddPrfxToUppr);
        a.add(btnGetUnItmsSqrs);
        a.add(btnGetLastItem);
        a.add(btnGetEvenSum);
        a.add(btnGetLinesMap);

        a.setAlignmentX(Container.LEFT_ALIGNMENT);
        jpLab4.add(a);

        textOutput.setLineWrap(true);
        textOutput.setWrapStyleWord(true);
        textOutput.setAlignmentX(Container.LEFT_ALIGNMENT);
        jpLab4.add(textOutput);

        return jpLab4;
    }

    private static List<Integer> readNumbers(String text) {
        text = text.trim();
        if(text.isEmpty())
            throw new RuntimeException("Numbers are empty");
        List<Integer> res;
        try {
            res = Arrays.stream(text.split(",")).map(String::trim)
                    .map(Integer::parseInt).toList();
        } catch (NumberFormatException ex) {
           throw new RuntimeException("Invalid number format: " + ex.getMessage());
        } catch (Throwable ex) {
           throw new RuntimeException(ex.getMessage());
        }
        return res;
    }

    public static List<String> readStrings(String text) {
        text = text.trim();
        if(text.isEmpty())
            throw new RuntimeException("Strings are empty");
        List<String> res;
        try {
            res = Arrays.stream(text.split(",")).map(String::trim).toList();
        } catch (Throwable ex) {
            throw new RuntimeException(ex.getMessage());
        }
        return res;
    }
}
