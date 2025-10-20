import java.util.ArrayList;

public class Stack {
    private ArrayList<Node> elements;

    public Stack() {
        this.elements = new ArrayList<>();
    }

    public void push(Node node) {
        elements.add(node);
    }

    public Node pop() {
        if (isEmpty()) {
            System.out.println("Stack is empty");
            return null;
        }
        return elements.remove(elements.size() - 1);
    }

    public Node peek() {
        if (isEmpty()) {
            System.out.println("Stack is empty");
            return null;
        }
        return elements.get(elements.size() - 1);
    }

    public boolean isEmpty() {
        return elements.isEmpty();
    }
}
