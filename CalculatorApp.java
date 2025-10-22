import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CalculatorApp extends JFrame {
    private JTextField displayField;
    private String currentInput = "";
    private double operand1 = 0;
    private String operator = "";
    private boolean startNewInput = true;

    public CalculatorApp() {
        setTitle("Java Swing Calculator");
        setSize(350, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Display setup
        displayField = new JTextField("0");
        displayField.setFont(new Font("Arial", Font.BOLD, 36));
        displayField.setEditable(false);
        displayField.setHorizontalAlignment(JTextField.RIGHT);
        displayField.setBackground(Color.WHITE);
        displayField.setPreferredSize(new Dimension(350, 70));
        add(displayField, BorderLayout.NORTH);

        // Buttons panel
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new GridLayout(5, 4, 5,5)); // 5 rows, 4 cols, gaps 5px
        String[] buttonLabels = {
            "C", "←", "%", "/",
            "7", "8", "9", "*",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "±", "0", ".", "="
        };

        for (String text : buttonLabels) {
            JButton button = new JButton(text);
            button.setFont(new Font("Arial", Font.BOLD, 24));
            button.addActionListener(new ButtonClickListener());
            buttonsPanel.add(button);
        }

        add(buttonsPanel, BorderLayout.CENTER);
    }

    private void resetCalculator() {
        currentInput = "";
        operand1 = 0;
        operator = "";
        startNewInput = true;
        displayField.setText("0");
    }

    private void deleteLastChar() {
        if (currentInput.length() > 0) {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
            if (currentInput.equals("")) {
                currentInput = "0";
            }
            displayField.setText(currentInput);
        }
    }

    private void inputDigit(String digit) {
        if (startNewInput) {
            currentInput = digit.equals(".") ? "0." : digit; // Allow decimal from start
            startNewInput = false;
        } else {
            if (digit.equals(".") && currentInput.contains(".")) {
                // Ignore multiple decimals
                return;
            }
            if (currentInput.equals("0") && !digit.equals(".")) {
                currentInput = digit;
            } else {
                currentInput += digit;
            }
        }
        displayField.setText(currentInput);
    }

    private void toggleSign() {
        if (currentInput.equals("0") || currentInput.equals("")) {
            return;
        }
        if (currentInput.startsWith("-")) {
            currentInput = currentInput.substring(1);
        } else {
            currentInput = "-" + currentInput;
        }
        displayField.setText(currentInput);
    }

    private void inputOperator(String op) {
        try {
            double currValue = Double.parseDouble(currentInput);
            if (!operator.equals("")) {
                operand1 = calculate(operand1, currValue, operator);
                displayField.setText(Double.toString(operand1));
            } else {
                operand1 = currValue;
            }
        } catch (NumberFormatException e) {
            displayField.setText("Error");
            return;
        }
        operator = op;
        startNewInput = true;
    }

    private void calculateResult() {
        if (operator.equals("")) {
            return; // No calculation to do
        }
        try {
            double currValue = Double.parseDouble(currentInput);
            operand1 = calculate(operand1, currValue, operator);
            displayField.setText(Double.toString(operand1));
            operator = "";
            startNewInput = true;
            currentInput = Double.toString(operand1);
        } catch (NumberFormatException e) {
            displayField.setText("Error");
        }
    }

    private double calculate(double op1, double op2, String op) {
        switch (op) {
            case "+":
                return op1 + op2;
            case "-":
                return op1 - op2;
            case "*":
                return op1 * op2;
            case "/":
                if (op2 == 0) {
                    JOptionPane.showMessageDialog(this, "Cannot divide by zero", "Error", JOptionPane.ERROR_MESSAGE);
                    resetCalculator();
                    return 0;
                }
                return op1 / op2;
            case "%":
                return op1 % op2;
            default:
                return op2;
        }
    }

    private class ButtonClickListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent event) {
            String command = ((JButton) event.getSource()).getText();

            switch (command) {
                case "C":
                    resetCalculator();
                    break;
                case "←":
                    deleteLastChar();
                    break;
                case "+":
                case "-":
                case "*":
                case "/":
                case "%":
                    inputOperator(command);
                    break;
                case "=":
                    calculateResult();
                    break;
                case ".":
                    inputDigit(".");
                    break;
                case "±":
                    toggleSign();
                    break;
                default:
                    if ("0123456789".contains(command)) {
                        inputDigit(command);
                    }
                    break;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CalculatorApp calculator = new CalculatorApp();
            calculator.setVisible(true);
        });
    }
}
