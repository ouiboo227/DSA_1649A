import bookstore.dsa.*;
import bookstore.model.*;
import bookstore.service.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Optional;

public class GuiApp extends JFrame {
    private final Inventory inventory = new Inventory();
    private final OrderProcessor processor = new OrderProcessor(inventory);

    private final DefaultListModel<String> queueModel = new DefaultListModel<>();
    private final JList<String> queueList = new JList<>(queueModel);

    private final DefaultListModel<String> indexModel = new DefaultListModel<>();
    private final JList<String> indexList = new JList<>(indexModel);

    // ✅ Nhập tay
    private final JTextField tfOrderId = new JTextField();   // bạn sẽ nhập: 3, 1, 2, ...
    private final JTextField tfCustomer = new JTextField();  // để trống
    private final JTextField tfAddress  = new JTextField();  // để trống
    private final JTextField tfSearchId = new JTextField();  // bạn có thể nhập id muốn tìm

    private final JComboBox<String> cbSearchAlgo =
            new JComboBox<>(new String[]{"Binary Search (O(log n))", "Linear Search (O(n))"});

    private final JTextArea log = new JTextArea(6, 40);

    public GuiApp() {
        super("Bookstore DSA Prototype — Manual Order ID (Queue + Sort + Search + Undo)");

        // Seed data (kho)
        inventory.add(new Book("978-0", "Algorithms", "Sedgewick", 45.0, 10));
        inventory.add(new Book("978-1", "Clean Code", "Martin",    39.0, 5));
        inventory.add(new Book("978-2", "Effective Java", "Bloch", 49.0, 8));

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1040, 620); setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(12,12,12,12));
        setContentPane(root);

        // Left: Queue
        JPanel left = new JPanel(new BorderLayout(8,8));
        left.add(new JLabel("Order Queue (FIFO) — Singly Linked List"), BorderLayout.NORTH);
        left.add(new JScrollPane(queueList), BorderLayout.CENTER);
        left.add(buildCreatePanel(), BorderLayout.SOUTH);

        // Center: actions
        JPanel center = new JPanel(new GridLayout(0,1,8,8));
        JButton btnProcess = new JButton("Process Next Order (Confirm + Sort items by Title)");
        JButton btnUndo    = new JButton("Undo Last Confirm (Stack LIFO)");
        center.add(btnProcess);
        center.add(btnUndo);
        center.add(buildSearchPanel());

        // Right: Index (sorted by ID)
        JPanel right = new JPanel(new BorderLayout(8,8));
        right.add(new JLabel("Order Index (sorted by ID)"), BorderLayout.NORTH);
        right.add(new JScrollPane(indexList), BorderLayout.CENTER);

        root.add(left, BorderLayout.WEST);
        root.add(center, BorderLayout.CENTER);
        root.add(right, BorderLayout.EAST);
        root.add(new JScrollPane(log), BorderLayout.SOUTH);

        log.setEditable(false);
        queueList.setVisibleRowCount(12);
        indexList.setVisibleRowCount(12);

        // Events
        btnProcess.addActionListener(e -> {
            Optional<Order> res = processor.processNextOrderByTitle();
            if (res.isPresent()) {
                Order o = res.get();
                appendLog("Processed: " + o.id + " -> status=" + o.status +
                        " | items(sorted): " + OrderProcessor.itemsToString(o));
            } else {
                appendLog("Queue empty.");
            }
            refreshModels();
        });

        btnUndo.addActionListener(e -> {
            boolean ok = processor.undoLastConfirm();
            appendLog(ok ? "Undo last confirm: OK" : "Undo: nothing to undo");
            refreshModels();
        });

        refreshModels();
    }

    private JPanel buildCreatePanel() {
        JPanel p = new JPanel(new BorderLayout(6,6));
        JPanel form = new JPanel(new GridLayout(0,1,4,4));

        form.add(labeled("Order ID:", tfOrderId));
        form.add(labeled("Customer:", tfCustomer));
        form.add(labeled("Address:",  tfAddress));

        JButton btnAdd = new JButton("Enqueue Order");
        btnAdd.addActionListener(e -> {
            String id = tfOrderId.getText().trim();
            String customer = tfCustomer.getText().trim();
            String address = tfAddress.getText().trim();


            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter Order ID");
                return;
            }

            if (!id.matches("\\d+")) { JOptionPane.showMessageDialog(this, "Order ID must be number "); return; }

            if (customer.isEmpty() || address.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter Customer and Address");
                return;
            }

            Order o = new Order(id, customer, address);
            o.items.add(new OrderItem(inventory.get("978-1"), 1));
            o.items.add(new OrderItem(inventory.get("978-2"), 2));
            o.items.add(new OrderItem(inventory.get("978-0"), 1));

            processor.enqueue(o);
            appendLog("Enqueued: " + id + " (" + o.items.size() + " items)");
            refreshModels();

            tfSearchId.setText(id);


            tfOrderId.setText("");
        });

        p.add(form, BorderLayout.CENTER);
        p.add(btnAdd, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildSearchPanel() {
        JPanel p = new JPanel(new BorderLayout(6,6));
        p.setBorder(BorderFactory.createTitledBorder("Search Order by ID"));

        JPanel top = new JPanel(new BorderLayout(6,6));
        top.add(tfSearchId, BorderLayout.CENTER);
        JButton btn = new JButton("Search");
        top.add(btn, BorderLayout.EAST);

        p.add(top, BorderLayout.NORTH);
        p.add(cbSearchAlgo, BorderLayout.CENTER);

        btn.addActionListener(e -> {
            String id = tfSearchId.getText().trim();
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter an Order ID to search");
                return;
            }

            Stats s = new Stats();
            Optional<Order> found;
            if (cbSearchAlgo.getSelectedIndex() == 0) { // Binary
                found = processor.findByIdBinary(id, s);
            } else { // Linear
                found = processor.findByIdLinear(id, s);
            }

            found.ifPresentOrElse(
                    o -> appendLog("Found: " + o.id + " status=" + o.status + " | " + s),
                    () -> appendLog("Not found | " + s)
            );
        });
        return p;
    }

    private JPanel labeled(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(6,6));
        p.add(new JLabel(label), BorderLayout.WEST);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private void refreshModels() {
        queueModel.clear();
        queueModel.addElement("Queue size: " + processor.queueSize() + " (Process to dequeue)");

        indexModel.clear();
        for (Order o : processor.allOrders()) {
            indexModel.addElement(o.id + " | " + o.customerName + " | " + o.status);
        }
    }

    private void appendLog(String s) {
        log.append(s + "\n");
        log.setCaretPosition(log.getDocument().getLength());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GuiApp().setVisible(true));
    }
}
