package d05;

import java.util.*;
import java.util.function.Function;

public class p02 {
    interface ButtonFunction extends Function<String, String> {}
    void main() {
        String input = "[1->9] [*7] [oct] [0->9] [3] [bksp] [*9] [/2] [6]";
        String[] buttons = input.split(" ");
        List<ButtonFunction> buttonFunctions = parse(buttons);
        Set<String> possibleNumber = searchPossibleNumber(buttonFunctions);

        long res = 0;
        for (String s : possibleNumber) {
            res += Integer.parseInt(s);
        }
        System.out.println(res);
    }

    Set<String> searchPossibleNumber(List<ButtonFunction> buttonFunctions) {
        Set<String> possibleNumber = new HashSet<>();
        Queue<String> numbersToTest = new ArrayDeque<>();
        numbersToTest.add("0");
        while (!numbersToTest.isEmpty()) {
            String number = numbersToTest.poll();
            for (ButtonFunction buttonFunction : buttonFunctions) {
                String newNumber = buttonFunction.apply(number);
                if (newNumber.length() <= 4) {
                    if (!possibleNumber.contains(newNumber)) {
                        numbersToTest.add(newNumber);
                        possibleNumber.add(newNumber);
                    }
                }
            }
        }

        return possibleNumber;
    }

    List<ButtonFunction> parse(String[] buttons) {
        List<ButtonFunction> buttonFunctions = new ArrayList<>();
        for (String button : buttons) {
            if (button.contains("*")) {
                char buttonNumber = button.charAt(button.indexOf('*') + 1);
                ButtonFunction buttonFunction = s -> multiply(s, buttonNumber);
                buttonFunctions.add(buttonFunction);
            } else if (button.contains("/")) {
                char buttonNumber = button.charAt(button.indexOf('/') + 1);
                ButtonFunction buttonFunction = s -> divide(s, buttonNumber);
                buttonFunctions.add(buttonFunction);
            } else if (button.contains("->")) {
                char buttonNumber1 = button.charAt(button.indexOf('-') - 1);
                char buttonNumber2 = button.charAt(button.indexOf('>') + 1);
                ButtonFunction buttonFunction = s -> replace(s, buttonNumber1, buttonNumber2);
                buttonFunctions.add(buttonFunction);
            } else if (button.contains("oct")) {
                buttonFunctions.add(s -> oct(s));
            } else if (button.contains("bksp")) {
                buttonFunctions.add(s -> bksp(s));
            } else {
                // concat
                char buttonNumber = button.charAt(button.indexOf('[') + 1);
                buttonFunctions.add(s -> concat(s, buttonNumber));
            }
        }
        return buttonFunctions;
    }

    String concat(String input, char buttonNumber) {
        if (input.equals("0")) {
            return String.valueOf(buttonNumber);
        }
        return input + buttonNumber;
    }

    String multiply(String input, char buttonNumber) {
        Long inputLong = Long.parseLong(input);
        Long buttonLong = Long.parseLong(String.valueOf(buttonNumber));
        long res = inputLong * buttonLong;
        return Long.toString(res);
    }

    String divide(String input, char buttonNumber) {
        Long inputLong = Long.parseLong(input);
        Long buttonLong = Long.parseLong(String.valueOf(buttonNumber));
        long res = inputLong / buttonLong;
        return Long.toString(res);
    }

    String replace(String input, char buttonNumber1, char buttonNumber2) {
        return input.replace(buttonNumber1, buttonNumber2);
    }

    String oct(String input) {
        return Integer.toOctalString(Integer.parseInt(input));
    }

    String bksp(String input) {
        int number = Integer.parseInt(input);
        return Integer.toString(number / 10);
    }
}
