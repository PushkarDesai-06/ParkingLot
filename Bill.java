public class Bill {
    private final String billId;
    private final Ticket ticket;
    private final long exitTime;
    private final double amount;

    public Bill(String billId, Ticket ticket, long exitTime, double amount) {
        this.billId = billId;
        this.ticket = ticket;
        this.exitTime = exitTime;
        this.amount = amount;
    }

    public String getBillId() {
        return billId;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public long getExitTime() {
        return exitTime;
    }

    public double getAmount() {
        return amount;
    }
}