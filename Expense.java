package expense;

public class Expense {
    private String date;
    private String item;
    private double amount;
    private String category;

    public Expense(String date, String item, double amount, String category) {
        this.date = date;
        this.item = item;
        this.amount = amount;
        this.category = category;
    }

    public String getDate() { return date; }
    public String getItem() { return item; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }

    @Override
    public String toString() {
        return date + "," + item + "," + amount + "," + category;
    }

    public static Expense fromString(String line) {
        String[] parts = line.split(",");
        if (parts.length != 4) return null;
        return new Expense(parts[0], parts[1], Double.parseDouble(parts[2]), parts[3]);
    }

    public String displayString() {
        return String.format("%s | %s | %s | Rs.%.2f", date, category, item, amount);
    }
}
