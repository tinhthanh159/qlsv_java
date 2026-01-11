package service;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

public class EmailService {

    private static final String MAIL_HOST = "smtp.gmail.com";
    private static final String MAIL_PORT = "587";
    private static final String MAIL_USERNAME = "tinhdev9@gmail.com";
    private static final String MAIL_PASSWORD = "myeicgsrceafurex"; // App Password

    public void sendWarningEmail(String toAddress, String studentName, String className, double gpa)
            throws MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", MAIL_HOST);
        props.put("mail.smtp.port", MAIL_PORT);
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(MAIL_USERNAME, MAIL_PASSWORD);
            }
        });

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(MAIL_USERNAME));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toAddress));

        String subject = "Cảnh báo học vụ - Lớp " + className;
        message.setSubject(subject, "UTF-8");

        String content = "Chào em " + studentName + ",\n\n"
                + "Đây là thông báo từ hệ thống Quản lý sinh viên.\n"
                + "Kết quả học tập môn " + className + " của em hiện đang ở mức thấp (GPA: " + gpa + "/4.0).\n"
                + "Vui lòng liên hệ với giảng viên để có biện pháp cải thiện kết quả.\n\n"
                + "Trân trọng,\n"
                + "Phòng Đào Tạp";

        message.setText(content, "UTF-8");

        Transport.send(message);
    }
}
