package nz.ac.vuw.swen301.tuts.log4j;

import java.io.*;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.apache.log4j.*;


/**
 * The purpose of this class is to read and merge financial transactions, and print a summary:
 * - total amount
 * - highest/lowest amount
 * - number of transactions
 *
 * @author jens dietrich
 */


public class MergeTransactions {

    private static final Logger FILE = Logger.getLogger("FILE");
    private static final Logger TRANSACTIONS = Logger.getLogger("TRANSACTIONS");

    static {
        // new layout
        Layout layout = new SimpleLayout();

        // console appender
        ConsoleAppender console = new ConsoleAppender(layout);
        console.setName("CONSOLE");
        console.activateOptions();

        // file appender for FILE logger
        FileAppender file = new FileAppender();
        file.setName("FILEAPP");
        file.setFile("logs.txt");
        file.setAppend(false);
        file.setLayout(layout);
        file.activateOptions();

        // FILE print to console and file
        FILE.removeAllAppenders();
        FILE.addAppender(console);
        FILE.addAppender(file);
        FILE.setAdditivity(false);

        // TRANSACTIONS print to console only
        TRANSACTIONS.removeAllAppenders();
        TRANSACTIONS.addAppender(console);
        TRANSACTIONS.setAdditivity(false);

        // level from system property, default INFO
        Level lvl = Level.toLevel(System.getProperty("logLevel", "INFO"));
        FILE.setLevel(lvl);
        TRANSACTIONS.setLevel(lvl);
    }

    private static DateFormat DATE_FORMAT = new SimpleDateFormat("dd-MM-yyyy");
    private static NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(Locale.getDefault());

    public static void main(String[] args) {
        List<Purchase> transactions = new ArrayList<>();

        readData("transactions1.csv", transactions);
        readData("transactions2.csv", transactions);
        readData("transactions3.csv", transactions);
        readData("transactions4.csv", transactions);

        // INFO LOG LEVEL
        TRANSACTIONS.info(transactions.size() + " transactions imported");
        TRANSACTIONS.info("total value: " + CURRENCY_FORMAT.format(computeTotalValue(transactions)));
        TRANSACTIONS.info("max value: " + CURRENCY_FORMAT.format(computeMaxValue(transactions)));
    }

    private static double computeTotalValue(List<Purchase> transactions) {
        double v = 0.0;
        for (Purchase p : transactions) v += p.getAmount();
        return v;
    }

    private static double computeMaxValue(List<Purchase> transactions) {
        double v = 0.0;
        for (Purchase p : transactions) v = Math.max(v, p.getAmount());
        return v;
    }

    // read transactions from a file, and add them to a list
    private static void readData(String fileName, List<Purchase> transactions) {
        File file = new File(fileName);
        String line = null;

        // INFO LOG LEVEL
        FILE.info("import data from " + fileName);

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(",");
                Purchase purchase = new Purchase(
                        values[0],
                        Double.parseDouble(values[1]),
                        DATE_FORMAT.parse(values[2])
                );
                transactions.add(purchase);
                // DEBUG LOG LEVEL
                FILE.debug("imported transaction " + purchase);
            }
        } catch (FileNotFoundException x) {
            // WARN LOG LEVEL
            FILE.warn("file " + fileName + " does not exist - skip", x);
        } catch (IOException x) {
            // ERROR LOG LEVEL
            FILE.error("problem reading file " + fileName, x);
        } catch (ParseException x) {
            // ERROR LOG LEVEL
            FILE.error("cannot parse date from string: " + line, x);
        } catch (NumberFormatException x) {
            // ERROR LOG LEVEL
            FILE.error("cannot parse double from string: " + line, x);
        } catch (Exception x) {
            // ERROR LOG LEVEL
            FILE.error("exception reading data from file " + fileName + ", line: " + line, x);
        }
    }
}



