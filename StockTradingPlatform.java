import java.util.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

// ================== Stock class ==================
class Stock {
    private String symbol;
    private String name;
    private double price;

    public Stock(String symbol, String name, double price) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
    }

    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    // simulate random market fluctuation (-5% to +5%)
    public void fluctuatePrice() {
        double changePercent = (Math.random() * 10) - 5; // -5 to +5
        price = price + (price * changePercent / 100);
        if (price < 1) price = 1; // price kabhi 0 ya negative na ho
        price = Math.round(price * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return String.format("%-6s %-20s Rs.%.2f", symbol, name, price);
    }
}

// ================== Transaction class ==================
class Transaction {
    private String type; // BUY or SELL
    private String symbol;
    private int quantity;
    private double price;
    private String timestamp;

    public Transaction(String type, String symbol, int quantity, double price) {
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
        this.timestamp = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(new Date());
    }

    public String getType() { return type; }
    public String getSymbol() { return symbol; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public String getTimestamp() { return timestamp; }

    public String toCSV() {
        return type + "," + symbol + "," + quantity + "," + price + "," + timestamp;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-4s %4d x %-6s @ Rs.%.2f = Rs.%.2f",
                timestamp, type, quantity, symbol, price, quantity * price);
    }
}

// ================== StockMarket class ==================
class StockMarket {
    private Map<String, Stock> stocks;

    public StockMarket() {
        stocks = new LinkedHashMap<>();
        // initial stock list (simulated)
        stocks.put("TCS", new Stock("TCS", "Tata Consultancy", 3500.00));
        stocks.put("INFY", new Stock("INFY", "Infosys", 1450.00));
        stocks.put("RELI", new Stock("RELI", "Reliance Industries", 2900.00));
        stocks.put("HDFC", new Stock("HDFC", "HDFC Bank", 1600.00));
        stocks.put("WIPRO", new Stock("WIPRO", "Wipro Ltd", 480.00));
        stocks.put("ITC", new Stock("ITC", "ITC Limited", 430.00));
    }

    public Stock getStock(String symbol) {
        return stocks.get(symbol.toUpperCase());
    }

    public boolean stockExists(String symbol) {
        return stocks.containsKey(symbol.toUpperCase());
    }

    public void updateMarket() {
        for (Stock s : stocks.values()) {
            s.fluctuatePrice();
        }
    }

    public void displayMarket() {
        System.out.println("\n===== LIVE MARKET DATA =====");
        System.out.printf("%-6s %-20s %-10s%n", "SYM", "NAME", "PRICE");
        System.out.println("------------------------------------------");
        for (Stock s : stocks.values()) {
            System.out.println(s);
        }
        System.out.println("============================");
    }

    public Collection<Stock> getAllStocks() {
        return stocks.values();
    }
}

// ================== Portfolio class ==================
class Portfolio {
    private Map<String, Integer> holdings; // symbol -> quantity
    private List<Transaction> history;

    public Portfolio() {
        holdings = new LinkedHashMap<>();
        history = new ArrayList<>();
    }

    public void addStock(String symbol, int qty) {
        holdings.put(symbol, holdings.getOrDefault(symbol, 0) + qty);
    }

    public boolean removeStock(String symbol, int qty) {
        int current = holdings.getOrDefault(symbol, 0);
        if (current < qty) return false;
        if (current == qty) holdings.remove(symbol);
        else holdings.put(symbol, current - qty);
        return true;
    }

    public int getQuantity(String symbol) {
        return holdings.getOrDefault(symbol, 0);
    }

    public Map<String, Integer> getHoldings() { return holdings; }

    public void addTransaction(Transaction t) { history.add(t); }
    public List<Transaction> getHistory() { return history; }

    public double getCurrentValue(StockMarket market) {
        double total = 0;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            Stock s = market.getStock(entry.getKey());
            if (s != null) total += s.getPrice() * entry.getValue();
        }
        return total;
    }

    public void displayHoldings(StockMarket market) {
        if (holdings.isEmpty()) {
            System.out.println("Aapke portfolio mein abhi koi stock nahi hai.");
            return;
        }
        System.out.println("\n===== YOUR PORTFOLIO =====");
        System.out.printf("%-6s %-10s %-12s %-12s%n", "SYM", "QTY", "CUR.PRICE", "VALUE");
        System.out.println("---------------------------------------------");
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            Stock s = market.getStock(entry.getKey());
            if (s != null) {
                double value = s.getPrice() * entry.getValue();
                System.out.printf("%-6s %-10d Rs.%-9.2f Rs.%-10.2f%n",
                        entry.getKey(), entry.getValue(), s.getPrice(), value);
            }
        }
        System.out.println("===============================================");
    }
}

// ================== User class ==================
class User {
    private String name;
    private double balance;
    private Portfolio portfolio;

    public User(String name, double balance) {
        this.name = name;
        this.balance = balance;
        this.portfolio = new Portfolio();
    }

    public String getName() { return name; }
    public double getBalance() { return balance; }
    public Portfolio getPortfolio() { return portfolio; }

    public void setBalance(double balance) { this.balance = balance; }

    public boolean buyStock(StockMarket market, String symbol, int qty) {
        Stock stock = market.getStock(symbol);
        if (stock == null) {
            System.out.println("Invalid stock symbol!");
            return false;
        }
        double cost = stock.getPrice() * qty;
        if (cost > balance) {
            System.out.println("Insufficient balance! Required: Rs." + String.format("%.2f", cost)
                    + ", Available: Rs." + String.format("%.2f", balance));
            return false;
        }
        balance -= cost;
        portfolio.addStock(symbol.toUpperCase(), qty);
        Transaction t = new Transaction("BUY", symbol.toUpperCase(), qty, stock.getPrice());
        portfolio.addTransaction(t);
        System.out.println("Khareed liya! " + qty + " shares of " + symbol.toUpperCase()
                + " @ Rs." + String.format("%.2f", stock.getPrice()));
        return true;
    }

    public boolean sellStock(StockMarket market, String symbol, int qty) {
        Stock stock = market.getStock(symbol);
        if (stock == null) {
            System.out.println("Invalid stock symbol!");
            return false;
        }
        boolean removed = portfolio.removeStock(symbol.toUpperCase(), qty);
        if (!removed) {
            System.out.println("Aapke paas itne shares nahi hain!");
            return false;
        }
        double earning = stock.getPrice() * qty;
        balance += earning;
        Transaction t = new Transaction("SELL", symbol.toUpperCase(), qty, stock.getPrice());
        portfolio.addTransaction(t);
        System.out.println("Becha gaya! " + qty + " shares of " + symbol.toUpperCase()
                + " @ Rs." + String.format("%.2f", stock.getPrice()));
        return true;
    }
}

// ================== FileManager class (File I/O for persistence) ==================
class FileManager {
    private static final String FILE_NAME = "portfolio_data.txt";

    public static void saveData(User user) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            pw.println("NAME," + user.getName());
            pw.println("BALANCE," + user.getBalance());
            for (Map.Entry<String, Integer> entry : user.getPortfolio().getHoldings().entrySet()) {
                pw.println("HOLDING," + entry.getKey() + "," + entry.getValue());
            }
            for (Transaction t : user.getPortfolio().getHistory()) {
                pw.println("TXN," + t.toCSV());
            }
            System.out.println("Portfolio data file mein save ho gaya: " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    public static User loadData(StockMarket market) {
        File file = new File(FILE_NAME);
        if (!file.exists()) return null;

        User user = null;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            String name = "User";
            double balance = 100000.0;
            List<String[]> holdingsTemp = new ArrayList<>();
            List<String[]> txnTemp = new ArrayList<>();

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts[0].equals("NAME")) name = parts[1];
                else if (parts[0].equals("BALANCE")) balance = Double.parseDouble(parts[1]);
                else if (parts[0].equals("HOLDING")) holdingsTemp.add(new String[]{parts[1], parts[2]});
                else if (parts[0].equals("TXN")) txnTemp.add(parts);
            }

            user = new User(name, balance);
            for (String[] h : holdingsTemp) {
                user.getPortfolio().addStock(h[0], Integer.parseInt(h[1]));
            }
            for (String[] t : txnTemp) {
                // TXN,TYPE,SYMBOL,QTY,PRICE,TIMESTAMP
                Transaction txn = new Transaction(t[1], t[2], Integer.parseInt(t[3]), Double.parseDouble(t[4]));
                user.getPortfolio().addTransaction(txn);
            }
            System.out.println("Pichla saved portfolio load ho gaya, welcome back " + name + "!");
        } catch (IOException e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
        return user;
    }
}

// ================== Main class ==================
public class StockTradingPlatform {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        StockMarket market = new StockMarket();

        System.out.println("=================================================");
        System.out.println("     WELCOME TO JAVA STOCK TRADING PLATFORM");
        System.out.println("=================================================");

        User user = FileManager.loadData(market);
        if (user == null) {
            System.out.print("Apna naam enter karein: ");
            String name = sc.nextLine();
            user = new User(name, 100000.00); // starting virtual balance: Rs.1,00,000
            System.out.println("Naya account bana diya gaya hai with Rs.1,00,000 starting balance.");
        }

        boolean running = true;
        while (running) {
            // har baar menu dikhane se pehle market price thoda update karte hain (simulate live market)
            market.updateMarket();

            System.out.println("\n---------- MAIN MENU ----------");
            System.out.println("User: " + user.getName() + " | Balance: Rs." + String.format("%.2f", user.getBalance()));
            System.out.println("1. View Market Data");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio");
            System.out.println("5. View Transaction History");
            System.out.println("6. View Portfolio Performance (Profit/Loss)");
            System.out.println("7. Save & Exit");
            System.out.print("Choice enter karein: ");

            String choiceStr = sc.nextLine().trim();
            int choice;
            try {
                choice = Integer.parseInt(choiceStr);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Number enter karein.");
                continue;
            }

            switch (choice) {
                case 1:
                    market.displayMarket();
                    break;

                case 2:
                    market.displayMarket();
                    System.out.print("Kis stock ka symbol khareedna hai? ");
                    String buySym = sc.nextLine().trim();
                    if (!market.stockExists(buySym)) {
                        System.out.println("Galat symbol! Market list se symbol dekhein.");
                        break;
                    }
                    System.out.print("Kitne shares khareedne hain? ");
                    try {
                        int qty = Integer.parseInt(sc.nextLine().trim());
                        if (qty <= 0) { System.out.println("Quantity positive honi chahiye!"); break; }
                        user.buyStock(market, buySym, qty);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid quantity!");
                    }
                    break;

                case 3:
                    user.getPortfolio().displayHoldings(market);
                    System.out.print("Kis stock ka symbol bechna hai? ");
                    String sellSym = sc.nextLine().trim();
                    if (!market.stockExists(sellSym)) {
                        System.out.println("Galat symbol!");
                        break;
                    }
                    System.out.print("Kitne shares bechne hain? ");
                    try {
                        int qty = Integer.parseInt(sc.nextLine().trim());
                        if (qty <= 0) { System.out.println("Quantity positive honi chahiye!"); break; }
                        user.sellStock(market, sellSym, qty);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid quantity!");
                    }
                    break;

                case 4:
                    user.getPortfolio().displayHoldings(market);
                    break;

                case 5:
                    List<Transaction> history = user.getPortfolio().getHistory();
                    if (history.isEmpty()) {
                        System.out.println("Abhi tak koi transaction nahi hua.");
                    } else {
                        System.out.println("\n===== TRANSACTION HISTORY =====");
                        for (Transaction t : history) {
                            System.out.println(t);
                        }
                    }
                    break;

                case 6:
                    showPerformance(user, market);
                    break;

                case 7:
                    FileManager.saveData(user);
                    System.out.println("Dhanyavaad! Phir milte hain. Goodbye!");
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice! 1-7 ke beech choose karein.");
            }
        }
        sc.close();
    }

    // Portfolio performance: invested amount vs current value (profit/loss)
    private static void showPerformance(User user, StockMarket market) {
        Portfolio p = user.getPortfolio();
        if (p.getHoldings().isEmpty()) {
            System.out.println("Portfolio empty hai, performance dikhane ko kuch nahi hai.");
            return;
        }

        // calculate net invested amount from transaction history (BUY - SELL) per symbol still held
        Map<String, Double> investedMap = new HashMap<>();
        Map<String, Integer> qtyTracker = new HashMap<>();

        for (Transaction t : p.getHistory()) {
            String sym = t.getSymbol();
            if (t.getType().equals("BUY")) {
                investedMap.put(sym, investedMap.getOrDefault(sym, 0.0) + (t.getPrice() * t.getQuantity()));
                qtyTracker.put(sym, qtyTracker.getOrDefault(sym, 0) + t.getQuantity());
            } else { // SELL - reduce average proportionally
                int prevQty = qtyTracker.getOrDefault(sym, 0);
                double prevInvested = investedMap.getOrDefault(sym, 0.0);
                if (prevQty > 0) {
                    double avgPrice = prevInvested / prevQty;
                    investedMap.put(sym, prevInvested - (avgPrice * t.getQuantity()));
                    qtyTracker.put(sym, prevQty - t.getQuantity());
                }
            }
        }

        System.out.println("\n===== PORTFOLIO PERFORMANCE =====");
        System.out.printf("%-6s %-10s %-12s %-12s %-10s%n", "SYM", "QTY", "INVESTED", "CURRENT", "P/L");
        System.out.println("--------------------------------------------------------");

        double totalInvested = 0, totalCurrent = 0;
        for (Map.Entry<String, Integer> entry : p.getHoldings().entrySet()) {
            String sym = entry.getKey();
            int qty = entry.getValue();
            double invested = investedMap.getOrDefault(sym, 0.0);
            Stock s = market.getStock(sym);
            double current = s != null ? s.getPrice() * qty : 0;
            double pl = current - invested;

            totalInvested += invested;
            totalCurrent += current;

            System.out.printf("%-6s %-10d Rs.%-9.2f Rs.%-9.2f Rs.%-9.2f%n",
                    sym, qty, invested, current, pl);
        }

        double totalPL = totalCurrent - totalInvested;
        String status = totalPL >= 0 ? "PROFIT" : "LOSS";
        System.out.println("--------------------------------------------------------");
        System.out.printf("TOTAL INVESTED: Rs.%.2f | CURRENT VALUE: Rs.%.2f%n", totalInvested, totalCurrent);
        System.out.printf("OVERALL %s: Rs.%.2f%n", status, Math.abs(totalPL));
        System.out.println("==========================================================");
    }
}