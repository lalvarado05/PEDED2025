
// Nota: Documentacion  sobre Caso de estudio 1
// https://docs.google.com/document/d/1QYuYu1_DX5g57qWsO4plt-fLXZNq-T_0YiaxZhKU3AQ

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class App {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        int option;

        do {
            System.out.println("\n========================================");
            System.out.println("   ARITHMETIC EXPRESSION EVALUATOR");
            System.out.println("========================================");
            System.out.println("1. Input your own Infix expression");
            System.out.println("2. Input your own Postfix expression");
            System.out.println("3. Preset Example 1: ( 3 + 5 ) * 2 - 8 / 4");
            System.out.println("4. Preset Example 2: ( 3 + 5 * ( 8 * 9 + 2 ) ) * 2 - ( 8 * 10 / 4 )");
            System.out.println("5. Preset Example 3: 10 + 20 * 3 ^ 2 - 8 / 4");
            System.out.println("0. Exit");
            System.out.println("========================================");
            System.out.print("Select an option: ");

            option = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (option) {
                case 1:
                    handleCustomInfix(scanner);
                    break;
                case 2:
                    handleCustomPostfix(scanner);
                    break;
                case 3:
                    handlePresetExample("( 3 + 5 ) * 2 - 8 / 4");
                    break;
                case 4:
                    handlePresetExample("( 3 + 5 * ( 8 * 9 + 2 ) ) * 2 - ( 8 * 10 / 4 )");
                    break;
                case 5:
                    handlePresetExample("10 + 20 * 3 ^ 2 - 8 / 4");
                    break;
                case 0:
                    System.out.println("\nThank you for using the Arithmetic Expression Evaluator!");
                    break;
                default:
                    System.out.println("\nInvalid option. Please try again.");
            }
        } while (option != 0);

        scanner.close();
    }

    private static void handleCustomInfix(Scanner scanner) {
        System.out.println("\n--- Custom Infix Expression ---");
        System.out.println("Note: Separate tokens with spaces. Example: ( 3 + 5 ) * 2");
        System.out.print("Enter your infix expression: ");
        String infixExpression = scanner.nextLine();

        String postfixExpression = infixToPostFix(infixExpression);
        int result = evaluatePostfix(postfixExpression);

        System.out.println("\nResults:");
        System.out.println("Infix Expression:    " + infixExpression);
        System.out.println("Postfix Expression:  " + postfixExpression);
        System.out.println("Evaluated Result:    " + result);
    }

    private static void handleCustomPostfix(Scanner scanner) {
        System.out.println("\n--- Custom Postfix Expression ---");
        System.out.println("Note: Separate tokens with spaces. Example: 3 5 + 2 *");
        System.out.print("Enter your postfix expression: ");
        String postfixExpression = scanner.nextLine();

        int result = evaluatePostfix(postfixExpression);

        System.out.println("\nResults:");
        System.out.println("Postfix Expression:  " + postfixExpression);
        System.out.println("Evaluated Result:    " + result);
    }

    private static void handlePresetExample(String infixExpression) {
        System.out.println("\n--- Preset Example ---");
        String postfixExpression = infixToPostFix(infixExpression);
        int result = evaluatePostfix(postfixExpression);

        System.out.println("Infix Expression:    " + infixExpression);
        System.out.println("Postfix Expression:  " + postfixExpression);
        System.out.println("Evaluated Result:    " + result);
    }

    //Por simplicidad, los operandos y operadores en la expresion infija estan separados por espacios
    //Ejemplo: "3 + 5 * 2 - 8 / 4" o "( 3 + 5 ) * 2"
    // Esto facilita el parseo de la expresion para fines investigativos.
    public static String infixToPostFix(String infix) {
        Stack operatorStack = new Stack();
        ArrayList<String> outputList = new ArrayList<>();

        String[] tokens = infix.split(" ");

        for(String currentToken : tokens) {
            if(isOpeningParenthesis(currentToken)) {
                // Tenemos que llevar un orden de los paréntesis
                operatorStack.push(new Node(currentToken));
            } else if(isClosingParenthesis(currentToken)) {
                // Pop operators hasta encontrar el paréntesis de apertura correspondiente
                while(!operatorStack.isEmpty() && !isOpeningParenthesis(operatorStack.peek().getData())) {
                    outputList.add(operatorStack.pop().getData());
                }
                // Se elimina el paréntesis de apertura
                if(!operatorStack.isEmpty()) {
                    operatorStack.pop();
                }
            } else if(isOperator(currentToken)) {
                // Pop operators con mayor o igual precedencia
                while(!operatorStack.isEmpty() &&
                      !isOpeningParenthesis(operatorStack.peek().getData()) &&
                      precedence(operatorStack.peek().getData()) >= precedence(currentToken)) {
                    outputList.add(operatorStack.pop().getData());
                }
                operatorStack.push(new Node(currentToken));
            } else {
                // It's an operand
                outputList.add(currentToken);
            }
        }

        // Pop los operadores restantes
        while (!operatorStack.isEmpty()) {
            outputList.add(operatorStack.pop().getData());
        }

        // Construir la cadena de salida desde la lista (mantiene el orden correcto)
        StringBuilder result = new StringBuilder();
        for(int i = 0; i < outputList.size(); i++) {
            if(i > 0) {
                result.append(" ");
            }
            result.append(outputList.get(i));
        }

        return result.toString();
    }

    public static boolean isOpeningParenthesis(String token) {
        return List.of("(", "[", "{").contains(token);
    }

    public static boolean isClosingParenthesis(String token) {
        return List.of(")", "]", "}").contains(token);
    }

    public static boolean isOperator(String operator) {
        return List.of("+", "-", "*", "/", "^").contains(operator);
    }

    public static int precedence(String operator) {
        return switch (operator) {
            case "+", "-" -> 1;
            case "*", "/" -> 2;
            case "^" -> 3;
            default -> 4;
        };
    }

    public static boolean hasLowerPrecedence(String op1, String op2) {
        return precedence(op1) < precedence(op2);
    }

    private static boolean isNumeric(String str) {
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static int evaluatePostfix(String postfix) {
        Stack stack = new Stack();
        String[] separatedTokens = postfix.split(" ");
        for (String token : separatedTokens) {
            if (isNumeric(token)) {
                stack.push(new Node(token));
            } else { // operator
                int b = Integer.parseInt(stack.pop().getData());
                int a = Integer.parseInt(stack.pop().getData());
                int result = switch (token.charAt(0)) {
                    case '+' -> a + b;
                    case '-' -> a - b;
                    case '*' -> a * b;
                    case '/' -> a / b;
                    case '^' -> (int) Math.pow(a, b);
                    default -> 0;
                };
                stack.push(new Node(String.valueOf(result)));
            }
        }

        return Integer.parseInt(stack.pop().getData());
    }
}