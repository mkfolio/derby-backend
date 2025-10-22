package iosolution.com.derby.service.reporting;

import iosolution.com.derby.dto.ProfitPerFightDTO;
import iosolution.com.derby.entity.Events;
import iosolution.com.derby.entity.reporting.ProfitPerFight;
import iosolution.com.derby.repository.EventsRepository;
import iosolution.com.derby.repository.reporting.ProfitPerFightRepository;
import iosolution.com.derby.repository.reporting.TellerTransactionsRepository;
import net.sf.dynamicreports.jasper.builder.JasperReportBuilder;
import net.sf.dynamicreports.report.base.expression.AbstractValueFormatter;
import net.sf.dynamicreports.report.builder.DynamicReports;
import net.sf.dynamicreports.report.builder.column.Columns;
import net.sf.dynamicreports.report.builder.column.TextColumnBuilder;
import net.sf.dynamicreports.report.builder.component.Components;
import net.sf.dynamicreports.report.builder.datatype.DataTypes;
import net.sf.dynamicreports.report.builder.style.FontBuilder;
import net.sf.dynamicreports.report.builder.style.StyleBuilder;
import net.sf.dynamicreports.report.builder.style.Styles;
import net.sf.dynamicreports.report.constant.HorizontalTextAlignment;
import net.sf.dynamicreports.report.constant.PageType;
import net.sf.dynamicreports.report.definition.ReportParameters;
import net.sf.dynamicreports.report.exception.DRException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static net.sf.dynamicreports.report.builder.DynamicReports.*;

@Service
public class ProfitReportPdfService {

    @Autowired
    private ProfitPerFightRepository profitPerFightRepository;

    @Autowired
    private TellerTransactionsRepository tellerTransactionsRepository;

    @Autowired
    private EventsRepository eventsRepository;

    public byte[] generateProfitPerFightReport(int eventId) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        Events events = eventsRepository.findById(eventId).orElseThrow();

        try {
            List<ProfitPerFight> data = profitPerFightRepository.findAllByEventIdOrderByFightNumberAsc(eventId);

            List<ProfitPerFightDTO> stringData = data.stream()
                    .map(item -> new ProfitPerFightDTO(
                            String.valueOf(item.getFightNumber()),
                            item.getTotalBets(),
                            item.getWinnersProfit(),
                            item.getPlasada(),
                            item.getProfit())
                    )
                    .collect(Collectors.toList());

            FontBuilder boldFont = stl.fontArialBold().setFontSize(12);

            // Define base styles
            StyleBuilder baseTitleStyle = Styles.style()
                    .bold()
                    .setBackgroundColor(new Color(230, 230, 230))
                    .setPadding(20)
                    .setHorizontalTextAlignment(HorizontalTextAlignment.CENTER);

            StyleBuilder columnTitleStyle = Styles.style()
                    .bold()
                    .setBackgroundColor(new Color(230, 230, 230))
                    .setBorder(Styles.penThin())
                    .setHorizontalTextAlignment(HorizontalTextAlignment.CENTER);

            StyleBuilder columnStyle = Styles.style()
                    //.setBorder(Styles.penThin())
                    //.setBackgroundColor(Color.LIGHT_GRAY)
                    .setHorizontalTextAlignment(HorizontalTextAlignment.CENTER);


            StyleBuilder summaryStyle = Styles.style()
                    .bold()
                    .setHorizontalTextAlignment(HorizontalTextAlignment.RIGHT);

            // Define columns
            TextColumnBuilder<String> fightNumberColumn = Columns.column("Fight #", "fightNumber", DataTypes.stringType()).setStyle(columnStyle);
            TextColumnBuilder<BigDecimal> totalBetsColumn = Columns.column("Total Bets", "totalBets", DataTypes.bigDecimalType()).setStyle(columnStyle);
            TextColumnBuilder<BigDecimal> winnersProfit = Columns.column("Winner Profit", "winnersProfit", DataTypes.bigDecimalType()).setStyle(columnStyle);
            TextColumnBuilder<BigDecimal> fightPlasada = Columns.column("plasada %", "plasada", DataTypes.bigDecimalType()).setStyle(columnStyle);
            TextColumnBuilder<BigDecimal> profitColumn = Columns.column("Profit", "profit", DataTypes.bigDecimalType()).setStyle(columnStyle);
            // Transform the integer fightNumber column to a string
            // Create a new column that transforms the fightNumber to a String

            // Create the report
            JasperReportBuilder report = DynamicReports.report();

            report
                    .setPageFormat(PageType.A4)
                    .setColumnTitleStyle(columnTitleStyle)
                    .title(
                            Components.text(events.getEventName()).setStyle(baseTitleStyle.setFontSize(23)),
                            Components.horizontalList(
                                    Components.text("Profit Per Fight Report").setHorizontalTextAlignment(HorizontalTextAlignment.LEFT),
                                    Components.text("Date/Time Report Generated : " + new Date()).setHorizontalTextAlignment(HorizontalTextAlignment.RIGHT)
                            )
                    )
                    .summary(
                            cht.lineChart()
                            //.setTitle("Profit/fight")
                            //.setTitleFont(boldFont)
                            .setCategory(fightNumberColumn)
                            .series(cht.serie(profitColumn))
                            .setShowValues(true)
                            .setValueAxisFormat(cht.axisFormat().setLabel("Profit (Pesos)"))
                            .setCategoryAxisFormat(cht.axisFormat().setLabel("Fight #"))
                    )
                    .columns(fightNumberColumn, totalBetsColumn, winnersProfit, fightPlasada, profitColumn)
                    .subtotalsAtSummary(sbt.sum(winnersProfit).setStyle(columnTitleStyle))
                    .subtotalsAtSummary(sbt.sum(profitColumn).setStyle(columnTitleStyle))
                    .subtotalsAtSummary(sbt.sum(totalBetsColumn).setStyle(columnTitleStyle))
                    .highlightDetailEvenRows()
                    .setDataSource(stringData)
                    .pageFooter(Components.pageXofY().setStyle(Styles.style().setHorizontalTextAlignment(HorizontalTextAlignment.RIGHT).setFontSize(10)))
                    .toPdf(byteArrayOutputStream); // Export to PDF

        } catch (DRException e) {
            e.printStackTrace();
        }

        return byteArrayOutputStream.toByteArray();
    }

    public byte[] generateTellerTransactionPerEvent(int eventId){
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();



        JasperReportBuilder report = DynamicReports.report();



        return byteArrayOutputStream.toByteArray();
    }



}
