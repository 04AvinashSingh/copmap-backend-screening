package in.copmap.backend.reporting;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import in.copmap.backend.operation.Operation;
import in.copmap.backend.operation.OperationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
@RequiredArgsConstructor
public class PdfReportService {

    private final OperationRepository operationRepository;

    public byte[] generateOperationReport(Long operationId) throws IOException, DocumentException {
        Operation operation = operationRepository.findById(operationId)
                .orElseThrow(() -> new RuntimeException("Operation not found"));

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, baos);

            document.open();
            Font fontTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
            fontTitle.setSize(18);

            Paragraph title = new Paragraph("Operation Report: " + operation.getTitle(), fontTitle);
            title.setAlignment(Paragraph.ALIGN_CENTER);
            document.add(title);

            Font fontParagraph = FontFactory.getFont(FontFactory.HELVETICA);
            fontParagraph.setSize(12);

            document.add(new Paragraph("Type: " + operation.getType(), fontParagraph));
            document.add(new Paragraph("Status: " + operation.getStatus(), fontParagraph));
            document.add(new Paragraph("Start Time: " + operation.getStartTime(), fontParagraph));
            document.add(new Paragraph("End Time: " + operation.getEndTime(), fontParagraph));
            document.add(new Paragraph("Description: " + operation.getDescription(), fontParagraph));

            document.close();
            return baos.toByteArray();
        }
    }
}
