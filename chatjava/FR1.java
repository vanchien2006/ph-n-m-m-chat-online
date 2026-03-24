import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class FR1 extends JFrame {

    JPanel chatPanel = new JPanel();
    JTextField field = new JTextField();
    PrintWriter pw;
    Socket socket;

    public FR1() throws Exception {

        setTitle("FR1");
        setSize(400,500);
        setLayout(new BorderLayout());

        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(chatPanel);

        add(scroll, BorderLayout.CENTER);
        add(field, BorderLayout.SOUTH);

        socket = new Socket("localhost",5000);
        pw = new PrintWriter(socket.getOutputStream(), true);

        BufferedReader br = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

        // Nhận tin
        new Thread(() -> {
            try {
                String msg;
                while((msg = br.readLine()) != null){
                    addBubble(msg, false);
                }
            } catch(Exception e){}
        }).start();

        // Gửi tin
        field.addActionListener(e -> {
            String msg = field.getText();
            addBubble(msg, true);
            pw.println(msg);
            field.setText("");
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    void addBubble(String msg, boolean isMe){

        JPanel wrapper = new JPanel(new FlowLayout(
                isMe ? FlowLayout.RIGHT : FlowLayout.LEFT));

        JLabel label = new JLabel("<html><p style='width:150px'>"+msg+"</p></html>");
        label.setOpaque(true);
        label.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));

        if(isMe){
            label.setBackground(new Color(0,200,0));
            label.setForeground(Color.WHITE);
        }else{
            label.setBackground(Color.WHITE);
            label.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        }

        wrapper.add(label);
        chatPanel.add(wrapper);

        chatPanel.revalidate();
    }

    public static void main(String[] args) throws Exception {
        new FR1();
    }
}