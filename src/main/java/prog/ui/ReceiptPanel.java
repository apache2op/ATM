package prog.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import prog.model.Account;
import prog.model.TransactionRecord;
import prog.util.ValidationUtil;

/** Paper receipt showing the latest transactions; supports a print-in reveal animation. */
public class ReceiptPanel extends PaperPanel {

    private static final int LOGICAL_WIDTH = 440;
    private static final int LOGICAL_HEIGHT = 378;

    private final Account account;
    private final List<TransactionRecord> records;
    private final BigDecimal balance;
    private float printProgress = 1f;

    public ReceiptPanel(Account account, List<TransactionRecord> records, BigDecimal balance) {
        this.account = account;
        this.records = records;
        this.balance = balance;
    }

    /** 0 = nothing printed yet, 1 = full receipt visible. */
    public void setPrintProgress(float printProgress) {
        this.printProgress = Math.max(0f, Math.min(1f, printProgress));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        double scale = getWidth() / (double) LOGICAL_WIDTH;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.scale(scale, scale);

        int revealHeight = Math.max(1, Math.round(LOGICAL_HEIGHT * printProgress));
        g2.clipRect(0, 0, LOGICAL_WIDTH, revealHeight);
        paintPaper(g2, LOGICAL_WIDTH, LOGICAL_HEIGHT);

        int left = 26;
        int right = LOGICAL_WIDTH - 34;
        int y = 30;

        g2.setColor(Theme.INK);
        g2.setFont(new Font("Consolas", Font.BOLD, 15));
        drawCentered(g2, "DEV BANK ATM", y, left, right);
        y += 17;

        g2.setFont(new Font("Consolas", Font.PLAIN, 11));
        drawCentered(g2, "MINI STATEMENT", y, left, right);
        y += 15;
        dashedLine(g2, left, right, y);
        y += 16;

        g2.setFont(new Font("Consolas", Font.PLAIN, 10));
        g2.drawString("CARD : " + account.getMaskedCardNumber(), left, y);
        y += 14;
        String printedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        g2.drawString("DATE : " + printedAt, left, y);
        y += 15;
        dashedLine(g2, left, right, y);
        y += 15;

        g2.setFont(new Font("Consolas", Font.BOLD, 10));
        g2.drawString("DATE/TIME", left, y);
        g2.drawString("TYPE", left + 128, y);
        drawRight(g2, "AMOUNT", right, y);
        y += 15;

        g2.setFont(new Font("Consolas", Font.PLAIN, 10));
        if (records.isEmpty()) {
            g2.drawString("No transactions found", left, y);
        } else {
            DateTimeFormatter rowFormat = DateTimeFormatter.ofPattern("dd/MM/yy HH:mm");
            for (TransactionRecord record : records) {
                String date = (record.getDate() == null) ? "--/--/-- --:--" : record.getDate().format(rowFormat);
                g2.drawString(date, left, y);
                g2.drawString(record.getType(), left + 128, y);
                drawRight(g2, ValidationUtil.formatAmount(record.getAmount()), right, y);
                y += 14;
            }
        }

        int footerY = Math.max(y + 12, 300);
        dashedLine(g2, left, right, footerY);
        footerY += 16;
        g2.setFont(new Font("Consolas", Font.BOLD, 11));
        g2.drawString("AVAILABLE BALANCE", left, footerY);
        drawRight(g2, "Rs " + ValidationUtil.formatAmount(balance), right, footerY);

        g2.setFont(new Font("Consolas", Font.PLAIN, 9));
        drawCentered(g2, "*** DEMO SIMULATION - NOT A REAL BANK ***", LOGICAL_HEIGHT - 22, left, right);
        g2.dispose();
    }

    private void dashedLine(Graphics2D g2, int x1, int x2, int y) {
        g2.setColor(new Color(17, 24, 39, 140));
        g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                1f, new float[]{3f, 3f}, 0f));
        g2.drawLine(x1, y, x2, y);
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(Theme.INK);
    }

    private void drawCentered(Graphics2D g2, String text, int y, int left, int right) {
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Theme.INK);
        g2.drawString(text, left + (right - left - fm.stringWidth(text)) / 2, y);
    }

    private void drawRight(Graphics2D g2, String text, int right, int y) {
        g2.setColor(Theme.INK);
        g2.drawString(text, right - g2.getFontMetrics().stringWidth(text), y);
    }
}
