package edu.jsu.mcis.cs310;

import com.github.cliftonlabs.json_simple.*;
import com.opencsv.*;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;

public class Converter {

    @SuppressWarnings("unchecked")
    public static String csvToJson(String csvString) {

        String result = "{}";

        try {

            /* Parse CSV into rows */
            CSVReader reader = new CSVReader(new StringReader(csvString));
            List<String[]> rows = reader.readAll();
            reader.close();

            if (rows == null || rows.isEmpty()) {
                return result;
            }

            /* Header row */
            String[] headings = rows.get(0);

            JsonObject root = new JsonObject();
            JsonArray prodNums = new JsonArray();
            JsonArray colHeadings = new JsonArray();
            JsonArray data = new JsonArray();

            /* ColHeadings */
            for (String h : headings) {
                colHeadings.add(h);
            }

            /* Data rows */
            for (int i = 1; i < rows.size(); i++) {

                String[] row = rows.get(i);
                if (row == null || row.length < 7) { continue; }

                // ProdNums
                prodNums.add(row[0]);

                // Data (everything except prod num)
                JsonArray record = new JsonArray();
                record.add(row[1]); // Title

                // Season and Episode are integers in JSON
                int season = Integer.parseInt(row[2].trim());
                int episode = Integer.parseInt(row[3].trim()); // handles leading zero
                record.add(season);
                record.add(episode);

                record.add(row[4]); // Stardate
                record.add(row[5]); // OriginalAirdate
                record.add(row[6]); // RemasteredAirdate

                data.add(record);

            }

            root.put("ProdNums", prodNums);
            root.put("ColHeadings", colHeadings);
            root.put("Data", data);

            result = Jsoner.serialize(root);

        }
        catch (Exception e) {
            e.printStackTrace();
        }

        return result.trim();

    }

    @SuppressWarnings("unchecked")
    public static String jsonToCsv(String jsonString) {

        String result = "";

        try {

            JsonObject root = Jsoner.deserialize(jsonString, new JsonObject());

            JsonArray prodNums = (JsonArray) root.get("ProdNums");
            JsonArray colHeadings = (JsonArray) root.get("ColHeadings");
            JsonArray data = (JsonArray) root.get("Data");

            StringWriter sw = new StringWriter();
            CSVWriter writer = new CSVWriter(sw);

            // Header row (quote all fields)
            String[] header = new String[colHeadings.size()];
            for (int i = 0; i < colHeadings.size(); i++) {
                header[i] = String.valueOf(colHeadings.get(i));
            }
            writer.writeNext(header, true);

            // Data rows
            for (int i = 0; i < prodNums.size(); i++) {

                JsonArray record = (JsonArray) data.get(i);

                String[] row = new String[header.length];
                row[0] = String.valueOf(prodNums.get(i));
                row[1] = String.valueOf(record.get(0)); // Title

                int season = ((Number) record.get(1)).intValue();
                int episode = ((Number) record.get(2)).intValue();

                row[2] = String.valueOf(season);
                row[3] = (episode < 10 ? "0" : "") + episode; // leading zero for 1-9

                row[4] = String.valueOf(record.get(3)); // Stardate
                row[5] = String.valueOf(record.get(4)); // OriginalAirdate
                row[6] = String.valueOf(record.get(5)); // RemasteredAirdate

                writer.writeNext(row, true);

            }

            writer.close();
            result = sw.toString();

        }
        catch (Exception e) {
            e.printStackTrace();
        }

        return result.trim();

    }

}
