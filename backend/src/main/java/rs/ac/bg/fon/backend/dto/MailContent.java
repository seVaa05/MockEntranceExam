package rs.ac.bg.fon.backend.dto;

public class MailContent {
    private final String subject;
    private final String body;

    public MailContent(String subject, String body) {
        this.subject = subject;
        this.body = body;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }
}
