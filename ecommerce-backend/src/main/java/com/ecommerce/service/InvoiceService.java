package com.ecommerce.service;

import com.ecommerce.entity.Invoice;
import com.ecommerce.entity.Order;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.InvoiceRepository;
import com.ecommerce.repository.OrderRepository;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final OrderRepository orderRepository;

    @Transactional(readOnly = true)
    public Invoice getInvoiceByOrderId(Long orderId) {
        return invoiceRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Hoa don khong ton tai"));
    }

    @Transactional(readOnly = true)
    public byte[] generateInvoicePDF(Long orderId) throws DocumentException, IOException {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Don hang khong ton tai"));

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, baos);
        document.open();

        Font titleFont = new Font(Font.FontFamily.TIMES_ROMAN, 24, Font.BOLD);
        Font infoFont = new Font(Font.FontFamily.TIMES_ROMAN, 12);
        Font sectionFont = new Font(Font.FontFamily.TIMES_ROMAN, 12, Font.BOLD);
        Font totalFont = new Font(Font.FontFamily.TIMES_ROMAN, 14, Font.BOLD);

        Paragraph title = new Paragraph("HOA DON", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        document.add(new Paragraph("E-Commerce Company", infoFont));
        document.add(new Paragraph("Address: 123 Main Street", infoFont));
        document.add(new Paragraph("Phone: 1900-xxxx", infoFont));
        document.add(new Paragraph(" "));

        document.add(new Paragraph("Ma hoa don: " +
                (order.getInvoice() != null ? order.getInvoice().getInvoiceCode() : order.getOrderCode()), infoFont));
        document.add(new Paragraph("Ngay: " +
                DateTimeFormatter.ofPattern("dd/MM/yyyy").format(order.getCreatedAt()), infoFont));
        document.add(new Paragraph(" "));

        document.add(new Paragraph("THONG TIN KHACH HANG", sectionFont));
        document.add(new Paragraph("Ten: " + order.getUser().getFullName(), infoFont));
        document.add(new Paragraph("Dia chi: " + order.getShippingAddress(), infoFont));
        document.add(new Paragraph("So dien thoai: " + order.getShippingPhone(), infoFont));
        document.add(new Paragraph(" "));

        document.add(new Paragraph("CHI TIET DON HANG", sectionFont));

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.addCell("San pham");
        table.addCell("So luong");
        table.addCell("Gia");
        table.addCell("Tong");

        order.getItems().forEach(item -> {
            table.addCell(item.getProductName());
            table.addCell(String.valueOf(item.getQuantity()));
            table.addCell(String.format("%,.0f VND", item.getUnitPrice()));
            table.addCell(String.format("%,.0f VND", item.getTotalPrice()));
        });

        document.add(table);
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Tong tien hang: " + String.format("%,.0f VND", order.getTotalPrice()), infoFont));
        document.add(new Paragraph("Phi van chuyen: " + String.format("%,.0f VND", order.getShippingFee()), infoFont));
        document.add(new Paragraph("TONG CONG: " + String.format("%,.0f VND", order.getFinalPrice()), totalFont));
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Cam on ban da mua hang!", infoFont));

        document.close();
        return baos.toByteArray();
    }
}
