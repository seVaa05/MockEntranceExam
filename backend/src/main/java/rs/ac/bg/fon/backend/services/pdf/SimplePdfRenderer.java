package rs.ac.bg.fon.backend.services.pdf;

import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class SimplePdfRenderer {

    public byte[] renderLines(List<String> lines, int fontSize) {
        String contentStream = buildContentStream(lines, fontSize);
        List<String> objects = new ArrayList<>();
        objects.add("<< /Type /Catalog /Pages 2 0 R >>");
        objects.add("<< /Type /Pages /Kids [3 0 R] /Count 1 >>");
        objects.add("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                + "/Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>");
        objects.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>");
        objects.add("<< /Length " + contentStream.getBytes(StandardCharsets.UTF_8).length + " >>\n"
                + "stream\n" + contentStream + "endstream");

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        write(output, "%PDF-1.4\n");

        List<Integer> offsets = new ArrayList<>();
        offsets.add(0);
        for (int index = 0; index < objects.size(); index++) {
            offsets.add(output.size());
            write(output, (index + 1) + " 0 obj\n");
            write(output, objects.get(index));
            write(output, "\nendobj\n");
        }

        int xrefOffset = output.size();
        write(output, "xref\n");
        write(output, "0 " + (objects.size() + 1) + "\n");
        write(output, "0000000000 65535 f \n");
        for (int index = 1; index < offsets.size(); index++) {
            write(output, String.format("%010d 00000 n \n", offsets.get(index)));
        }
        write(output, "trailer\n");
        write(output, "<< /Size " + (objects.size() + 1) + " /Root 1 0 R >>\n");
        write(output, "startxref\n");
        write(output, String.valueOf(xrefOffset));
        write(output, "\n%%EOF");

        return output.toByteArray();
    }

    private String buildContentStream(List<String> lines, int fontSize) {
        StringBuilder content = new StringBuilder();
        content.append("BT\n/F1 ").append(fontSize).append(" Tf\n50 790 Td\n14 TL\n");
        for (String line : lines) {
            content.append("(").append(escapePdfText(line)).append(") Tj\nT*\n");
        }
        content.append("ET\n");
        return content.toString();
    }

    private String escapePdfText(String text) {
        return text.chars()
                .map(character -> character >= 32 && character <= 126 ? character : '?')
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString()
                .replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)");
    }

    private void write(ByteArrayOutputStream output, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        output.write(bytes, 0, bytes.length);
    }
}
