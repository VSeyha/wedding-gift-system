package com.wedding.gift.service;

import com.wedding.gift.constant.WeddingCurrency;
import com.wedding.gift.constant.WeddingGuestType;
import com.wedding.gift.constant.WeddingPaymentMethod;
import com.wedding.gift.entity.WeddingGiftEntry;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class WeddingGiftExportService {

    private static final DateTimeFormatter DISPLAY_DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final WeddingGiftService giftService;

    public WeddingGiftExportService(WeddingGiftService giftService) {
        this.giftService = giftService;
    }

    public byte[] exportToExcel(
            String search,
            WeddingGuestType guestType,
            WeddingCurrency currency,
            WeddingPaymentMethod paymentMethod,
            String guestFrom,
            LocalDate dateFrom,
            LocalDate dateTo
    ) {
        List<WeddingGiftEntry> entries = giftService.findAllForExport(
                search, guestType, currency, paymentMethod, guestFrom, dateFrom, dateTo
        );
        ZoneId zoneId = giftService.getAppZoneId();

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle subtitleStyle = createSubtitleStyle(workbook);
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle textStyle = createTextStyle(workbook);
            CellStyle centerStyle = createCenterStyle(workbook);
            CellStyle usdStyle = createCurrencyStyle(workbook, "$#,##0.00");
            CellStyle khrStyle = createCurrencyStyle(workbook, "#,##0\" ៛\"");
            CellStyle totalLabelStyle = createTotalLabelStyle(workbook);
            CellStyle totalUsdStyle = createTotalCurrencyStyle(workbook, "$#,##0.00");
            CellStyle totalKhrStyle = createTotalCurrencyStyle(workbook, "#,##0\" ៛\"");

            // Calculate separate financial totals (never mix USD and KHR)
            BigDecimal totalUsd = BigDecimal.ZERO;
            BigDecimal totalKhr = BigDecimal.ZERO;
            BigDecimal groomUsd = BigDecimal.ZERO;
            BigDecimal groomKhr = BigDecimal.ZERO;
            BigDecimal brideUsd = BigDecimal.ZERO;
            BigDecimal brideKhr = BigDecimal.ZERO;
            BigDecimal cashUsd = BigDecimal.ZERO;
            BigDecimal cashKhr = BigDecimal.ZERO;
            BigDecimal qrUsd = BigDecimal.ZERO;
            BigDecimal qrKhr = BigDecimal.ZERO;
            long groomCount = 0;
            long brideCount = 0;
            long cashCount = 0;
            long qrCount = 0;

            for (WeddingGiftEntry entry : entries) {
                if (entry.getGuestType() == WeddingGuestType.GROOM) {
                    groomCount++;
                    if (entry.getCurrency() == WeddingCurrency.USD) {
                        groomUsd = groomUsd.add(entry.getAmount());
                    } else {
                        groomKhr = groomKhr.add(entry.getAmount());
                    }
                } else {
                    brideCount++;
                    if (entry.getCurrency() == WeddingCurrency.USD) {
                        brideUsd = brideUsd.add(entry.getAmount());
                    } else {
                        brideKhr = brideKhr.add(entry.getAmount());
                    }
                }

                if (entry.getPaymentMethod() == WeddingPaymentMethod.QR) {
                    qrCount++;
                    if (entry.getCurrency() == WeddingCurrency.USD) {
                        qrUsd = qrUsd.add(entry.getAmount());
                    } else {
                        qrKhr = qrKhr.add(entry.getAmount());
                    }
                } else {
                    cashCount++;
                    if (entry.getCurrency() == WeddingCurrency.USD) {
                        cashUsd = cashUsd.add(entry.getAmount());
                    } else {
                        cashKhr = cashKhr.add(entry.getAmount());
                    }
                }

                if (entry.getCurrency() == WeddingCurrency.USD) {
                    totalUsd = totalUsd.add(entry.getAmount());
                } else {
                    totalKhr = totalKhr.add(entry.getAmount());
                }
            }

            // Sheet 1: Wedding Gifts
            Sheet listSheet = workbook.createSheet("Wedding Gifts");
            Row titleRow = listSheet.createRow(0);
            titleRow.setHeightInPoints(28);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Wedding Gift Report — Vet Seyha & Sar Nary (វ៉េត សីហា & ស ណារី)");
            titleCell.setCellStyle(titleStyle);
            listSheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 8));

            Row metaRow = listSheet.createRow(1);
            Cell metaCell = metaRow.createCell(0);
            metaCell.setCellValue(buildFilterSummary(zoneId, search, guestType, currency, paymentMethod, guestFrom, dateFrom, dateTo));
            metaCell.setCellStyle(subtitleStyle);
            listSheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 8));

            String[] headers = {
                    "No.", "Guest Name", "Guest From", "Guest Type",
                    "Payment Method", "Currency", "Amount", "Registered At", "Updated At"
            };
            Row headerRow = listSheet.createRow(3);
            headerRow.setHeightInPoints(22);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 4;
            int seq = 1;
            for (WeddingGiftEntry entry : entries) {
                Row row = listSheet.createRow(rowIdx++);

                Cell noCell = row.createCell(0);
                noCell.setCellValue(seq++);
                noCell.setCellStyle(centerStyle);

                Cell nameCell = row.createCell(1);
                nameCell.setCellValue(entry.getName());
                nameCell.setCellStyle(textStyle);

                Cell fromCell = row.createCell(2);
                fromCell.setCellValue(entry.getGuestFrom());
                fromCell.setCellStyle(textStyle);

                Cell typeCell = row.createCell(3);
                typeCell.setCellValue(entry.getGuestType() == WeddingGuestType.GROOM ? "Groom Guest" : "Bride Guest");
                typeCell.setCellStyle(centerStyle);

                Cell methodCell = row.createCell(4);
                methodCell.setCellValue(entry.getPaymentMethod() == WeddingPaymentMethod.QR ? "QR" : "Cash");
                methodCell.setCellStyle(centerStyle);

                Cell curCell = row.createCell(5);
                curCell.setCellValue(entry.getCurrency().name());
                curCell.setCellStyle(centerStyle);

                Cell amountCell = row.createCell(6);
                amountCell.setCellValue(entry.getAmount().doubleValue());
                amountCell.setCellStyle(entry.getCurrency() == WeddingCurrency.USD ? usdStyle : khrStyle);

                Cell createdCell = row.createCell(7);
                createdCell.setCellValue(formatTimestamp(entry.getCreatedAt(), zoneId));
                createdCell.setCellStyle(centerStyle);

                Cell updatedCell = row.createCell(8);
                updatedCell.setCellValue(formatTimestamp(entry.getUpdatedAt(), zoneId));
                updatedCell.setCellStyle(centerStyle);
            }

            // Separate Total Rows (USD and KHR are never mixed)
            rowIdx++;
            Row totalUsdRow = listSheet.createRow(rowIdx++);
            Cell usdLabel = totalUsdRow.createCell(5);
            usdLabel.setCellValue("Total USD");
            usdLabel.setCellStyle(totalLabelStyle);
            Cell usdVal = totalUsdRow.createCell(6);
            usdVal.setCellValue(totalUsd.doubleValue());
            usdVal.setCellStyle(totalUsdStyle);

            Row totalKhrRow = listSheet.createRow(rowIdx);
            Cell khrLabel = totalKhrRow.createCell(5);
            khrLabel.setCellValue("Total KHR");
            khrLabel.setCellStyle(totalLabelStyle);
            Cell khrVal = totalKhrRow.createCell(6);
            khrVal.setCellValue(totalKhr.doubleValue());
            khrVal.setCellStyle(totalKhrStyle);

            int[] widths = {8 * 256, 28 * 256, 24 * 256, 15 * 256, 16 * 256, 12 * 256, 18 * 256, 22 * 256, 22 * 256};
            for (int i = 0; i < widths.length; i++) {
                listSheet.setColumnWidth(i, widths[i]);
            }

            // Sheet 2: Financial Summary
            Sheet summarySheet = workbook.createSheet("Financial Summary");
            Row sTitleRow = summarySheet.createRow(0);
            sTitleRow.setHeightInPoints(26);
            Cell sTitle = sTitleRow.createCell(0);
            sTitle.setCellValue("Financial Summary (Separate Currencies)");
            sTitle.setCellStyle(titleStyle);
            summarySheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 2));

            Row sHeader = summarySheet.createRow(2);
            String[] sCols = {"Metric", "Count / Value", "Note"};
            for (int i = 0; i < sCols.length; i++) {
                Cell c = sHeader.createCell(i);
                c.setCellValue(sCols[i]);
                c.setCellStyle(headerStyle);
            }

            addSummaryCountRow(summarySheet, 3, "Total Active Gifts", entries.size(), "All matching active records", textStyle, centerStyle);
            addSummaryCountRow(summarySheet, 4, "Groom Guests", groomCount, "Guest Type = GROOM", textStyle, centerStyle);
            addSummaryCountRow(summarySheet, 5, "Bride Guests", brideCount, "Guest Type = BRIDE", textStyle, centerStyle);
            addSummaryAmountRow(summarySheet, 6, "Total USD ($)", totalUsd, "All matching USD gifts", textStyle, usdStyle);
            addSummaryAmountRow(summarySheet, 7, "  Groom Side USD ($)", groomUsd, "Groom USD gifts", textStyle, usdStyle);
            addSummaryAmountRow(summarySheet, 8, "  Bride Side USD ($)", brideUsd, "Bride USD gifts", textStyle, usdStyle);
            addSummaryAmountRow(summarySheet, 9, "Total KHR (៛)", totalKhr, "All matching KHR gifts", textStyle, khrStyle);
            addSummaryAmountRow(summarySheet, 10, "  Groom Side KHR (៛)", groomKhr, "Groom KHR gifts", textStyle, khrStyle);
            addSummaryAmountRow(summarySheet, 11, "  Bride Side KHR (៛)", brideKhr, "Bride KHR gifts", textStyle, khrStyle);
            addSummaryCountRow(summarySheet, 12, "Cash Gifts", cashCount, "Payment Method = CASH", textStyle, centerStyle);
            addSummaryAmountRow(summarySheet, 13, "  Cash USD ($)", cashUsd, "Cash USD gifts", textStyle, usdStyle);
            addSummaryAmountRow(summarySheet, 14, "  Cash KHR (៛)", cashKhr, "Cash KHR gifts", textStyle, khrStyle);
            addSummaryCountRow(summarySheet, 15, "QR Gifts", qrCount, "Payment Method = QR", textStyle, centerStyle);
            addSummaryAmountRow(summarySheet, 16, "  QR USD ($)", qrUsd, "QR USD gifts", textStyle, usdStyle);
            addSummaryAmountRow(summarySheet, 17, "  QR KHR (៛)", qrKhr, "QR KHR gifts", textStyle, khrStyle);

            summarySheet.setColumnWidth(0, 26 * 256);
            summarySheet.setColumnWidth(1, 20 * 256);
            summarySheet.setColumnWidth(2, 30 * 256);

            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to generate Excel export", ex);
        }
    }

    private void addSummaryCountRow(
            Sheet sheet, int rowNum, String label, long value, String note,
            CellStyle labelStyle, CellStyle valStyle
    ) {
        Row row = sheet.createRow(rowNum);
        Cell c0 = row.createCell(0);
        c0.setCellValue(label);
        c0.setCellStyle(labelStyle);
        Cell c1 = row.createCell(1);
        c1.setCellValue(value);
        c1.setCellStyle(valStyle);
        Cell c2 = row.createCell(2);
        c2.setCellValue(note);
        c2.setCellStyle(labelStyle);
    }

    private void addSummaryAmountRow(
            Sheet sheet, int rowNum, String label, BigDecimal value, String note,
            CellStyle labelStyle, CellStyle amountStyle
    ) {
        Row row = sheet.createRow(rowNum);
        Cell c0 = row.createCell(0);
        c0.setCellValue(label);
        c0.setCellStyle(labelStyle);
        Cell c1 = row.createCell(1);
        c1.setCellValue(value.doubleValue());
        c1.setCellStyle(amountStyle);
        Cell c2 = row.createCell(2);
        c2.setCellValue(note);
        c2.setCellStyle(labelStyle);
    }

    private String buildFilterSummary(
            ZoneId zoneId,
            String search,
            WeddingGuestType guestType,
            WeddingCurrency currency,
            WeddingPaymentMethod paymentMethod,
            String guestFrom,
            LocalDate dateFrom,
            LocalDate dateTo
    ) {
        StringBuilder sb = new StringBuilder("Exported: ")
                .append(OffsetDateTime.now(zoneId).format(DISPLAY_DATE_TIME));
        if (guestType != null) sb.append(" | Guest Type: ").append(guestType.name());
        if (currency != null) sb.append(" | Currency: ").append(currency.name());
        if (paymentMethod != null) sb.append(" | Payment: ").append(paymentMethod.name());
        if (guestFrom != null && !guestFrom.isBlank()) sb.append(" | Location: ").append(guestFrom.trim());
        if (search != null && !search.isBlank()) sb.append(" | Name: ").append(search.trim());
        if (dateFrom != null) sb.append(" | From: ").append(dateFrom);
        if (dateTo != null) sb.append(" | To: ").append(dateTo);
        return sb.toString();
    }

    private String formatTimestamp(OffsetDateTime dt, ZoneId zoneId) {
        if (dt == null) return "";
        return dt.atZoneSameInstant(zoneId).format(DISPLAY_DATE_TIME);
    }

    private CellStyle createTitleStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        font.setColor(IndexedColors.DARK_RED.getIndex());
        style.setFont(font);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private CellStyle createSubtitleStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setItalic(true);
        font.setFontHeightInPoints((short) 10);
        font.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
        style.setFont(font);
        return style;
    }

    private CellStyle createHeaderStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_RED.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        applyThinBorders(style);
        return style;
    }

    private CellStyle createTextStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        applyThinBorders(style);
        return style;
    }

    private CellStyle createCenterStyle(Workbook wb) {
        CellStyle style = createTextStyle(wb);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle createCurrencyStyle(Workbook wb, String format) {
        CellStyle style = createTextStyle(wb);
        style.setAlignment(HorizontalAlignment.RIGHT);
        DataFormat df = wb.createDataFormat();
        style.setDataFormat(df.getFormat(format));
        return style;
    }

    private CellStyle createTotalLabelStyle(Workbook wb) {
        CellStyle style = createTextStyle(wb);
        Font font = wb.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.RIGHT);
        style.setFillForegroundColor(IndexedColors.LEMON_CHIFFON.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private CellStyle createTotalCurrencyStyle(Workbook wb, String format) {
        CellStyle style = createCurrencyStyle(wb, format);
        Font font = wb.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.LEMON_CHIFFON.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private void applyThinBorders(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }
}
