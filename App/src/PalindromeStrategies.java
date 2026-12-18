import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Queue;

/** Every palindrome algorithm from UC3 to UC9, each as a PalindromeStrategy. */
public final class PalindromeStrategies {

    private PalindromeStrategies() { }

    public static List<PalindromeStrategy> all() {
        return List.of(
                new ReverseString(),
                new TwoPointer(),
                new StackBased(),
                new QueueAndStack(),
                new DequeBased(),
                new LinkedListBased(),
                new Recursive());
    }

    /** UC3: build the reversed text and compare it with the original. */
    public static class ReverseString implements PalindromeStrategy {
        public String name() { return "Reverse string"; }

        public boolean check(String text) {
            StringBuilder reversed = new StringBuilder(text.length());
            for (int i = text.length() - 1; i >= 0; i--) reversed.append(text.charAt(i));
            return text.contentEquals(reversed);
        }
    }

    /** UC4: compare characters from both ends moving inward. */
    public static class TwoPointer implements PalindromeStrategy {
        public String name() { return "Two pointer"; }

        public boolean check(String text) {
            char[] chars = text.toCharArray();
            int start = 0, end = chars.length - 1;
            while (start < end) {
                if (chars[start++] != chars[end--]) return false;
            }
            return true;
        }
    }

    /** UC5: a stack returns characters in reverse order. */
    public static class StackBased implements PalindromeStrategy {
        public String name() { return "Stack"; }

        public boolean check(String text) {
            Deque<Character> stack = new ArrayDeque<>();      // used as a stack (push/pop)
            for (char c : text.toCharArray()) stack.push(c);
            for (char c : text.toCharArray()) {
                if (c != stack.pop()) return false;
            }
            return true;
        }
    }

    /** UC6: queue gives first-to-last order, stack gives last-to-first; they must match. */
    public static class QueueAndStack implements PalindromeStrategy {
        public String name() { return "Queue + Stack"; }

        public boolean check(String text) {
            Queue<Character> queue = new ArrayDeque<>();
            Deque<Character> stack = new ArrayDeque<>();
            for (char c : text.toCharArray()) {
                queue.add(c);
                stack.push(c);
            }
            while (!queue.isEmpty()) {
                if (!queue.remove().equals(stack.pop())) return false;
            }
            return true;
        }
    }

    /** UC7: take one character off each end of a deque until at most one is left. */
    public static class DequeBased implements PalindromeStrategy {
        public String name() { return "Deque"; }

        public boolean check(String text) {
            Deque<Character> deque = new ArrayDeque<>();
            for (char c : text.toCharArray()) deque.addLast(c);
            while (deque.size() > 1) {
                char front = deque.removeFirst();             // unbox: never compare Character objects with !=
                char rear = deque.removeLast();
                if (front != rear) return false;
            }
            return true;
        }
    }

    /** UC8: singly linked list, find the middle, reverse the second half, compare halves. */
    public static class LinkedListBased implements PalindromeStrategy {
        public String name() { return "Linked list"; }

        private static class Node {
            final char data;
            Node next;
            Node(char data) { this.data = data; }
        }

        public boolean check(String text) {
            if (text.length() < 2) return true;
            Node head = null, tail = null;
            for (char c : text.toCharArray()) {
                Node n = new Node(c);
                if (head == null) head = n; else tail.next = n;
                tail = n;
            }
            Node slow = head, fast = head;                    // find the middle
            while (fast.next != null && fast.next.next != null) {
                slow = slow.next;
                fast = fast.next.next;
            }
            Node second = reverse(slow.next);                 // reverse the second half
            Node first = head;
            while (second != null) {
                if (first.data != second.data) return false;
                first = first.next;
                second = second.next;
            }
            return true;
        }

        private static Node reverse(Node head) {
            Node prev = null;
            while (head != null) {
                Node next = head.next;
                head.next = prev;
                prev = head;
                head = next;
            }
            return prev;
        }
    }

    /** UC9: compare the outer characters, then recurse on what is inside. */
    public static class Recursive implements PalindromeStrategy {
        public String name() { return "Recursive"; }

        public boolean check(String text) {
            return check(text, 0, text.length() - 1);
        }

        private boolean check(String s, int start, int end) {
            if (start >= end) return true;
            if (s.charAt(start) != s.charAt(end)) return false;
            return check(s, start + 1, end - 1);
        }
    }
}
