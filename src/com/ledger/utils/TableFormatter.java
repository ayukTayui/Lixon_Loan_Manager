package com.ledger.utils;

import java.util.ArrayList;
import java.util.List;

    /**
     * Utility class for formatting data as tables in console output.
     * Creates nicely formatted ASCII tables with borders.
     */
    public class TableFormatter {

        private List<String> headers;
        private List<List<String>> rows;
        private List<Integer> columnWidths;
        private String title;

        /**
         * Creates a new table formatter
         */
        public TableFormatter() {
            this.headers = new ArrayList<>();
            this.rows = new ArrayList<>();
            this.columnWidths = new ArrayList<>();
        }

        /**
         * Sets the table title
         */
        public TableFormatter setTitle(String title) {
            this.title = title;
            return this;
        }

        /**
         * Sets column headers
         */
        public TableFormatter setHeaders(String... headers) {
            this.headers = new ArrayList<>();
            for (String header : headers) {
                this.headers.add(header);
                this.columnWidths.add(header.length());
            }
            return this;
        }

        /**
         * Adds a row to the table
         */
        public TableFormatter addRow(Object... values) {
            List<String> row = new ArrayList<>();

            for (int i = 0; i < values.length && i < headers.size(); i++) {
                String value = values[i] != null ? values[i].toString() : "N/A";
                row.add(value);

                // Update column width if needed
                if (value.length() > columnWidths.get(i)) {
                    columnWidths.set(i, value.length());
                }
            }

            rows.add(row);
            return this;
        }

        /**
         * Builds and returns the formatted table as string
         */
        public String build() {
            StringBuilder sb = new StringBuilder();

            // Calculate total width
            int totalWidth = columnWidths.stream().mapToInt(Integer::intValue).sum()
                    + (columnWidths.size() * 3) + 1;

            // Title if present
            if (title != null && !title.isEmpty()) {
                sb.append(createLine('═', totalWidth)).append("\n");
                sb.append("║ ").append(centerText(title, totalWidth - 4)).append(" ║\n");
            }

            // Top border
            sb.append(createLine('═', totalWidth)).append("\n");

            // Headers
            sb.append("║");
            for (int i = 0; i < headers.size(); i++) {
                sb.append(" ");
                sb.append(padRight(headers.get(i), columnWidths.get(i)));
                sb.append(" ║");
            }
            sb.append("\n");

            // Header separator
            sb.append(createLine('═', totalWidth)).append("\n");

            // Rows
            for (List<String> row : rows) {
                sb.append("║");
                for (int i = 0; i < row.size(); i++) {
                    sb.append(" ");
                    sb.append(padRight(row.get(i), columnWidths.get(i)));
                    sb.append(" ║");
                }
                sb.append("\n");
            }

            // Bottom border
            sb.append(createLine('═', totalWidth)).append("\n");

            return sb.toString();
        }

        /**
         * Prints the table to console
         */
        public void print() {
            System.out.println(build());
        }

        /**
         * Creates a horizontal line
         */
        private String createLine(char character, int width) {
            return String.valueOf(character).repeat(Math.max(0, width));
        }

        /**
         * Pads text to the right with spaces
         */
        private String padRight(String text, int width) {
            if (text.length() >= width) {
                return text.substring(0, width);
            }
            return text + " ".repeat(width - text.length());
        }

        /**
         * Centers text within given width
         */
        private String centerText(String text, int width) {
            if (text.length() >= width) {
                return text.substring(0, width);
            }

            int leftPadding = (width - text.length()) / 2;
            int rightPadding = width - text.length() - leftPadding;

            return " ".repeat(leftPadding) + text + " ".repeat(rightPadding);
        }

        /**
         * Creates a simple table quickly
         */
        public static String createSimpleTable(String title, String[] headers, List<String[]> data) {
            TableFormatter formatter = new TableFormatter()
                    .setTitle(title)
                    .setHeaders(headers);

            for (String[] row : data) {
                formatter.addRow((Object[]) row);
            }

            return formatter.build();
        }
}
