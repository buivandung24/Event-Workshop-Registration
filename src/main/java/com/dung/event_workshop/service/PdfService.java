package com.dung.event_workshop.service;

import com.dung.event_workshop.entity.Registration;
import com.dung.event_workshop.entity.Session;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class PdfService {

    // Màu chủ đạo
    private static final DeviceRgb COLOR_PRIMARY    = new DeviceRgb(13, 110, 253);   // Bootstrap blue
    private static final DeviceRgb COLOR_SUCCESS    = new DeviceRgb(25, 135, 84);    // Bootstrap green
    private static final DeviceRgb COLOR_LIGHT_GRAY = new DeviceRgb(248, 249, 250);
    private static final DeviceRgb COLOR_DARK       = new DeviceRgb(33, 37, 41);
    private static final DeviceRgb COLOR_MUTED      = new DeviceRgb(108, 117, 125);

    /**
     * Generate badge PDF cho một Registration.
     * @return byte[] nội dung file PDF
     */
    public byte[] generateBadge(Registration registration) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        PdfWriter   writer   = new PdfWriter(baos);
        PdfDocument pdfDoc   = new PdfDocument(writer);
        // Khổ A5 ngang — vừa tầm badge sự kiện
        Document    document = new Document(pdfDoc, PageSize.A5.rotate());
        document.setMargins(28, 36, 28, 36);

        // ── HEADER ──────────────────────────────────────────────
        Table header = new Table(UnitValue.createPercentArray(new float[]{1}))
                .setWidth(UnitValue.createPercentValue(100));

        Cell headerCell = new Cell()
                .setBackgroundColor(COLOR_PRIMARY)
                .setBorder(Border.NO_BORDER)
                .setPadding(14)
                .setTextAlignment(TextAlignment.CENTER);

        headerCell.add(new Paragraph("EVENT WORKSHOP 2026")
                .setFontColor(ColorConstants.WHITE)
                .setFontSize(20)
                .setBold()
                .setMarginBottom(2));

        headerCell.add(new Paragraph("15 tháng 4 năm 2026  •  Hội trường A & B")
                .setFontColor(new DeviceRgb(200, 220, 255))
                .setFontSize(10)
                .setMarginBottom(0));

        header.addCell(headerCell);
        document.add(header);

        // ── TRACK BADGE ─────────────────────────────────────────
        boolean isTech = "TECHNICAL".equals(registration.getTrackChosen());
        DeviceRgb trackColor = isTech ? COLOR_PRIMARY : COLOR_SUCCESS;
        String    trackLabel = isTech ? "TECHNICAL TRACK" : "MANAGEMENT TRACK";

        Table trackTable = new Table(UnitValue.createPercentArray(new float[]{1}))
                .setWidth(UnitValue.createPercentValue(100));

        Cell trackCell = new Cell()
                .setBackgroundColor(trackColor)
                .setBorder(Border.NO_BORDER)
                .setPaddingTop(4).setPaddingBottom(4)
                .setTextAlignment(TextAlignment.CENTER);

        trackCell.add(new Paragraph(trackLabel)
                .setFontColor(ColorConstants.WHITE)
                .setFontSize(11)
                .setBold()
                .setMarginBottom(0));

        trackTable.addCell(trackCell);
        document.add(trackTable);

        // ── THÔNG TIN NGƯỜI DÙNG ────────────────────────────────
        Table infoTable = new Table(UnitValue.createPercentArray(new float[]{1}))
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginTop(16);

        Cell infoCell = new Cell()
                .setBackgroundColor(COLOR_LIGHT_GRAY)
                .setBorder(new SolidBorder(new DeviceRgb(222, 226, 230), 0.5f))
                .setPadding(16)
                .setTextAlignment(TextAlignment.CENTER);

        infoCell.add(new Paragraph(registration.getUser().getFullName())
                .setFontColor(COLOR_DARK)
                .setFontSize(22)
                .setBold()
                .setMarginBottom(4));

        infoCell.add(new Paragraph(registration.getUser().getProfessionalTitle())
                .setFontColor(COLOR_MUTED)
                .setFontSize(12)
                .setMarginBottom(2));

        infoCell.add(new Paragraph(registration.getUser().getCompanyName())
                .setFontColor(COLOR_MUTED)
                .setFontSize(12)
                .setMarginBottom(0));

        infoTable.addCell(infoCell);
        document.add(infoTable);

        // ── SESSIONS ────────────────────────────────────────────
        if (registration.getSessions() != null && !registration.getSessions().isEmpty()) {
            document.add(new Paragraph("Sessions đã đăng ký")
                    .setFontColor(COLOR_DARK)
                    .setFontSize(11)
                    .setBold()
                    .setMarginTop(14)
                    .setMarginBottom(6));

            Table sessTable = new Table(UnitValue.createPercentArray(new float[]{3, 2, 2}))
                    .setWidth(UnitValue.createPercentValue(100));

            // Header row
            for (String col : new String[]{"Tên session", "Thời gian", "Phòng / Diễn giả"}) {
                sessTable.addHeaderCell(
                    new Cell()
                        .setBackgroundColor(COLOR_PRIMARY)
                        .setBorder(Border.NO_BORDER)
                        .setPadding(6)
                        .add(new Paragraph(col)
                            .setFontColor(ColorConstants.WHITE)
                            .setFontSize(9)
                            .setBold()
                            .setMarginBottom(0))
                );
            }

            // Data rows
            DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");
            boolean odd = true;
            for (Session s : registration.getSessions()) {
                DeviceRgb rowBg = odd ? (DeviceRgb) ColorConstants.WHITE : COLOR_LIGHT_GRAY;
                String timeStr  = s.getStartTime().format(timeFmt)
                                  + " – " + s.getEndTime().format(timeFmt);
                String roomStr  = "Phòng " + s.getRoomNumber()
                                  + "\n" + s.getSpeakerName();

                for (String text : new String[]{s.getTitle(), timeStr, roomStr}) {
                    sessTable.addCell(
                        new Cell()
                            .setBackgroundColor(rowBg)
                            .setBorder(new SolidBorder(new DeviceRgb(222, 226, 230), 0.3f))
                            .setPadding(5)
                            .add(new Paragraph(text)
                                .setFontColor(COLOR_DARK)
                                .setFontSize(9)
                                .setMarginBottom(0))
                    );
                }
                odd = !odd;
            }
            document.add(sessTable);
        }

        // ── FOOTER ──────────────────────────────────────────────
        DateTimeFormatter dtFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String regInfo = "Mã đăng ký: #" + registration.getId()
                       + "   •   Ngày đăng ký: "
                       + registration.getRegistrationDate().format(dtFmt)
                       + "   •   " + registration.getUser().getEmail();

        document.add(new Paragraph(regInfo)
                .setFontColor(COLOR_MUTED)
                .setFontSize(8)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(14)
                .setBorderTop(new SolidBorder(new DeviceRgb(222, 226, 230), 0.5f))
                .setPaddingTop(6));

        document.close();
        return baos.toByteArray();
    }
}